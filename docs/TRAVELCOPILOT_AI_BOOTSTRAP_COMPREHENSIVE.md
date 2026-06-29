# TRAVELCOPILOT_AI_BOOTSTRAP

Generated from TravelCopilot.zip (actual source tree).

## Executive Summary
- Kotlin files: 279
- Packages: 92
- Classes/interfaces/objects: 336
- Architecture: Clean-ish MVVM + Repository + Room + Foreground Service orchestration

## Module Inventory
- core: 64 files
- domain: 48 files
- infra: 46 files
- data: 42 files
- ui: 30 files
- viewmodel: 19 files
- ai: 17 files
- engine: 2 files
- storage: 2 files
- utils: 2 files
- di: 1 files
- location: 1 files
- tracking: 1 files
- trips: 1 files

## Package Inventory
- com.example.travelcopilot (3)
- com.example.travelcopilot.ai.client (1)
- com.example.travelcopilot.ai.memory (4)
- com.example.travelcopilot.ai.orchestration (1)
- com.example.travelcopilot.ai.prompt (3)
- com.example.travelcopilot.ai.provider (6)
- com.example.travelcopilot.ai.repository (2)
- com.example.travelcopilot.core.ai (3)
- com.example.travelcopilot.core.analytics (2)
- com.example.travelcopilot.core.command (1)
- com.example.travelcopilot.core.context (10)
- com.example.travelcopilot.core.conversation (1)
- com.example.travelcopilot.core.copilot (1)
- com.example.travelcopilot.core.engine (2)
- com.example.travelcopilot.core.engine.intent (1)
- com.example.travelcopilot.core.engine.model (2)
- com.example.travelcopilot.core.engine.navigation (1)
- com.example.travelcopilot.core.engine.tracking (3)
- com.example.travelcopilot.core.engine.waypoint (1)
- com.example.travelcopilot.core.event (2)
- com.example.travelcopilot.core.geo (1)
- com.example.travelcopilot.core.model (5)
- com.example.travelcopilot.core.network (2)
- com.example.travelcopilot.core.note (1)
- com.example.travelcopilot.core.runtime (2)
- com.example.travelcopilot.core.state (4)
- com.example.travelcopilot.core.state.engine (2)
- com.example.travelcopilot.core.statemachine.trip (3)
- com.example.travelcopilot.core.transaction (3)
- com.example.travelcopilot.core.trip (3)
- com.example.travelcopilot.core.util (1)
- com.example.travelcopilot.core.voice (7)
- com.example.travelcopilot.data.geocoding (1)
- com.example.travelcopilot.data.local (4)
- com.example.travelcopilot.data.local.converter (2)
- com.example.travelcopilot.data.local.dao (8)
- com.example.travelcopilot.data.local.entity (8)
- com.example.travelcopilot.data.local.mapper (8)
- com.example.travelcopilot.data.mapper (1)
- com.example.travelcopilot.data.repository (8)
- com.example.travelcopilot.data.repository.waypoint (1)
- com.example.travelcopilot.data.store.event (1)
- com.example.travelcopilot.di (1)
- com.example.travelcopilot.domain (1)
- com.example.travelcopilot.domain.ai (3)
- com.example.travelcopilot.domain.command (2)
- com.example.travelcopilot.domain.constants (1)
- com.example.travelcopilot.domain.event (3)
- com.example.travelcopilot.domain.eventstore (1)
- com.example.travelcopilot.domain.model (14)
- com.example.travelcopilot.domain.navigation (2)
- com.example.travelcopilot.domain.reducer (2)
- com.example.travelcopilot.domain.repository (9)
- com.example.travelcopilot.domain.route (1)
- com.example.travelcopilot.domain.state (7)
- com.example.travelcopilot.domain.trip.effect (2)
- com.example.travelcopilot.engine (2)
- com.example.travelcopilot.infra.copilot (2)
- com.example.travelcopilot.infra.di (16)
- com.example.travelcopilot.infra.location (7)
- com.example.travelcopilot.infra.navigation (3)
- com.example.travelcopilot.infra.network (1)
- com.example.travelcopilot.infra.network.directions (8)
- com.example.travelcopilot.infra.network.directions.dto (1)
- com.example.travelcopilot.infra.session (1)
- com.example.travelcopilot.infra.speech (7)
- com.example.travelcopilot.location (1)
- com.example.travelcopilot.storage (2)
- com.example.travelcopilot.tracking (1)
- com.example.travelcopilot.trips (1)
- com.example.travelcopilot.ui.chat (1)
- com.example.travelcopilot.ui.components (5)
- com.example.travelcopilot.ui.main (1)
- com.example.travelcopilot.ui.navigation (5)
- com.example.travelcopilot.ui.screens (4)
- com.example.travelcopilot.ui.screens.home (4)
- com.example.travelcopilot.ui.screens.main (1)
- com.example.travelcopilot.ui.screens.map (1)
- com.example.travelcopilot.ui.screens.settings (2)
- com.example.travelcopilot.ui.screens.storage (2)
- com.example.travelcopilot.ui.storage (1)
- com.example.travelcopilot.ui.theme (3)
- com.example.travelcopilot.utils.android (1)
- com.example.travelcopilot.utils.location (1)
- com.example.travelcopilot.viewmodel.chat (1)
- com.example.travelcopilot.viewmodel.home (3)
- com.example.travelcopilot.viewmodel.main (3)
- com.example.travelcopilot.viewmodel.map (3)
- com.example.travelcopilot.viewmodel.settings (3)
- com.example.travelcopilot.viewmodel.storage (3)
- com.example.travelcopilot.viewmodel.trip (2)
- com.example.travelcopilot.viewmodel.waypoints (1)

## Repository Inventory
- IChatRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/IChatRepository.kt
- ILocationRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/ILocationRepository.kt
- IStorageRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/IStorageRepository.kt
- ITripEventRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/ITripEventRepository.kt
- ITripRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/ITripRepository.kt
- ITripSnapshotRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/ITripSnapshotRepository.kt
- ITripWaypointRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/ITripWaypointRepository.kt
- IWaypointCatalogRepository :: app/src/main/java/com/example/travelcopilot/domain/repository/IWaypointCatalogRepository.kt
- ChatRepository :: app/src/main/java/com/example/travelcopilot/data/repository/ChatRepository.kt
- LocationRepository :: app/src/main/java/com/example/travelcopilot/data/repository/LocationRepository.kt
- SettingsRepository :: app/src/main/java/com/example/travelcopilot/data/repository/SettingsRepository.kt
- StorageRepository :: app/src/main/java/com/example/travelcopilot/data/repository/StorageRepository.kt
- TripEventRepository :: app/src/main/java/com/example/travelcopilot/data/repository/TripEventRepository.kt
- TripRepository :: app/src/main/java/com/example/travelcopilot/data/repository/TripRepository.kt
- TripSnapshotRepository :: app/src/main/java/com/example/travelcopilot/data/repository/TripSnapshotRepository.kt
- TripWaypointRepository :: app/src/main/java/com/example/travelcopilot/data/repository/TripWaypointRepository.kt
- WaypointCatalogRepository :: app/src/main/java/com/example/travelcopilot/data/repository/WaypointCatalogRepository.kt
- DefaultAIRepository :: app/src/main/java/com/example/travelcopilot/ai/repository/DefaultAIRepository.kt
- IAIRepository :: app/src/main/java/com/example/travelcopilot/ai/repository/IAIRepository.kt

## Dependency Graph Summary

Application
 ├── ai
 ├── core
 ├── data
 ├── domain
 ├── infra
 ├── ui
 └── viewmodel

UI
 ↓
ViewModels
 ↓
Repositories
 ↓
Room + Infra providers

CopilotService
 ↓
TripSessionController
 ↓
Location + Voice + AI orchestration

## Compile Audit Targets
- Verify every Hilt binding.
- Verify all interface implementations.
- Verify Room DAO/entity consistency.
- Verify constructor injection graphs.
- Verify state machine integration.
- Verify Google Maps delegation boundary.

## TODO Inventory
- app/src/main/java/com/example/travelcopilot/viewmodel/storage/StorageViewModel.kt :: TODO: Replace with Room DAO:
- app/src/main/java/com/example/travelcopilot/viewmodel/storage/StorageViewModel.kt :: TODO: Replace with Room DAO deletion later
- app/src/main/java/com/example/travelcopilot/viewmodel/storage/StorageViewModel.kt :: TODO: Replace with real cache directories later
- app/src/main/java/com/example/travelcopilot/core/trip/TripSideEffectExecutor.kt :: TODO:
- app/src/main/java/com/example/travelcopilot/core/trip/TripSideEffectExecutor.kt :: TODO:
- app/src/main/java/com/example/travelcopilot/core/trip/TripSideEffectExecutor.kt :: TODO:

## Outstanding Coding Tasks
1. Stabilize CopilotService orchestration
2. Complete trip lifecycle transitions
3. Harden TripStateMachine
4. Normalize repository contracts
5. Finish location persistence pipeline
6. Implement waypoint catalog integration
7. Implement Google Maps launch orchestration
8. Finish voice session pipeline
9. Implement AI context injection
10. Implement background recovery
11. Complete storage/export system
12. Complete timeline playback system

## Recommendation
Perform a second-pass static analyzer that builds an actual symbol graph and compile graph. This bootstrap is architecture-level and not yet a compiler-level audit.