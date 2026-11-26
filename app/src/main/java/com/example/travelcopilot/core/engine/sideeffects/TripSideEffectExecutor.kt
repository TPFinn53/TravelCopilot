package com.example.travelcopilot.core.engine.sideeffects

import com.example.travelcopilot.ai.memory.TripAIContextBuilder
import com.example.travelcopilot.ai.prompt.PromptAssembler
import com.example.travelcopilot.ai.provider.IAIProvider
import com.example.travelcopilot.domain.event.EventStore
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.trip.effect.ISideEffectExecutor
import com.example.travelcopilot.domain.trip.effect.SideEffect

class TripSideEffectExecutor(
    private val aiContextBuilder: TripAIContextBuilder,
    private val promptAssembler: PromptAssembler,
    private val aiProvider: IAIProvider,
    private val eventStore: EventStore,
    private val tripRepository: ITripRepository
) : ISideEffectExecutor {

    override suspend fun execute(
        effect: SideEffect
    ) {

        when (effect) {

            // =====================================================
            // AI REQUEST
            // =====================================================

            is SideEffect.RequestAI -> {

                val aiContext =
                    aiContextBuilder.build(
                        tripId = effect.tripId
                    )

                val promptBundle =
                    promptAssembler.assemble(
                        context = aiContext,
                        userMessage = effect.prompt
                    )

                val response =
                    aiProvider.complete(
                        promptBundle
                    )

                eventStore.append(
                    TripEvent.AiMessage(
                        timestamp = System.currentTimeMillis(),
                        tripId = effect.tripId,
                        text = response
                    )
                )
            }

            // =====================================================
            // STATE PERSISTENCE
            // =====================================================

            is SideEffect.PersistState -> {

                val runtime = effect.state

                val trip =
                    tripRepository.getTrip(
                        runtime.tripId
                    ) ?: return

                tripRepository.updateTrip(
                    trip.copy(
                        state = runtime.lifecycle,
                        lastUpdatedAt = runtime.lastUpdatedAt
                    )
                )
            }

            // =====================================================
            // ROUTE RECALCULATION
            // =====================================================

            is SideEffect.RecalculateRoute -> {

                // TODO:
                // routeEngine.recalculate(effect.tripId)
            }

            // =====================================================
            // START NAVIGATION
            // =====================================================

            is SideEffect.StartNavigation -> {

                // TODO:
                // navigationEngine.start(effect.routeId)
            }

            // =====================================================
            // ANALYTICS
            // =====================================================

            is SideEffect.EmitAnalytics -> {

                // TODO:
                // telemetry.log(
                //     effect.event,
                //     effect.data
                // )
            }
        }
    }
}