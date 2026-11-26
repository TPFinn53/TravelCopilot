package com.example.travelcopilot.ui.auto.screens

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.*
import com.example.travelcopilot.data.local.entity.TripSummaryEntity
import com.example.travelcopilot.viewmodel.auto.AutoTripViewModel

class SummaryScreen(
    carContext: CarContext,
    private val viewModel: AutoTripViewModel
) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val summaries = viewModel.summaries.value
        
        if (summaries.isEmpty()) {
            return MessageTemplate.Builder("No summaries available for this trip yet.")
                .setTitle("Trip Summaries")
                .setHeaderAction(Action.BACK)
                .build()
        }

        val listBuilder = ItemList.Builder()
        
        // UX Hardening: Limit to 6 items for automotive safety/compliance
        summaries.take(6).forEach { summary ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("${summary.summaryType} - ${formatDate(summary.generatedAt)}")
                    .addText(summary.content.take(100) + "...")
                    .setOnClickListener {
                        screenManager.push(SummaryDetailScreen(carContext, summary))
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setTitle("Trip Summaries")
            .setHeaderAction(Action.BACK)
            .build()
    }

    private fun formatDate(timestamp: Long): String {
        return java.text.DateFormat.getDateTimeInstance().format(java.util.Date(timestamp))
    }
}

class SummaryDetailScreen(
    carContext: CarContext,
    private val summary: TripSummaryEntity
) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        return LongMessageTemplate.Builder(summary.content)
            .setTitle("Summary Detail")
            .setHeaderAction(Action.BACK)
            .build()
    }
}
