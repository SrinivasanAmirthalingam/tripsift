package com.tripsift.app

data class RideRules(
    val minTripKm: Double,
    val maxTripKm: Double,
    val minPickupKm: Double,
    val minRatePerKm: Double
) {
    fun evaluate(ride: RideInfo): String {
        if (ride.tripKm == null || ride.pickupKm == null || ride.fare == null)
            return "Could not identify all booking details"
        if (ride.tripKm < minTripKm) return "Trip distance is below minimum"
        if (ride.tripKm > maxTripKm) return "Trip distance is above maximum"
        if (ride.pickupKm < minPickupKm) return "Pickup distance is below minimum"
        val rate = ride.fare / ride.tripKm
        if (rate < minRatePerKm) return "Rate per km is below your minimum"
        return "MATCH — estimated ₹${"%.2f".format(rate)} per km"
    }
}

data class RideInfo(
    val tripKm: Double?,
    val pickupKm: Double?,
    val fare: Double?
)
