package com.pickurpage.emergencydriver.models

import android.provider.ContactsContract
import android.text.Spanned
import java.util.*


//data class Driver(
//    val _id: String,
//    val fullName: String,
//    val phoneNumber: String,
//    val phoneVerified: Boolean,
//    val postalAddress: String,
//    val personalId: String,
//    val drivingLicenseNumber: String,
//    val drivingLicenseValidUntil: Date,
//    val acceptCreditCard: Boolean,
//    val verificationStatus: String,
//    val isAvailable: Boolean,
//    val images: DriverImages,
//    val vehicle: Vehicle,
//    val geometry: GeoSchema?
//)
//
//data class Vehicle(
//    val registrationNumber: String,
//    val registrationValidUntil: Date,
//    val insuranceValidUntil: Date,
//    val passengerCapacity: Int,
//    val images: VehicleImages
//)
//
//data class DriverImages(
//    val personal: Image,
//    val personalId: Image,
//    val drivingLicense: Image
//)
//
//data class VehicleImages(
//    val registration: Image,
//    val insurance: Image
//)
//
//data class Image(
//    val public_id: String,
//    val secure_url: String,
//)

data class DriverForm(
    var fullName: String,
    var gender: DriverGender,
    var speaksEnglish: Boolean,
    var postalAddress: PostalAddressForm,
    var personalId: String,
    var drivingLicenseNumber: String,
    var drivingLicenseValidUntil: String,
    var organization: String,
    var organizationName: String,
    var email: String,
    var additionalPhoneNumber: String,
    var premiumAdText: String,
    var acceptCreditCard: Boolean,
    var vehicle: VehicleForm,
    var images: DriverImagesForm?,
)

data class DriverImagesForm(
    var profile: ImageForm?=null,
    var personalId: ImageForm?=null,
    var drivingLicense: ImageForm?=null,
)

data class VehicleForm(
    var brand: String,
    var year: Int,
    var type: String,
    var passengerCapacity: Int,
    var registrationNumber: String,
    var registrationValidUntil: String,
    var insuranceValidUntil: String,
    var images: VehicleImagesForm?
)

data class VehicleImagesForm(
    val vehicle: ImageForm?= null,
    val registration: ImageForm?= null,
    val insurance: ImageForm?= null
)

data class ImageForm(
    var name: String,
    var url: String,
)

data class PostalAddressForm(
    var street: String,
    var houseNumber: String,
    var neighbourhood: String,
    var city: String,
    var postalCode: String,
    var country: String
)

