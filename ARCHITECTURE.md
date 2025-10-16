# AI Assistant - Technical Architecture

## 🏛️ **System Architecture Overview**

```
┌─────────────────────────────────────────────────────────────────────┐
│                         PRESENTATION LAYER                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐            │
│  │ ChatScreen   │  │HistoryScreen │  │SettingsScreen│            │
│  │   +MVI       │  │   +MVI       │  │   +MVI       │            │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘            │
│         │                  │                  │                     │
│  ┌──────▼───────┐  ┌──────▼───────┐  ┌──────▼───────┐            │
│  │ChatViewModel │  │HistoryVM     │  │ SettingsVM   │            │
│  │ (StateFlow)  │  │ (StateFlow)  │  │ (StateFlow)  │            │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘            │
└─────────┼──────────────────┼──────────────────┼──────────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         DOMAIN LAYER                                │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │                       USE CASES                             │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │   │
│  │  │SendMessage   │  │GetHistory    │  │ Export       │    │   │
│  │  │UseCase       │  │UseCase       │  │UseCase       │    │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘    │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │   │
│  │  │Generate      │  │CreateConv    │  │GetMessages   │    │   │
│  │  │Embeddings    │  │UseCase       │  │UseCase       │    │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘    │   │
│  └────────────────────────────────────────────────────────────┘   │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │                    DOMAIN MODELS                            │   │
│  │  Conversation, Message, ModelConfig, VoiceConfig            │   │
│  └────────────────────────────────────────────────────────────┘   │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │                 REPOSITORY INTERFACES                       │   │
│  │  ChatRepository, ConversationRepository, MessageRepository  │   │
│  └────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                          DATA LAYER                                 │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │              REPOSITORY IMPLEMENTATIONS                     │   │
│  │  ChatRepositoryImpl, ConversationRepositoryImpl, etc.       │   │
│  └────────────────────────────────────────────────────────────┘   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐            │
│  │  LOCAL DATA  │  │ REMOTE DATA  │  │ VECTOR DATA  │            │
│  │  (Room DB)   │  │ (OpenAI API) │  │  (Qdrant)    │            │
│  │              │  │              │  │              │            │
│  │ ┌──────────┐ │  │ ┌──────────┐ │  │ ┌──────────┐ │            │
│  │ │Conversa- │ │  │ │Responses │ │  │ │Vector    │ │            │
│  │ │tion DAO  │ │  │ │API       │ │  │ │Search    │ │            │
│  │ └──────────┘ │  │ └──────────┘ │  │ └──────────┘ │            │
│  │ ┌──────────┐ │  │ ┌──────────┐ │  │ ┌──────────┐ │            │
│  │ │Message   │ │  │ │Whisper   │ │  │ │Embedding │ │            │
│  │ │DAO       │ │  │ │API       │ │  │ │Storage   │ │            │
│  │ └──────────┘ │  │ └──────────┘ │  │ └──────────┘ │            │
│  │ ┌──────────┐ │  │ ┌──────────┐ │  │              │            │
│  │ │Context   │ │  │ │Realtime  │ │  │              │            │
│  │ │Cache DAO │ │  │ │WebSocket │ │  │              │            │
│  │ └──────────┘ │  │ └──────────┘ │  │              │            │
│  │              │  │ ┌──────────┐ │  │              │            │
│  │              │  │ │Embeddings│ │  │              │            │
│  │              │  │ │API       │ │  │              │            │
│  │              │  │ └──────────┘ │  │              │            │
│  └──────────────┘  └──────────────┘  └──────────────┘            │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 **Data Flow Examples**

### **Sending a Message:**

```
1. User types message in ChatScreen
   └→ ChatViewModel.handleIntent(ChatIntent.SendMessage)

2. ViewModel calls SendMessageUseCase
   └→ UseCase calls ChatRepository.sendMessageStreaming()

3. ChatRepository:
   a. Retrieves last N messages from Room (context)
   b. Searches Qdrant for relevant past conversations (semantic memory)
   c. Builds full context string
   d. Calls OpenAI Responses API with streaming=true

4. Responses API streams tokens back
   └→ SseStreamHandler parses SSE events
   └→ Emits chunks as Kotlin Flow

5. Flow collected in ChatViewModel
   └→ Updates ChatState with each chunk
   └→ Compose recomposes UI automatically

6. When streaming complete:
   └→ SaveMessage to Room
   └→ Trigger background embedding generation (WorkManager)

7. Background worker:
   └→ Generate embedding via Embeddings API
   └→ Store in Qdrant with metadata
   └→ Update message.embeddingId in Room
```

### **Semantic Memory Search:**

```
1. User sends: "What did I say about databases last week?"

2. ChatRepository.searchSemanticMemory():
   a. Generate embedding for query via Embeddings API
   b. Search Qdrant with query vector
   c. Retrieve top-5 similar messages
   d. Load full messages from Room using IDs

3. Inject retrieved messages into context

4. Send to GPT-5: "Context from past conversations: [...]
                   Current question: What did I say about databases?"

5. GPT-5 uses semantic context to answer accurately
```

### **Voice Conversation (gpt-realtime):**

```
1. User presses voice button
   └→ ChatViewModel starts recording

2. AudioRecordingHandler:
   └→ Capture audio with MediaRecorder
   └→ Convert to PCM16 chunks (20ms each)
   └→ Encode to Base64

3. RealtimeWebSocket:
   └→ Send audio chunks to gpt-realtime API
   └→ Receive audio responses

4. AudioPlaybackHandler:
   └→ Decode Base64 audio
   └→ Play with AudioTrack (low latency)

5. Transcription:
   └→ Display real-time transcript in UI
   └→ Save to Room when complete
```

---

## 🗄️ **Database Schema**

### **Room Database (SQLite):**

```sql
-- Conversations Table
CREATE TABLE conversations (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    createdAt INTEGER NOT NULL,
    updatedAt INTEGER NOT NULL,
    messageCount INTEGER DEFAULT 0,
    metadataJson TEXT NOT NULL
);
CREATE INDEX idx_conversations_updatedAt ON conversations(updatedAt);

-- Messages Table
CREATE TABLE messages (
    id TEXT PRIMARY KEY,
    conversationId TEXT NOT NULL,
    role TEXT NOT NULL,
    content TEXT NOT NULL,
    timestamp INTEGER NOT NULL,
    tokenCount INTEGER DEFAULT 0,
    attachmentsJson TEXT NOT NULL,
    metadataJson TEXT NOT NULL,
    embeddingId TEXT,
    FOREIGN KEY (conversationId) REFERENCES conversations(id) ON DELETE CASCADE
);
CREATE INDEX idx_messages_conversationId ON messages(conversationId);
CREATE INDEX idx_messages_timestamp ON messages(timestamp);

-- Context Cache Table
CREATE TABLE context_cache (
    conversationId TEXT PRIMARY KEY,
    fullContextJson TEXT NOT NULL,
    lastUpdated INTEGER NOT NULL,
    messageCount INTEGER NOT NULL,
    tokenCount INTEGER NOT NULL
);
```

### **Qdrant Collection:**

```javascript
// message_embeddings collection
{
  "vectors": {
    "size": 1536,              // OpenAI text-embedding-3-small
    "distance": "Cosine"       // Similarity metric
  },
  "payload_schema": {
    "messageId": "string",
    "conversationId": "string",
    "timestamp": "integer",
    "content_preview": "string"
  }
}
```

---

## 🔌 **API Integration Points**

### **OpenAI APIs:**

```kotlin
// 1. Responses API (GPT-5)
POST https://api.openai.com/v1/responses
{
  "model": "gpt-5",
  "input": "User message with context",
  "stream": true,
  "temperature": 0.7,
  "verbosity": "medium",
  "reasoning_effort": "medium"
}

// 2. Whisper API (Speech-to-Text)
POST https://api.openai.com/v1/audio/transcriptions
Form-Data: {
  "file": audio.mp3,
  "model": "whisper-1"
}

// 3. Embeddings API (Vector Generation)
POST https://api.openai.com/v1/embeddings
{
  "input": ["Message 1", "Message 2"],
  "model": "text-embedding-3-small"
}

// 4. Realtime API (Bidirectional Voice)
WSS wss://api.openai.com/v1/realtime
```

### **Qdrant API:**

```kotlin
// Create collection
PUT http://localhost:6333/collections/message_embeddings
{
  "vectors": { "size": 1536, "distance": "Cosine" }
}

// Store embedding
PUT http://localhost:6333/collections/message_embeddings/points
{
  "points": [{
    "id": "msg_123",
    "vector": [0.123, 0.456, ...],
    "payload": { "conversationId": "conv_1", "timestamp": 1234567890 }
  }]
}

// Search similar
POST http://localhost:6333/collections/message_embeddings/points/search
{
  "vector": [0.123, 0.456, ...],
  "limit": 5,
  "with_payload": true
}
```

---

## 🧩 **Dependency Graph**

```
Presentation Layer
    ↓ depends on
Domain Layer (Use Cases + Models)
    ↓ depends on
Repository Interfaces (in domain/)
    ↑ implemented by
Data Layer (RepositoryImpl)
    ↓ uses
Data Sources (Room + Retrofit + Ktor)
```

**Key Principle:** Dependencies point inward (Dependency Inversion Principle)

---

## ⚡ **Performance Optimizations**

### **Database:**

- Indexed queries (conversationId, timestamp)
- Foreign key constraints for integrity
- Context caching reduces repeated queries
- Flow-based queries (reactive, efficient)

### **Networking:**

- Connection pooling (OkHttp)
- Request/response compression
- Timeout configuration
- Retry logic with exponential backoff

### **Memory:**

- Lazy initialization of singletons
- Flow (cold streams, only active when collected)
- ViewModel scope for lifecycle-aware coroutines
- Automatic cancellation when screen destroyed

### **UI:**

- Compose recomposition optimization
- LazyColumn for efficient scrolling
- Image caching with Coil
- Incremental rendering during streaming

---

## 🔐 **Security Architecture**

```
┌──────────────────────────────────────┐
│          User Input                  │
│   (API Key, Messages, Files)         │
└────────────┬─────────────────────────┘
             │
             ▼
┌──────────────────────────────────────┐
│    EncryptedSharedPreferences        │
│  ┌────────────────────────────────┐  │
│  │  Master Key (Android Keystore) │  │
│  │   - Hardware-backed (TEE)      │  │
│  │   - Never leaves secure HW     │  │
│  └────────────────────────────────┘  │
│  ┌────────────────────────────────┐  │
│  │   Encrypted Data (AES256-GCM)  │  │
│  │   - API keys                   │  │
│  │   - Preferences                │  │
│  └────────────────────────────────┘  │
└────────────┬─────────────────────────┘
             │
             ▼
┌──────────────────────────────────────┐
│      Network Layer (HTTPS/WSS)       │
│  - TLS 1.3                           │
│  - Certificate validation            │
│  - No cleartext traffic              │
└────────────┬─────────────────────────┘
             │
             ▼
┌──────────────────────────────────────┐
│        OpenAI API / Qdrant           │
└──────────────────────────────────────┘
```

---

## 🎨 **UI Component Hierarchy**

```
MainActivity (Hilt AndroidEntryPoint)
  └── AiAssistantTheme (Material 3)
      └── AiAssistantNavGraph (Compose Navigation)
          ├── ChatScreen
          │   ├── TopAppBar (title, history, settings icons)
          │   ├── MessagesList (LazyColumn)
          │   │   ├── MessageBubble (user messages)
          │   │   ├── MessageBubble (AI messages)
          │   │   │   └── MarkdownText (with code highlighting)
          │   │   └── StreamingMessageBubble (with progress)
          │   └── ChatInputBar
          │       ├── AttachButton
          │       ├── TextField (message input)
          │       ├── VoiceButton
          │       └── SendButton
          │
          ├── HistoryScreen
          │   ├── TopAppBar (back, title)
          │   ├── SearchBar (full-text search)
          │   ├── ConversationsList (LazyColumn)
          │   │   └── ConversationItem
          │   │       ├── Title, date, message count
          │   │       └── Menu (export, delete)
          │   └── FAB (new conversation)
          │
          └── SettingsScreen
              ├── TopAppBar (back, title)
              └── SettingsSections (scrollable)
                  ├── API Configuration
                  │   ├── API Key TextField
                  │   └── Qdrant URL TextField
                  ├── Model Configuration
                  │   ├── Model Dropdown
                  │   ├── Temperature Slider
                  │   └── Max Tokens TextField
                  ├── Voice Configuration
                  │   ├── TTS Voice Dropdown
                  │   └── TTS Speed Slider
                  ├── Memory Configuration
                  │   ├── Context Length TextField
                  │   └── Semantic Search Depth TextField
                  └── Save Button
```

---

## 📱 **App Lifecycle & State Management**

```
App Launch
  ↓
AiAssistantApplication.onCreate()
  ├→ Initialize Hilt DI
  ├→ Create notification channels
  └→ Set up WorkManager

MainActivity.onCreate()
  ↓
Compose setContent()
  ↓
AiAssistantNavGraph
  ↓
ChatScreen (default route)
  ↓
ChatViewModel init
  ├→ Load model config from SecurePreferences
  ├→ Initialize state (ChatState)
  └→ Observe state in UI

User sends message
  ↓
ChatIntent.SendMessage
  ↓
SendMessageUseCase
  ↓
ChatRepository.sendMessageStreaming()
  ├→ Build context (Room)
  ├→ Search semantic memory (Qdrant)
  ├→ Call Responses API
  └→ Stream response (Flow)

Background (WorkManager)
  ├→ EmbeddingGenerationWorker runs periodically
  ├→ Finds messages without embeddings
  ├→ Generates embeddings (OpenAI)
  └→ Stores in Qdrant
```

---

## 🌐 **Network Architecture**

```
┌─────────────────────────────────────────────┐
│             Hilt NetworkModule               │
│  ┌───────────────────────────────────────┐  │
│  │       OkHttp Client                   │  │
│  │  ┌─────────────────────────────────┐  │  │
│  │  │  Interceptors:                  │  │  │
│  │  │  1. Auth (API key injection)    │  │  │
│  │  │  2. Logging (debug builds)      │  │  │
│  │  └─────────────────────────────────┘  │  │
│  │  ┌─────────────────────────────────┐  │  │
│  │  │  Timeouts:                      │  │  │
│  │  │  - Connect: 30s                 │  │  │
│  │  │  - Read: 60s (streaming)        │  │  │
│  │  │  - Write: 30s                   │  │  │
│  │  └─────────────────────────────────┘  │  │
│  └───────────────────────────────────────┘  │
│                                              │
│  ┌───────────────────────────────────────┐  │
│  │   Retrofit (REST APIs)                │  │
│  │  - Base URL: api.openai.com/v1/      │  │
│  │  - Converter: kotlinx.serialization  │  │
│  │  - Services:                          │  │
│  │    * ResponsesApiService              │  │
│  │    * WhisperService                   │  │
│  │    * EmbeddingsService                │  │
│  └───────────────────────────────────────┘  │
│                                              │
│  ┌───────────────────────────────────────┐  │
│  │   Ktor Client (WebSocket)             │  │
│  │  - Engine: OkHttp                     │  │
│  │  - WebSocket support                  │  │
│  │  - ContentNegotiation (JSON)          │  │
│  │  - Logging                            │  │
│  │  - Used for: gpt-realtime API        │  │
│  └───────────────────────────────────────┘  │
└─────────────────────────────────────────────┘
```

---

## 🧠 **Memory System Detail**

```
┌──────────────────────────────────────────────────────────────┐
│                    WORKING MEMORY                            │
│  (Fast, In-RAM, Current Conversation)                        │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  StateFlow<ChatState>                                  │  │
│  │  - Current conversation                                │  │
│  │  - Active messages                                     │  │
│  │  - Streaming state                                     │  │
│  │  - User input                                          │  │
│  └────────────────────────────────────────────────────────┘  │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  ContextCacheEntity (Room)                             │  │
│  │  - Full conversation context (pre-built for API)      │  │
│  │  - TTL: 30 minutes                                     │  │
│  │  - Auto-invalidation on updates                        │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
                            ↓
┌──────────────────────────────────────────────────────────────┐
│                   EPISODIC MEMORY                            │
│  (Persistent, Local Database, All Conversations)             │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  Room Database (SQLite)                                │  │
│  │  - ConversationEntity (metadata, timestamps)           │  │
│  │  - MessageEntity (content, role, tokens)               │  │
│  │  - Indexed queries for fast retrieval                  │  │
│  │  - Flow-based reactive updates                         │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
                            ↓
┌──────────────────────────────────────────────────────────────┐
│                   SEMANTIC MEMORY                            │
│  (Intelligent, Vector Database, Similarity Search)           │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  Qdrant Vector Database                                │  │
│  │  - 1536-dimensional embeddings                         │  │
│  │  - HNSW index for fast search                          │  │
│  │  - Cosine similarity metric                            │  │
│  │  - Metadata filtering (conversationId, timestamp)      │  │
│  └────────────────────────────────────────────────────────┘  │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  OpenAI Embeddings API                                 │  │
│  │  - text-embedding-3-small (1536D)                      │  │
│  │  - Batch processing (up to 100 texts)                  │  │
│  │  - Background generation (WorkManager)                 │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
```

**How They Work Together:**

1. **Working Memory** holds current conversation state (fast, ephemeral)
2. **Episodic Memory** stores all conversations (persistent, searchable)
3. **Semantic Memory** enables intelligent recall (meaning-based, not keyword-based)

---

## 🎯 **Design Patterns Used**

1. **Clean Architecture** - Separation of concerns
2. **MVI (Model-View-Intent)** - Unidirectional data flow
3. **Repository Pattern** - Data source abstraction
4. **Dependency Injection** - Loose coupling
5. **Observer Pattern** - Flow for reactive updates
6. **Factory Pattern** - Retrofit service creation
7. **Builder Pattern** - OkHttp, Room builders
8. **Singleton Pattern** - Application-scoped services
9. **Strategy Pattern** - Different export formats
10. **State Pattern** - MVI state machines

---

## 📏 **Code Metrics**

### **Complexity:**

- **Cyclomatic Complexity:** Low (most methods < 5)
- **Class Size:** Small (< 300 lines)
- **Method Length:** Short (< 50 lines)
- **Nesting Depth:** Shallow (< 3 levels)

### **Maintainability:**

- **Testability:** High (interfaces, DI)
- **Modularity:** High (clear layer separation)
- **Readability:** High (KDoc, meaningful names)
- **Extensibility:** High (open for extension)

---

**This architecture supports scaling from single-user to enterprise-grade multi-user system with minimal refactoring.** 🚀

---

**Created:** 2025-01-14
**Status:** Production-ready architecture
