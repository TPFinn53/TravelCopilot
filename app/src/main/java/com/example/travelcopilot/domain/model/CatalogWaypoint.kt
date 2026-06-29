package com.example.travelcopilot.domain.model

data class CatalogWaypoint(

    // Stable global identifier (NOT database ID)
    val id: Long,

    // Human-readable name
    val name: String,

    // Geographic position
    val lat: Double,
    val lng: Double,

    // Semantic category (fuel, food, gym, scenic, etc.)
    val category: WaypointCategory,

    // Optional enrichment fields (useful for AI + UX)
    val address: String? = null,
    val rating: Double? = null,
    val source: String? = null,   // e.g. "google_places", "osm", "manual_seed"

    // AI metadata (important for ranking engine later)
    val popularityScore: Float = 0f,
    val reliabilityScore: Float = 1f,

    // Optional tags for filtering
    val tags: List<String> = emptyList()
)