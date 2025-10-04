/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

import android.provider.ContactsContract
import java.util.*

data class Driver(
    var _id: String?,
    var fullName: String?,
    var gender: DriverGender?,
    var speaksEnglish: Boolean?,
    var phoneNumber: String?,
    var phoneVerified: Boolean?,
    var postalAddress: PostalAddress?,
    var personalId: String?,
    var drivingLicenseNumber: String?,
    var email: String?,
    var additionalPhoneNumber: String?,
    var premiumAdText: String?,
    var organization:  String?,
    var organizationName:  String?,
    var adminMessage: String?,
    var drivingLicenseValidUntil: Date?,
    var acceptCreditCard: Boolean?,
    var verificationStatus: VerificationStatus?,
    var isAvailable: Boolean?,
    var images: DriverImages?,
    var vehicle: Vehicle?,
    var geometry: GeoSchema?
)

data class Vehicle(
    var brand: String,
    var year: Int,
    var type: String,
    var registrationNumber: String?,
    var registrationValidUntil: Date?,
    var insuranceValidUntil: Date?,
    var passengerCapacity: Int?,
    var images: VehicleImages?
)

data class DriverImages(
    var profile: Image?,
    var personalId: Image?,
    var drivingLicense: Image?
)

data class VehicleImages(
    var vehicle: Image?,
    var registration: Image?,
    var insurance: Image?
)

data class Image(
    var name: String?= null,
    var url: String?= null,
)

data class PostalAddress(
    var street: String?,
    var houseNumber: String?,
    var neighbourhood: String?,
    var city: String?,
    var postalCode: String?,
    var country: String?
)

data class GeoSchema(
    val type: String?,
    val coordinates: DoubleArray?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as GeoSchema

        if (type != other.type) return false
        if (!coordinates.contentEquals(other.coordinates)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + coordinates.contentHashCode()
        return result
    }
}

enum class ImageType {
    PROFILE, PERSONAL_ID, DRIVING_LICENSE, VEHICLE, VEHICLE_REGISTRATION, VEHICLE_INSURANCE
}

enum class VerificationStatus {
    PENDING,
    APPROVED,
    BLOCKED,
    DECLINED
}

enum class DriverGender {
    MALE,
    FEMALE,
}



enum class Direction {
    NORTH, SOUTH, WEST, EAST
}