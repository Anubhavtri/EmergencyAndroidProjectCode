/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ViewModels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.Response

class LoginViewModel(private val repository: Repository) : ViewModel() {

    companion object {
        private const val TAG = "LoginViewModel"
    }
//
//    private val exceptionHandler = CoroutineExceptionHandler { coroutineContext, throwable ->
//        Log.d(TAG, ": ${throwable.localizedMessage}")
//    }

    val driver: MutableLiveData<Resource<Driver>> = MutableLiveData()
    private val _fcmToken: MutableLiveData<Resource<FCMToken>> = MutableLiveData()

    fun me() {
        viewModelScope.launch() {
            driver.value = Resource.loading()
            try {
                val response = repository.me()
                if (response.isSuccessful) {
                    driver.value = Resource.success(response.body())
                } else {
                    driver.value = Resource.error( response.message(), response.code())
                }
            } catch (exception: Exception) {
                driver.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun registerDriver(driverForm: DriverForm) {
        viewModelScope.launch {
            driver.value = Resource.loading()
            try {
                val response = repository.registerDriver(driverForm)
                if (response.isSuccessful) {
                    driver.value = Resource.success(response.body())
                } else {
                    driver.value = Resource.error( response.message(), response.code())
                }
            } catch (exception: Exception) {
                driver.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            } catch (exception: IOException) {
                driver.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun updateFcmToken(fcmToken: FCMToken) {
        viewModelScope.launch {
            _fcmToken.value = Resource.loading()
            try {
                val response = repository.updateFcmToken(fcmToken)
                if (response.isSuccessful) {
                    _fcmToken.value = Resource.success(response.body())
                } else {
                    _fcmToken.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _fcmToken.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }
}