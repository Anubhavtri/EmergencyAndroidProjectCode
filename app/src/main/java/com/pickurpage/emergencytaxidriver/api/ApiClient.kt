/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.api

import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencytaxidriver.models.MonitorNameList
import com.pickurpage.emergencytaxidriver.models.OrganizationModel
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenrated
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import com.pickurpage.emergencytaxidriver.models.orgainzationModel2
import retrofit2.Response
import retrofit2.http.*


interface ApiClient {

    @GET("driver")
    suspend fun me(): Response<Driver>

    @POST("driver")
    suspend fun registerDriver(@Body driverForm: DriverForm): Response<Driver>

    @PATCH("driver")
    suspend fun updateDriver(@Body driverForm: DriverForm): Response<Driver>

    @POST("driver/trip")
    suspend fun updateTripStatus(@Body trip: Trip): Response<Trip>

    @GET("driver/trip")
    suspend fun getTrips(): Response<ArrayList<Trip>>

    @GET("admin/organization")
    suspend fun getOrganisationId(): Response<ArrayList<OrganizationModelAutoGenratedItem>>

    @GET("driver/plans")
    suspend fun getPlans(@Query("countryDialCode") countryDialCode: Int): Response<ArrayList<Plan>>

    @GET("driver/my-plan")
    suspend fun getMyPlan(): Response<Plan>

    @POST("driver/paypal/create-order")
    suspend fun createPaypalOrder(@Body planId: Plan): Response<PaypalOrder>

    @POST("driver/paypal/capture-order")
    suspend fun capturePaypalOrder(@Body paypalOrder: PaypalOrder): Response<Subscription>

    @GET("driver/subscription/recent")
    suspend fun getRecentSubscription(): Response<Subscription>

    @POST("driver/update-fcm-token")
    suspend fun updateFcmToken(@Body fcmToken: FCMToken): Response<FCMToken>

    @GET("driver/get-notification")
    suspend fun getNotification(): Response<Any>

    @PUT("driver/is-online")
    suspend fun updateDriverOnline(@Body status: DriverStatus): Response<Trip>

    @GET("admin/monitor/monitorName/monitor")
    suspend fun getMonitorList(): Response<ArrayList<MonitorNameList>>
}