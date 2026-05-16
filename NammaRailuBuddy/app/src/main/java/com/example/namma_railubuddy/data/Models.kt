package com.example.namma_railubuddy.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class Train(
    val trainNumber: String = "",
    val trainName: String = "",
    val schedule: Map<String, String> = emptyMap(), // StationID to ArrivalTime
    val currentPlatform: String = "TBD",
    val lastUpdated: Timestamp? = null
)

data class Station(
    val stationId: String = "",
    val stationName: String = "",
    val platformCount: Int = 0,
    val layoutUrl: String? = null
)

data class CrowdUpdate(
    val updateId: String = "",
    val trainNumber: String = "",
    val stationId: String = "",
    val reportedPlatform: String = "",
    val reporterId: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val confidence: Int = 1 // Number of users reporting same info
)

data class CoachPosition(
    val trainNumber: String = "",
    val coachOrder: List<String> = emptyList(), // ["Engine", "General", "Ladies", "S1", "S2", ...]
    val platformPosition: Map<String, Int> = emptyMap() // Coach to Position Index
)

data class Alert(
    val alertId: String = "",
    val trainNumber: String? = null,
    val stationId: String? = null,
    val message: String = "",
    val type: AlertType = AlertType.DELAY,
    val timestamp: Timestamp = Timestamp.now()
)

enum class AlertType {
    DELAY, PLATFORM_CHANGE, EMERGENCY, GENERAL
}

data class UserProfile(
    val uid: String = "",
    val phoneNumber: String = "",
    val preferredLanguage: String = "English",
    val contributionPoints: Int = 0
)
