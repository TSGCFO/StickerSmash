# Project Guidelines

### .junie/guidelines.md — Advanced Project Guidelines (AI Assistant Android App)

These guidelines capture project-specific build, test, and development details to accelerate future work on this codebase.

---

### Build and Configuration

- Toolchain and versions
    - JDK: 17+ (project currently verified with JDK 21)
    - Gradle wrapper: 8.9 (use the wrapper, do not install system Gradle)
    - Android Gradle Plugin (AGP): 8.7.0
    - Kotlin: 2.1.0
    - KSP: 2.1.0-1.0.29 (Hilt, Room)
    - Compile SDK: 35
    - Target SDK: 35
    - Min SDK: 26
    - JVM target: 17

- Open in Android Studio (recommended)
    - Version: 2024.1+ (Narwhal 2025.1.4 also fine). Open the project root and let it sync.
    - Android SDK setup: ensure the following are installed via SDK Manager:
        - Android SDK Platform 35 (compileSdk)
        - Android SDK Platform 26 (minSdk)
        - Build Tools 35.0.0
    - If the SDK isn’t detected for CLI builds, ensure `local.properties` contains:
        - `sdk.dir=C:\\Users\\<you>\\AppData\\Local\\Android\\Sdk`

- Building from the command line (Windows)
    - Always run from the project root using the wrapper:
        - `.\u200bgradlew.bat assembleDebug`
        - `. gradlew.bat assembleRelease`
    - Install on a connected device/emulator:
        - `. gradlew.bat installDebug`

- Runtime configuration
    - OpenAI API key is entered in-app on the Settings screen and stored in `EncryptedSharedPreferences` (AES256-GCM; Android Keystore-backed).
    - Optional components:
        - Qdrant (localhost:6333) for semantic memory. Not required for basic chat.
        - MCP servers (SSE recommended on Android) for tool-calling.

- Known build/config nuances
    - JUnit 5 vs 4: The module includes JUnit Jupiter deps, but by default Android unit tests run on JUnit 4 unless the JUnit Platform is explicitly enabled. If you want JUnit 5 tests, add inside `android {}`:
      ```kotlin
      testOptions {
          unitTests.all {
              useJUnitPlatform()
          }
      }
      ```
      Otherwise, keep unit tests on JUnit 4 (`org.junit.Test`).
    - KSP/Room schema args: KSP arguments for Room schema export should be configured at the module level:
      ```kotlin
      ksp {
          arg("room.schemaLocation", "$projectDir/schemas")
          arg("room.incremental", "true")
      }
      ```
      If you see odd IDE highlighting for `ksp {}` when nested inside `defaultConfig`, move it to the module level. Build is otherwise stable in Android Studio.
    - Desugaring is enabled (`coreLibraryDesugaring`); keep Build Tools up to date to avoid desugaring warnings.
    - ProGuard/R8: Release builds enable minify and resource shrinking; see `proguard-rules.pro` if adding libraries that require `-keep` rules (e.g., Hilt/Room typically fine via KSP-generated rules).

---

### Testing

- Where tests live
    - Unit tests (JVM): `app/src/test/java/...`
    - Instrumented tests (device/emulator): `app/src/androidTest/java/...`

- Test dependencies (already configured in `app/build.gradle.kts`)
    - Unit tests: `junit` (4), `junit-jupiter` (5, optional), `mockk`, `turbine`, `kotlinx-coroutines-test`
    - Instrumented: `androidx.test.ext:junit`, `espresso-core`, `mockk-android`, `compose-ui-test-junit4`

- Running tests (Windows)
    - All unit tests: `. gradlew.bat test`
    - Unit tests per variant: `. gradlew.bat testDebugUnitTest`
    - Instrumented tests (needs a running/emulator device): `. gradlew.bat connectedAndroidTest`

- JUnit 4 vs 5 details
    - If you do not enable the JUnit Platform via `testOptions.unitTests.all.useJUnitPlatform()`, write unit tests using JUnit 4 annotations (`org.junit.Test`) to avoid platform mismatch.
    - If you prefer JUnit 5, enable the platform in Gradle as shown above, or run from IDE with the JUnit 5 runner.

- Coroutines/Flow testing
    - Use `kotlinx.coroutines.test` `runTest` to test suspending logic deterministically.
    - Use `app.cash.turbine` for `Flow` assertions.

- Compose UI testing (instrumented)
    - Use `androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()` and Compose testing APIs (`onNodeWithText`, `performClick`, etc.). Requires emulator/device.

#### Example: Minimal unit test (project-specific, no Android dependency)

Create `app/src/test/java/com/ai/assistant/domain/usecase/chat/SendMessageUseCaseTest.kt` with:

```kotlin
package com.ai.assistant.domain.usecase.chat

import app.cash.turbine.test
import com.ai.assistant.domain.model.ModelConfig
import com.ai.assistant.domain.repository.ChatRepository
import com.ai.assistant.domain.repository.MessageRepository
import com.ai.assistant.util.Result
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SendMessageUseCaseTest {

    @Test
    fun `streams chunks, persists messages, and emits completion`() = runTest {
        // Arrange
        val chatRepo = mockk<ChatRepository>()
        val msgRepo = mockk<MessageRepository>(relaxed = true) // allow addMessage calls
        val useCase = SendMessageUseCase(chatRepo, msgRepo)

        val conversationId = "conv-123"
        val userText = "Hello"
        val config = ModelConfig.default()

        // Upstream stream: Loading -> chunk1 -> chunk2
        val upstream: Flow<Result<String>> = flow {
            emit(Result.Loading)
            emit(Result.Success("Hi "))
            emit(Result.Success("there!"))
        }
        coEvery {
            chatRepo.sendMessageStreaming(conversationId, userText, config)
        } returns upstream

        // Act + Assert: collect stream and verify behavior
        useCase(conversationId, userText, config).test {
            // 1) Loading passthrough
            assertTrue(awaitItem() is Result.Loading)

            // 2) First chunk
            val r1 = awaitItem()
            assertTrue(r1 is Result.Success)
            r1 as Result.Success
            assertEquals("Hi ", r1.data.chunk)
            assertEquals("Hi ", r1.data.fullText)
            assertEquals(false, r1.data.isComplete)

            // 3) Second chunk
            val r2 = awaitItem() as Result.Success
            assertEquals("there!", r2.data.chunk)
            assertEquals("Hi there!", r2.data.fullText)
            assertEquals(false, r2.data.isComplete)

            // 4) Completion sentinel (empty chunk, isComplete=true)
            val r3 = awaitItem() as Result.Success
            assertEquals("", r3.data.chunk)
            assertEquals("Hi there!", r3.data.fullText)
            assertEquals(true, r3.data.isComplete)

            // No more items
            awaitComplete()
        }

        // Verify persistence behavior: user + assistant messages saved
        coVerify { msgRepo.addMessage(any()) } // at least once for user
        coVerify { msgRepo.addMessage(match { it.role.name == "ASSISTANT" && it.content == "Hi there!" }) }
        // ChatRepository was called exactly once
        coVerify(exactly = 1) { chatRepo.sendMessageStreaming(conversationId, userText, config) }
    }
}
```

- Run it with `. gradlew.bat test` or from IDE.
- Expected: test passes; stream emits Loading → partial chunk(s) → completion; `MessageRepository.addMessage(...)` invoked for both user and assistant messages.
- Clean-up (per task requirement): once verified, you may delete the file to avoid leaving demo artifacts:
    - PowerShell: `Remove-Item .\app\src\test\java\com\ai\assistant\domain\usecase\chat\SendMessageUseCaseTest.kt -Force`

---

### Additional Development Information

- Architecture
    - Clean Architecture with MVI: Presentation (Compose + ViewModels) → Domain (use cases, models) → Data (Room, network, Qdrant, MCP).
    - Memory model: Working (in-memory) → Episodic (Room) → Semantic (Qdrant embeddings).

- Dependency Injection
    - Hilt is used. KSP generates factories; ensure KSP stays enabled for new modules.

- Concurrency
    - Kotlin Coroutines + Flow extensively. Use structured concurrency in ViewModels, prefer `StateFlow` for UI state.
    - For streaming responses, appends chunks and emits progress results; on completion, persists the assistant message and emits a completion sentinel.

- Networking
    - OpenAI Responses API via OkHttp SSE + Retrofit/Ktor for different channels. If adding endpoints, prefer a DTO layer with `kotlinx.serialization`.
    - For realtime audio, Ktor WebSockets are used; keep on-device buffering small to avoid stalls.

- Persistence
    - Room DB with DAOs and entities in `data/local`. If you add migrations, remove destructive migration flags and provide `Migration` objects.
    - Optional Room schema export: ensure KSP arg `room.schemaLocation` is configured at module level if you need schema JSONs for migration testing.

- UI
    - Jetpack Compose + Material 3. Use unidirectional data flow; UI events → intents → ViewModel → state.
    - Keep composables stateless where possible; hoist state to ViewModel.
    - Compose testing via `androidTest` using `compose-ui-test-junit4`.

- Security
    - API keys saved via `EncryptedSharedPreferences` with Keystore. Do not hardcode secrets in resources or BuildConfig.
    - Exclude secrets from backups.

- ProGuard/R8
    - Release builds shrink and obfuscate. When adding reflection-heavy libs, confirm keep rules. Hilt/Room typically work via generated code; verify release build at least once per feature.

- Logging and diagnostics
    - Prefer structured logs with tags. Avoid logging full request/response bodies containing PII.
    - For streaming debug, consider logging token counts and chunk sizes in debug builds only.

- Known project-specific issues/limitations (as of docs)
    - Embeddings service integration may be incomplete in `ChatRepository`.
    - MCP stdio transport is not feasible on Android; use SSE servers instead.
    - Vision/image attachments pending.
    - Room uses destructive migrations during development; add real migrations before release.
    - Prism4j grammar is simplified; might require full grammar locator for complete highlighting.

---

### Quick Troubleshooting

- Build fails with missing SDKs
    - Install API 35 and 26 platforms, Build Tools 35.0.0 (see `SDK_INSTALLATION_GUIDE.md`).

- Unit tests don’t run
    - If using JUnit 5 annotations, enable JUnit Platform in Gradle or convert tests to JUnit 4.

- KSP/Room warnings about `schemaLocation`
    - Ensure `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` is at module level, not nested under `defaultConfig`.

- Emulator not detected for `connectedAndroidTest`
    - Start an AVD first (Tools → Device Manager) or connect a physical device with USB debugging.

---

### Maintenance Checklist (when adding features)

- Add unit tests in `app/src/test/...` for new domain logic.
- Add instrumented/Compose tests for UI behaviors that can’t be validated on JVM.
- Verify `release` builds for proguard issues before merging.
- Update documentation (README or architecture notes) if adding major subsystems (e.g., new MCP tools).
- Keep dependencies in `libs.versions.toml` current and aligned (Compose BOM, AndroidX, Hilt, Kotlin).

---

### Minimal “Do This First” (new machine setup)

1) Install Android Studio and required SDKs (API 35, API 26, Build Tools 35.0.0).
2) Open the project, let Gradle sync.
3) Run `assembleDebug`. If successful, proceed to tests.
4) Add the demo unit test above, run `test`, verify it passes, then delete the file.
5) Run the app; enter OpenAI API key in Settings.

---

This document is tailored to this project’s current configuration (AGP 8.7.0, Kotlin 2.1.0, Compose, Hilt, Room, OpenAI Responses API, optional Qdrant/MCP). Keep it updated alongside significant build or architecture changes.