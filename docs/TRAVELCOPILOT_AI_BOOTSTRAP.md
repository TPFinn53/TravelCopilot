
# TRAVELCOPILOT_AI_BOOTSTRAP.md

Version: Regenerated from TravelCopilot.zip
Date: 2026-06-25

## Codebase Summary

- Kotlin files: 422
- Packages: 92
- Repository-related classes/interfaces: 20
- ViewModels: 8
- Screens: 11
- DI Modules: 17

## Package Inventory (major)

- com.example.travelcopilot.ai.*
- com.example.travelcopilot.core.*
- com.example.travelcopilot.data.local.*
- com.example.travelcopilot.data.repository.*
- com.example.travelcopilot.domain.*
- com.example.travelcopilot.infra.*
- com.example.travelcopilot.ui.*
- com.example.travelcopilot.viewmodel.*

Most populated packages:
- infra.di
- domain.model
- core.context
- domain.repository
- data.local.dao
- data.local.entity
- data.local.mapper
- data.repository
- infra.network.directions
- core.voice

## Class Inventory (key architectural classes)

### Core
- TripStateMachine
- TripStateMachineFactory
- TripTransitionEngine
- ActiveTripGuard
- RoomTripTransactionManager
- TripTransactionManager
- TripSideEffectExecutor

### AI
- AIOrchestrator
- PromptAssembler
- PromptBundle
- AIProviderRouter
- OpenAIProvider
- OfflineAIProvider
- DefaultAIRepository

### Copilot
- CopilotController
- CopilotEngine
- ConversationManager
- TripCommandRouter

### Tracking
- TripTrackingEngine
- WaypointNavigationEngine
- WaypointResolutionEngine

### Runtime Context
- TripRuntimeContext
- TripRuntimeContextBuilder
- ContextSnapshot

### Service
- CopilotService

### ViewModels
- MainViewModel
- HomeViewModel
- TripViewModel
- TripMapViewModel
- ChatViewModel
- StorageViewModel
- SettingsViewModel
- WaypointViewModel

### Screens
- MainScreen
- HomeScreen
- TripScreen
- TripDetailScreen
- TripMapScreen
- MapScreen
- ChatScreen
- StorageScreen
- StorageSettingsScreen
- SettingsScreen

## Repository Inventory

Interfaces:
- IAIRepository
- IChatRepository
- ILocationRepository
- IStorageRepository
- ITripRepository
- ITripEventRepository
- ITripSnapshotRepository
- ITripWaypointRepository
- IWaypointCatalogRepository

Implementations:
- DefaultAIRepository
- ChatRepository
- LocationRepository
- StorageRepository
- TripRepository
- TripEventRepository
- TripSnapshotRepository
- TripWaypointRepository
- WaypointCatalogRepository
- SettingsRepository

## Dependency Graph Summary

UI
 -> ViewModels
 -> Domain Contracts
 -> Repository Interfaces

ViewModels
 -> Repositories
 -> State Machine
 -> Use Cases

CopilotService
 -> Voice
 -> Tracking
 -> AI
 -> Trip Lifecycle

Core
 -> Trip State Machine
 -> Transactions
 -> Event Dispatching

Infra
 -> GPS
 -> Speech
 -> OpenAI
 -> Navigation Provider

Data
 -> Room
 -> DAO
 -> Entity
 -> Mapper
 -> Repository

## Compile Risk Areas Identified

1. Navigation architecture still present:
   - WaypointNavigationEngine
   - NavigationIntentParser
   - NavigationModule
   - NavigationProviderModule
   - Google navigation infrastructure

2. Multiple map screens exist:
   - MapScreen
   - TripMapScreen

3. Legacy navigation concepts remain despite Google Maps delegation architecture.

4. StorageViewModel still contains placeholder implementations.

5. TripSideEffectExecutor contains unfinished side effects.

## TODO Inventory

TripSideEffectExecutor:
- RecalculateRoute not implemented

StorageViewModel:
- Replace trip deletion with Room DAO implementation
- Replace route deletion with DAO implementation
- Replace cache cleanup with production implementation

## Outstanding Coding Tasks

### Highest Priority

1. Complete Google Maps handoff architecture
   - Remove internal navigation ownership
   - Use intent orchestration only

2. Resolve map duplication
   - Consolidate MapScreen vs TripMapScreen

3. Finish TripSideEffectExecutor

4. Complete Storage subsystem
   - DAO-backed deletion
   - Export
   - Backup

5. Harden CopilotService recovery

### Persistence

- Verify Room is source of truth everywhere
- Remove remaining in-memory authority
- Validate trip snapshots

### Tracking

- GPS persistence verification
- Batch location storage
- Auto stop detection
- Auto event generation

### Voice

- Continuous listening
- Barge-in support
- Recovery after interruption

### AI

- Streaming responses
- Context window management
- Long-term memory integration

### Architecture Cleanup

- Remove obsolete navigation-engine concepts
- Validate one-active-trip enforcement
- Verify state-machine usage through factory pattern
- Audit Hilt bindings

## Current Architectural Observation

The codebase is significantly aligned with the TravelCopilot architecture, but still contains remnants of an internal navigation model. The largest remaining effort is enforcing the boundary:

TravelCopilot -> Planning / Orchestration
Google Maps -> Active Navigation

Any remaining navigation engine responsibilities should be removed or converted into Google Maps intent orchestration.
