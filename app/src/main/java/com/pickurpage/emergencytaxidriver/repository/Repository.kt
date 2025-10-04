/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.repository

import com.pickurpage.emergencydriver.api.RetrofitInstance
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencytaxidriver.models.MonitorNameList
import com.pickurpage.emergencytaxidriver.models.OrganizationModel
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenrated
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import com.pickurpage.emergencytaxidriver.models.orgainzationModel2
import retrofit2.Response

class Repository {

    suspend fun me(): Response<Driver> {
        return RetrofitInstance.apiClient.me()
    }

    suspend fun registerDriver(driverForm: DriverForm): Response<Driver> {
        return RetrofitInstance.apiClient.registerDriver(driverForm)
    }

    suspend fun updateDriver(driverForm: DriverForm): Response<Driver> {
        return RetrofitInstance.apiClient.updateDriver(driverForm)
    }

//    suspend fun updateTripStatus(status: TripStatus, tripId: String): Response<Trip> {
//        return RetrofitInstance.apiClient.updateTripStatus(status, tripId)
//    }

    suspend fun getTrips(): Response<ArrayList<Trip>> {
        return RetrofitInstance.apiClient.getTrips()
    }
    suspend fun getOrganization(): Response<ArrayList<OrganizationModelAutoGenratedItem>> {
        return RetrofitInstance.apiClient.getOrganisationId()
    }
    suspend fun updateTripStatus(trip: Trip): Response<Trip> {
        return RetrofitInstance.apiClient.updateTripStatus(trip)
    }

    suspend fun getPlans(countryDialCode: Int): Response<ArrayList<Plan>> {
        return RetrofitInstance.apiClient.getPlans(countryDialCode)
    }

    suspend fun getMyPlan(): Response<Plan> {
        return RetrofitInstance.apiClient.getMyPlan()
    }

    suspend fun createPaypalOrder(plan: Plan): Response<PaypalOrder> {
        return RetrofitInstance.apiClient.createPaypalOrder(plan)
    }

    suspend fun capturePaypalOrder(paypalOrder: PaypalOrder): Response<Subscription> {
        return RetrofitInstance.apiClient.capturePaypalOrder(paypalOrder)
    }

    suspend fun getRecentSubscription(): Response<Subscription> {
        return RetrofitInstance.apiClient.getRecentSubscription()
    }

    suspend fun updateFcmToken(fcmToken: FCMToken): Response<FCMToken> {
        return RetrofitInstance.apiClient.updateFcmToken(fcmToken)
    }

    suspend fun getNotification(): Response<Any> {
        return RetrofitInstance.apiClient.getNotification()
    }

    suspend fun updateDriverStatus(driverStatus: DriverStatus): Response<Trip> {
        return RetrofitInstance.apiClient.updateDriverOnline(driverStatus)
    }

    suspend fun getMonitorList(): Response<ArrayList<MonitorNameList>> {
        return RetrofitInstance.apiClient.getMonitorList()
    }

}