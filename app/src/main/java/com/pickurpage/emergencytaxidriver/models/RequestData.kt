package com.pickurpage.emergencydriver.models

data class RequestData(
    val __v: Int,
    val _id: String,
    val color: String,
    val created: String,
    val gpsPosition: String,
    val observations: String,
    val phoneNumber: String,
    val problem: String,
    val requestId: String,
    val vehicle: String,
    val whoCalled: String
)