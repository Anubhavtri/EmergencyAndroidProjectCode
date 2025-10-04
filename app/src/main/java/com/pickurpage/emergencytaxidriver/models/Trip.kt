/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

import com.pickurpage.emergencydriver.models.NewBookingData
import com.pickurpage.emergencydriver.models.RequestData
import java.util.*

class Trip(
    var _id: String,
    var passengerName: String,
    var passengerPhoneNumber: String,
    var origin: TripAddress,
    var destination: TripAddress,
    var distance: Int,
    var duration: Int,
    var distanceText: String,
    var durationText: String,
    var status: TripStatus,
    var requestTime: Date,
    var standardDuration: Float,
    var fare: Float,
    var tripStartTime: Date?,
    var tripEndTime: Date?,
    var requestData : RequestData,
    var emergencyDetail : NewBookingData
) {
}

class TripAddress(var address: String, var location: Location)

//class Location(var latitude: Double, var longitude: Double)

enum class TripStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    STARTED,
    COMPLETED,
    CANCELLED,
    DISPATCHED,
    SOLVED,
    ACTIVE
}