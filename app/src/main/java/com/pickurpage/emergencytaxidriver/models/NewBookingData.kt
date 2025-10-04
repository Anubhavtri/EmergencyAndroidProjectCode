package com.pickurpage.emergencydriver.models

data class NewBookingData(
    val destination: Destination,
    val distanceText: String,
    val durationText: String,
    val emergencyCode: String,
    val emergencyName: String,
    val emergencyPhoneNumber: String,
    val emergencyTime: String,
    val modalColor: String,
    val modalGpsPosition: String,
    val modalObservations: String,
    val modalPhoneNumber: String,
    val modalProblem: String,
    val modalVehicle: String,
    val modalWhoCalled: String,
    val monitorName: String,
    val origin: Origin
)