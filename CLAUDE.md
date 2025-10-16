# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an Android AI Assistant application powered by OpenAI GPT-5 with multi-modal interactions, advanced memory architecture (working, episodic, semantic), and external tool integration via Model Context Protocol (MCP). The app uses Clean Architecture with MVI pattern, Jetpack Compose, Hilt DI, Room database, and Qdrant vector database for semantic memory.

**Package:** `com.ai.assistant`
**Min SDK:** 26 (Android 8.0)
**Target SDK:** 35
**Current Date:** October 2025

## Build & Development Commands

### Building
```bash
# Clean build
./gradlew clean build

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install debug build on connected device
./gradlew installDebug
```

### Testing
```bash
# Run all unit tests
./gradlew test

# Run unit tests for debug build variant
./gradlew testDebugUnitTest

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests "com.ai.assistant.data.repository.ChatRepositoryImplTest"
```

### Code Quality
```bash
# Build with lint checks
./gradlew lintDebug

# Generate lint report
./gradlew lint

# Check dependency vulnerabilities
./gradlew dependencyUpdates
```

## Architecture

### Layer Structure

The codebase follows **Clean Architecture** with three distinct layers:

```
app/src/main/java/com/ai/assistant/
├── data/              # Data layer (implementations)
│   ├── local/         # Room database (DAOs, entities, preferences)
│   ├── remote/        # API clients (OpenAI, Qdrant, MCP)
│   ├── repository/    # Repository implementations
│   └── worker/        # Background workers (WorkManager)
├── domain/            # Domain layer (business logic)
│   ├── model/         # Domain models
│   ├── repository/    # Repository interfaces
│   └── usecase/       # Use cases
├── presentation/      # Presentation layer (UI)
│   ├── chat/          # Chat screen + ViewModel
│   ├── history/       # History screen + ViewModel
│   ├── settings/      # Settings screen + ViewModel
│   ├── common/        # Reusable composables
│   ├── navigation/    # Navigation graph
│   └── theme/         # Material 3 theme
├── di/                # Hilt dependency injection modules
└── util/              # Utilities
```

**Critical Rules:**
- **Data layer** depends on nothing (except Android framework)
- **Domain layer** depends only on domain models and repository interfaces
- **Presentation layer** depends on domain (use cases + models), never on data layer directly
- All cross-layer communication goes through interfaces defined in domain layer

### Memory Architecture

The app implements a three-tier memory system:

1. **Working Memory** (RAM + ContextCacheEntity)
   - Current conversation state in ViewModels (StateFlow)
   - Pre-built context cache in Room for fast API calls
   - TTL-based invalidation (30 minutes)

2. **Episodic Memory** (Room Database)
   - Stores all conversations and messages
   - Supports full-text search across conversations
   - Indexed by conversationId, timestamp

3. **Semantic Memory** (Qdrant Vector Database)
   - 1536D embeddings generated via OpenAI Embeddings API
   - HNSW index for cosine similarity search
   - Background generation via WorkManager
   - Enables "meaning-based" recall vs keyword search

### State Management (MVI Pattern)

All screens follow Model-View-Intent pattern:

```kotlin
// State (immutable data class)
data class ChatState(
    val messages: List<Message>,
    val isLoading: Boolean,
    val error: String?
)

// Intent (sealed interface of user actions)
sealed interface ChatIntent {
    data class SendMessage(val content: String) : ChatIntent
    data object LoadHistory : ChatIntent
}

// ViewModel exposes StateFlow and handles intents
class ChatViewModel : ViewModel() {
    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    fun handleIntent(intent: ChatIntent) { ... }
}
```

When adding new features:
- Create new intent types for user actions
- Update state immutably
- Never mutate state directly
- Use copy() for state updates

## Key Integration Points

### OpenAI APIs

**Responses API (GPT-5 Streaming) - CORRECTED October 2025:**
- Service: `ResponsesApiService.kt`
- Endpoint: `POST https://api.openai.com/v1/responses`
- Streaming handled via OkHttp SSE (Server-Sent Events)
- Parsed by `SseStreamHandler` and emitted as Kotlin Flow
- **IMPORTANT:** Request format uses nested objects:
  ```json
  {
    "model": "gpt-5",
    "input": "user message",
    "text": {
      "format": {"type": "text"},
      "verbosity": "medium"
    },
    "reasoning": {
      "effort": "medium",
      "summary": "auto"
    },
    "temperature": 0.7,
    "max_output_tokens": 4096,
    "stream": true,
    "store": true
  }
  ```
- **Response structure:** Nested `output` array with `content` array
  - Extract text: `response.output[0].content[0].text`
- **SSE Events:** Handle `output_text.delta` event type for streaming chunks
- **Token fields:** Use `input_tokens`, `output_tokens` (not prompt/completion)

**Whisper API (Speech-to-Text):**
- Service: `WhisperService.kt`
- Accepts audio files (MP3, M4A, WAV)
- Returns text transcription

**Embeddings API:**
- Service: `EmbeddingsService.kt`
- Model: `text-embedding-3-small` (1536 dimensions)
- Batch support (up to 100 texts per request)

**Realtime API (Bidirectional Voice):**
- Client: `RealtimeWebSocket.kt` (Ktor WebSocket)
- Audio handling: `AudioRecordingHandler.kt`, `AudioPlaybackHandler.kt`
- Low-latency PCM16 audio streaming

### Qdrant Vector Database

**Client:** `QdrantClient.kt`
- Default endpoint: `http://localhost:6333`
- Collection: `message_embeddings`
- Distance metric: Cosine similarity
- Must create collection before first use

**Setup (Docker):**
```bash
docker run -p 6333:6333 qdrant/qdrant
```

### MCP (Model Context Protocol)

**Client:** `data/remote/mcp/`
- Supports SSE transport (recommended for Android)
- Stdio transport is complex on Android
- Configure MCP servers in Settings screen

## Database Schema

### Room Database

**Main tables:**
- `conversations` - Conversation metadata (id, title, timestamps, messageCount)
- `messages` - All messages (id, conversationId, role, content, timestamp, embeddingId)
- `context_cache` - Pre-built context for API calls (TTL-based)

**Migrations:**
- Currently using `fallbackToDestructiveMigration()` in development
- For production, implement proper migrations in `AiAssistantDatabase.kt`

**Accessing DAOs:**
```kotlin
@Inject constructor(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
)
```

## Testing Strategy

### Unit Tests (MockK + Turbine)

**Repository tests:**
```kotlin
@Test
fun `test sendMessageStreaming emits chunks`() = runTest {
    // Use MockK to mock dependencies
    coEvery { apiService.sendMessage(any()) } returns flow {
        emit("chunk1")
        emit("chunk2")
    }

    // Use Turbine to test Flow emissions
    repository.sendMessageStreaming(message).test {
        assertEquals("chunk1", awaitItem())
        assertEquals("chunk2", awaitItem())
        awaitComplete()
    }
}
```

**ViewModel tests:**
```kotlin
@Test
fun `test handleIntent updates state correctly`() = runTest {
    viewModel.handleIntent(ChatIntent.SendMessage("test"))

    val state = viewModel.state.value
    assertTrue(state.isLoading)
}
```

### Instrumented Tests

Use Compose Testing APIs for UI tests:
```kotlin
@get:Rule
val composeTestRule = createComposeRule()

@Test
fun testMessageDisplay() {
    composeTestRule.setContent {
        ChatScreen(...)
    }
    composeTestRule.onNodeWithText("Hello").assertIsDisplayed()
}
```

## Code Highlighting

Uses Markwon library with Prism4j for syntax highlighting:

**Supported:** 200+ languages (Java, Kotlin, Python, JavaScript, etc.)

**Implementation:** `presentation/common/MarkdownText.kt`

**Note:** Current grammar locator is simplified. For full language support, implement complete `GrammarLocatorImpl` with all Prism4j grammars.

## Security

**API Keys:**
- Stored in `EncryptedSharedPreferences` (AES256-GCM)
- Master key in Android Keystore (hardware-backed when available)
- Access via `SecurePreferencesManager.kt`
- **Also** injected from `local.properties` via BuildConfig (development convenience)

**Never:**
- Hardcode API keys in source code
- Log sensitive data (API keys, user messages in production)
- Commit credentials or tokens to version control

## Common Patterns

### Creating a New Use Case

1. Define in `domain/usecase/`:
```kotlin
class MyNewUseCase @Inject constructor(
    private val repository: MyRepository
) {
    suspend operator fun invoke(param: String): Result<Data> {
        return repository.getData(param)
    }
}
```

2. Add to ViewModel:
```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val myNewUseCase: MyNewUseCase
) : ViewModel() { ... }
```

### Adding a New Screen

1. Create in `presentation/myfeature/`:
   - `MyScreen.kt` - Composable UI
   - `MyViewModel.kt` - State + Intent handling
   - `MyState.kt` - Data class for state
   - `MyIntent.kt` - Sealed interface for intents

2. Register in `presentation/navigation/AiAssistantNavGraph.kt`

3. Add navigation route constant in `presentation/navigation/NavRoutes.kt`

### Adding a New API Service

1. Define interface in `data/remote/`:
```kotlin
interface MyApiService {
    @GET("endpoint")
    suspend fun getData(): Response<MyDto>
}
```

2. Provide in `di/NetworkModule.kt`:
```kotlin
@Provides
@Singleton
fun provideMyApiService(retrofit: Retrofit): MyApiService {
    return retrofit.create(MyApiService::class.java)
}
```

3. Create repository implementation in `data/repository/`

4. Define repository interface in `domain/repository/`

## Known Limitations

1. **Database migrations** use destructive migration in development (data loss on schema changes)
2. **MCP Stdio transport** not implemented (use SSE servers)
3. **Vision API** integration pending (image attachments not yet supported)
4. **Embeddings integration** needs completion in ChatRepository for semantic search
5. **Prism4j grammar locator** is simplified (some languages may not highlight correctly)

## Dependency Management

All versions defined in `gradle/libs.versions.toml`.

**Key dependencies:**
- Compose BOM 2024.12.01
- Kotlin 2.1.0
- Hilt 2.52
- Room 2.6.1
- Retrofit 2.11.0
- Ktor 3.0.1
- OpenAI Client 3.8.2

## Release Build

```bash
# Build release APK with R8 optimization
./gradlew assembleRelease

# Output: app/build/outputs/apk/release/app-release.apk
```

**ProGuard rules:** `app/proguard-rules.pro`

**Note:** Release builds enable minification and resource shrinking (R8 optimization).

## Background Processing

**WorkManager** used for:
- Embedding generation (`EmbeddingGenerationWorker`)
- Periodic sync tasks
- Deferred operations

**Constraints:**
- Network required
- Battery not low
- Device charging (for heavy operations)

Access via:
```kotlin
@Inject constructor(
    private val workManager: WorkManager
)
```

## Development Tips

- Use `BuildConfig.DEBUG` to add debug-only features
- Check network errors in `okhttp.logging.interceptor` logs
- Room schema exports to `app/schemas/` (version controlled)
- Compose Preview annotations for rapid UI iteration
- Use `@OptIn` annotations for experimental APIs (already configured in build.gradle.kts)

## Critical Data Flows

**Sending a message:**
1. User types in ChatScreen → ChatIntent.SendMessage
2. ViewModel calls SendMessageUseCase
3. UseCase calls ChatRepository.sendMessageStreaming()
4. Repository builds context (Room) + semantic memory (Qdrant)
5. Calls OpenAI Responses API with streaming
6. SseStreamHandler parses chunks → emits Flow
7. ViewModel collects Flow → updates ChatState
8. Compose recomposes UI incrementally
9. On complete: save to Room, trigger embedding generation

**Semantic memory search:**
1. Generate query embedding (Embeddings API)
2. Search Qdrant for similar vectors (top-5)
3. Load full messages from Room by IDs
4. Inject into conversation context
5. Send to GPT-5 with enriched context

## API Configuration (local.properties)

Store API keys in `local.properties` (excluded from git):

```properties
sdk.dir=C:\\Users\\Hassan\\AppData\\Local\\Android\\Sdk

# OpenAI API Configuration
OPENAI_API_KEY=sk-svcacct-your-key-here

# Optional: Qdrant Configuration
QDRANT_URL=http://localhost:6333
QDRANT_API_KEY=

# For emulator, use: http://10.0.2.2:6333
```

Keys are automatically injected into `BuildConfig` at compile time and accessed via `SecurePreferences` at runtime.

## Reference Documentation

- `ARCHITECTURE.md` - Detailed system architecture
- `BUG_FIXES_SUMMARY.md` - OpenAI API implementation fixes (October 2025)
- `FEATURES_GUIDE.md` - Feature usage guide
- `README.md` - General project overview

## Important Notes for Development

1. **OpenAI Responses API Format (October 2025):**
   - Use nested `text` object for verbosity
   - Use nested `reasoning` object with effort + summary
   - Response has nested `output` array structure
   - SSE events have `type` field (e.g., "output_text.delta")
   - Token fields: `input_tokens`, `output_tokens` (not prompt/completion)

2. **Always rebuild after changing local.properties:**
   ```bash
   ./gradlew clean assembleDebug
   ```

3. **Check logs when debugging API issues:**
   ```bash
   adb logcat | grep "OpenAI API"
   ```

IMPORTANT: this context may or may not be relevant to your tasks. You should not respond to this context unless it is highly relevant to your task.
