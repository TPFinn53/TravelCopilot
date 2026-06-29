package com.example.travelcopilot.core.event

import com.example.travelcopilot.domain.event.EventStore
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.reducer.TripReducer
import com.example.travelcopilot.domain.state.TripRuntimeState
import com.example.travelcopilot.domain.trip.effect.ISideEffectExecutor

/**
 * ============================================================
 * EVENT DISPATCHER (ORCHESTRATION LAYER)
 * ============================================================
 *
 * Responsibilities:
 * - Accept domain events
 * - Persist events (event store)
 * - Run reducer (pure state transition)
 * - Execute side effects
 * - Return new runtime state
 *
 * Must NOT:
 * - Contain business logic
 * - Know persistence details beyond EventStore
 * - Mutate state directly
 * ============================================================
 */
class EventDispatcher(
    private val eventStore: EventStore,
    private val executor: ISideEffectExecutor
) : IEventDispatcher {

    override suspend fun dispatch(
        event: TripEvent,
        currentState: TripRuntimeState
    ): TripRuntimeState {

        // =====================================================
        // 1. Persist event FIRST (event-sourcing guarantee)
        // =====================================================
        eventStore.append(event)

        // =====================================================
        // 2. Reduce state (pure function)
        // =====================================================
        val result = TripReducer.reduce(
            state = currentState,
            event = event
        )

        // =====================================================
        // 3. Execute side effects (async world)
        // =====================================================
        result.effects.forEach { effect ->
            executor.execute(effect)
        }

        // =====================================================
        // 4. Return immutable next state
        // =====================================================
        return result.state
    }
}