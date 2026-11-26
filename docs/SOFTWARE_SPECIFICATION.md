# TravelCopilot Software Specification

## Project Overview

**Project Name:** TravelCopilot
**Platform:** Android
**Primary Language:** Kotlin
**Architecture Style:** Offline-first MVVM with Repository Pattern
**UI Framework:** Jetpack Compose
**Current State:** Architecture lock and feature finalization phase

TravelCopilot is an AI-powered road trip companion application designed for travelers, van life users, and long-distance drivers. The application provides conversational AI assistance, trip management, voice interaction, contextual awareness, and persistent offline storage.

The application is designed to function reliably in low-connectivity and offline environments while maintaining a modular architecture capable of future AI and navigation expansion.

---

# 1. Vision and Product Goals

## Primary Vision

TravelCopilot aims to become a persistent AI road companion capable of:

* Understanding trip context in real time
* Operating primarily through voice interaction
* Assisting while driving with minimal distraction
* Persisting memories and trip history locally
* Providing intelligent summaries and contextual assistance
* Remaining fully functional offline whenever possible

## Core Design Principles

### Offline-First

All critical functionality must continue operating without network connectivity.

### Safety-Oriented Interaction

Voice-first interaction and low-distraction UX are prioritized.

### Modular Architecture

All major systems must remain independently replaceable.

### Local Ownership of Data

User data remains stored locally unless explicit cloud synchronization is added in future versions.

### Persistent Context Awareness

The AI system maintains awareness of:

* Active trip state
* Location context
* Conversation history
* User memories
* Recent events
* Driving state and timing

---

# 2. Technology Stack

## Platform

* Android SDK 36 (Baklava)
* Minimum SDK 26
* Target SDK 36
* JVM Target 17
* Optimized for: Motorola Moto G Stylus (2025)

## Core Technologies

| Category             | Technology                    |
| -------------------- | ----------------------------- |
| Language             | Kotlin                        |
| UI                   | Jetpack Compose               |
| Dependency Injection | Hilt                          |
| Persistence          | Room Database                 |
| Reactive Streams     | Kotlin Flow                   |
| Async Operations     | Kotlin Coroutines             |
| Wake-Word Engine     | Picovoice Porcupine           |
| Speech Recognition   | Android Speech APIs           |
| Text-to-Speech       | Android TTS                   |
| Mapping              | Google Maps Compose           |
| Storage              | DataStore Preferences         |
| Location             | Google Play Services Location |
| File Access          | Android DocumentFile API      |

---

# 3. High-Level Architecture

## Architectural Pattern

TravelCopilot uses:

* MVVM
* Repository Pattern
* Service-Oriented Background Processing (START_STICKY)
* Reactive State Management
* Single Source of Truth persistence model

## Layered Architecture

```text
UI Layer (Jetpack Compose)
        ↓
ViewModel Layer
        ↓
Core Engine / Conversation Layer
        ↓
Repository Layer
        ↓
Room Database + DataStore
        ↓
Android Platform Services
```

---

# 4. Application Modules

## 4.1 UI Layer

### Responsibilities

* Rendering Compose UI
* Handling user interaction
* Observing ViewModel state
* Navigation
* Voice interaction controls
* Displaying trip and chat information
* Runtime permission handling (Location, Audio, Notifications)

### Primary Components

| Component             | Purpose                   |
| --------------------- | ------------------------- |
| MainActivity          | Application entry point   |
| AppNavigation         | Navigation graph          |
| ChatScreen            | AI conversation UI        |
| TripScreen            | Trip management UI        |
| TripDetailScreen      | Detailed trip information |
| TripMapScreen         | Map visualization         |
| SettingsScreen        | Application configuration |
| StorageSettingsScreen | Storage management        |

### Shared UI Components

* ChatInput
* MessageList
* CopilotControls
* VoiceIndicator
* MicrophonePermissionGate

---

## 4.2 ViewModel Layer

### Responsibilities

* UI state management
* Flow collection
* Business coordination
* Lifecycle-aware state retention
* Interaction orchestration

### ViewModels

| ViewModel         | Responsibility                   |
| ----------------- | -------------------------------- |
| MainViewModel     | Application-level coordination   |
| ChatViewModel     | Conversation state and messaging |
| TripViewModel     | Trip lifecycle management        |
| SettingsViewModel | User settings and preferences    |

---

## 4.3 Core Engine Layer

The core engine layer contains the application intelligence and orchestration systems.

### Major Systems

| Component              | Purpose                           |
| ---------------------- | --------------------------------- |
| CopilotEngine          | Central AI orchestration engine   |
| ConversationManager    | Conversation lifecycle management |
| VoiceCommandParser     | Voice command interpretation      |
| NavigationIntentParser | Navigation command extraction     |
| TripStateMachine       | Trip state transitions            |
| ContextProvider        | Context aggregation system        |

---

# 5. Context System Architecture

The context system is a foundational feature of TravelCopilot.

## Purpose

The context system builds a unified contextual snapshot for AI responses and future proactive assistance.

## ContextSnapshot

The ContextSnapshot model aggregates:

* Active trip metadata
* Location data and human-readable place information
* Timing information
* Driving duration
* Idle duration
* Recent trip events
* Conversation history
* Memory context

## Context Modules

| Module          | Purpose                                               |
| --------------- | ----------------------------------------------------- |
| LocationContext | GPS, geographic state, and human-readable place info |
| TimeContext     | Temporal awareness                                    |
| SignalContext   | Device and environment signals                        |
| TripContext     | Active trip state                                     |
| MemoryContext   | Persistent memory references                          |

## Context Design Goals

* AI prompt grounding
* Future proactive behavior
* Trip summarization
* Smart event detection
* Long-term memory integration

---

# 6. Trip Management System

## Purpose

The trip management system controls the lifecycle of user journeys.

## Domain Model

### Trip

Represents a complete travel session.

### Trip States

| State     | Description                                     |
| --------- | ----------------------------------------------- |
| Idle      | No active trip session                          |
| Starting  | Service initializing and hardware warm-up       |
| Active    | Live tracking and AI assistance active          |
| Pausing   | Transitioning to paused state                   |
| Paused    | Movement tracking suspended                     |
| Resuming  | Restoring active tracking                       |
| Stopping  | Finalizing logs and closing resources           |
| Completed | Trip successfully finished and archived         |
| Error     | Terminal state requiring recovery or user action |

## State Machine

Trip state transitions are managed by:

* TripStateMachine
* TripAction
* TripState

## Core Requirements

* Only one active trip allowed
* All trip events tied to trip ID
* State transitions must be deterministic
* Persistent recovery after process death

---

# 7. Event Logging System

## Purpose

The event logging system records structured events during travel.

## Event Types

Examples include:

* Stops
* Notes
* Voice actions
* AI interactions
* State changes
* Navigation-related actions

## Core Components

| Component           | Purpose                  |
| ------------------- | ------------------------ |
| TripEventEntity     | Persistent event storage |
| TripEventRepository | Event data access        |
| TripEventDao        | Database operations      |
| TripAnalytics       | Analytical processing    |
| TripSummary         | Summary generation       |

## Design Goals

* Timeline reconstruction
* Future analytics
* AI summarization support
* Event replay capabilities

---

# 8. AI Conversation System

## Purpose

The conversation system enables persistent contextual interaction with the AI companion.

## Core Components

| Component           | Purpose                    |
| ------------------- | -------------------------- |
| ConversationManager | Conversation orchestration |
| ChatRepository      | Message persistence        |
| ChatMessage         | Domain message model       |
| ChatStreamEvent     | Streaming message events   |
| CopilotResponse     | AI response container      |
| CopilotEventBus     | Internal event propagation |

## Functional Requirements

### Messaging

* Persist all conversations locally
* Support future streaming responses
* Associate messages with active trips
* Preserve conversation ordering

### Context Awareness

Responses should eventually consider:

* Current location
* Trip duration
* Recent events
* Conversation history
* Stored memories

### Companion Modes

The architecture supports future AI personality and interaction modes through:

* CompanionMode

---

# 9. Voice Interaction System

## Purpose

The voice system enables hands-free interaction.

## Voice Input Pipeline

```text
Microphone
    ↓
AudioCaptureManager
    ↓
WakeWordDetector (Porcupine)
    ↓
VoiceInputManager (SpeechRecognizer)
    ↓
VoiceCommandParser
    ↓
CopilotEngine
```

## Voice Output Pipeline

```text
CopilotEngine
    ↓
VoiceOutputManager
    ↓
TextToSpeechManager
    ↓
Audio Output
```

## Voice Components

| Component             | Purpose                                         |
| --------------------- | ----------------------------------------------- |
| AudioCaptureManager   | High-efficiency low-level audio stream provider |
| WakeWordDetector      | Porcupine engine for "always-on" detection      |
| VoiceInputManager     | Single-shot speech recognition control          |
| VoiceOutputManager    | Speech output coordination                      |
| SpeechController      | Voice orchestration                             |
| TextToSpeechManager   | Android TTS wrapper                             |
| VoiceListener         | Voice event callbacks                           |
| AudioAmplitudeManager | Reactive amplitude monitoring from shared stream |
| VoiceStateHolder      | Reactive voice state tracking                   |

## Voice States

The system tracks:

* Idle
* Listening (Wake-word or Command)
* Processing
* Speaking
* Error

## Functional Implementation

* **Always-On Wake Word:** Uses a dedicated `AudioRecord` loop in `CopilotService` to feed the Porcupine engine.
* **Driver-Safe Recognition:** Only triggers full speech recognition after the wake-word is confirmed, avoiding OS timeouts and reducing power consumption.
* **Auto-Resumption:** System automatically resumes background listening after a voice transaction completes.

---

# 10. Location System

## Purpose

The location system provides real-time environmental awareness.

## Components

| Component        | Purpose                     |
| ---------------- | --------------------------- |
| LocationProvider | Location source abstraction |
| LocationHelper   | Location operations         |
| ReverseGeocoder  | Address resolution          |
| LocationUtils    | Utility calculations        |
| LocationData     | Unified location model      |

## Current Capabilities

* GPS acquisition
* Reverse geocoding
* Place name resolution
* Context integration

## Planned Capabilities

* Route tracking
* Route replay
* Smart stop detection
* Movement classification
* Fatigue estimation
* Geofencing

---

# 11. Persistence Layer

## Architecture

The persistence layer uses Room Database as the primary source of truth.

## Database

### AppDatabase

Central Room database implementation.

## Entities

| Entity                | Purpose                            |
| --------------------- | ---------------------------------- |
| TripEntity            | Trip persistence                   |
| TripEventEntity       | Event persistence                  |
| ChatMessageEntity     | Conversation persistence           |
| MemoryItem            | AI memory persistence              |
| TripLocationEntity    | GPS breadcrumb persistence         |
| WaypointEntity        | Trip-specific waypoint persistence |
| TripSnapshotEntity    | State snapshot persistence         |
| TransitionLogEntity   | State machine transition logging    |
| CatalogWaypointEntity | Shared waypoint catalog            |

## DAOs

| DAO          | Responsibility       |
| ------------ | -------------------- |
| TripDao      | Trip database access |
| TripEventDao | Event access         |
| ChatDao      | Chat message access  |
| MemoryDao    | Memory persistence   |

---

# 12. Storage Management

## Components

| Component      | Purpose                                |
| -------------- | -------------------------------------- |
| StorageManager | External/internal storage coordination |
| DataStore      | Preferences persistence                |

## Responsibilities

* Settings persistence
* Export/import support foundation
* File management
* User-selected storage locations

---

# 13. Dependency Injection

## Framework

Hilt dependency injection is used across the application.

## DI Modules

| Module           | Responsibility             |
| ---------------- | -------------------------- |
| CoreModule       | Core engine dependencies   |
| DatabaseModule   | Room database provisioning |
| RepositoryModule | Repository bindings        |
| LocationModule   | Location services          |
| SpeechModule     | Voice system provisioning  |

---

# 14. Navigation Architecture

## Framework

Jetpack Navigation Compose

---

# 15. Background Service Architecture

## CopilotService

The CopilotService is the persistent orchestration layer.

## Responsibilities

* Continuous wake-word monitoring
* Voice coordination
* AI orchestration
* Background persistence
* Long-running operations
* Handles onStartCommand with START_STICKY for OS recovery

---

# 16. State Management

## Reactive Architecture

The application relies heavily on:

* Kotlin Flow
* StateFlow
* Compose state observation
* Immutable UI state

---

# 17. Security and Privacy

## Privacy Philosophy

TravelCopilot prioritizes local user ownership of data.

---

# 18. Performance Requirements

## General Requirements

### Voice Interaction

* Low-latency wake-word detection (Porcupine)
* Fast speech recognition recovery
* Minimal audio interruption

---

# 19. Reliability Requirements

## Requirements

* Recover from process death (START_STICKY service)
* Maintain trip integrity
* Preserve conversation history
* Background service manages hardware resources (Mic) safely

---

# 20. Current Locked Architecture

## Confirmed Architectural Decisions

### Locked

* Kotlin + Compose stack
* Offline-first design
* MVVM architecture
* Repository pattern
* Room as source of truth
* Hilt dependency injection
* ContextSnapshot architecture
* Persistent conversation model
* Voice-first interaction strategy
* Picovoice Porcupine as Wake-Word engine
* Single-shot SpeechRecognizer command processing
* Background CopilotService orchestration (Android 16 / API 36 Target)
* Motorola Moto G Stylus (2025) hardware target

---

# 21. Planned Future Features

## AI Enhancements

* Contextual proactive assistance
* Daily travel summaries
* Intelligent journaling
* Memory reinforcement

---

# 22. Recommended Immediate Priorities

## Stabilization Priorities

1. Finalize trip state transitions
2. Stabilize CopilotService lifecycle
3. Improve persistence recovery logic
4. Finalize ContextSnapshot contract
5. Consolidate event taxonomy
6. Finalize repository boundaries

---

# 24. Final Product Definition

TravelCopilot is defined as:

> An offline-first AI travel companion for Android that combines trip management, contextual awareness, persistent memory, voice interaction (via Porcupine wake-word), and conversational assistance into a unified road-trip operating system.
