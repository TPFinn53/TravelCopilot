package com.example.travelcopilot.ui.map

import com.google.android.gms.maps.model.MapStyleOptions

object MapStyles {
    /**
     * Muted "Silver" style similar to Polarsteps.
     * Removes POIs and reduces contrast of roads to make travel paths pop.
     */
    val WorldMuted = MapStyleOptions(
        """
        [
          { "elementType": "geometry", "stylers": [ { "color": "#f5f5f5" } ] },
          { "elementType": "labels.icon", "stylers": [ { "visibility": "off" } ] },
          { "elementType": "labels.text.fill", "stylers": [ { "color": "#616161" } ] },
          { "elementType": "labels.text.stroke", "stylers": [ { "color": "#f5f5f5" } ] },
          { "featureType": "administrative.land_parcel", "stylers": [ { "visibility": "off" } ] },
          { "featureType": "landscape.man_made", "stylers": [ { "color": "#e0e0e0" } ] },
          { "featureType": "poi", "stylers": [ { "visibility": "off" } ] },
          { "featureType": "road", "stylers": [ { "color": "#ffffff" } ] },
          { "featureType": "road.arterial", "stylers": [ { "visibility": "off" } ] },
          { "featureType": "road.highway", "stylers": [ { "color": "#dadada" } ] },
          { "featureType": "road.highway", "elementType": "labels", "stylers": [ { "visibility": "off" } ] },
          { "featureType": "water", "stylers": [ { "color": "#c9c9c9" } ] },
          { "featureType": "water", "elementType": "labels.text.fill", "stylers": [ { "color": "#9e9e9e" } ] }
        ]
        """.trimIndent()
    )
}
