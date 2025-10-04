/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ViewModels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: Repository) : ViewModel() {

    private val TAG = "LoginViewModel"
//
//    private val exceptionHandler = CoroutineExceptionHandler { coroutineContext, throwable ->
//        Log.d(TAG, ": ${throwable.localizedMessage}")
//    }

    private val _driver: MutableLiveData<Resource<Driver>> = MutableLiveData()
    private val _subscription: MutableLiveData<Resource<Subscription>> = MutableLiveData()
    private val _fcmToken: MutableLiveData<Resource<FCMToken>> = MutableLiveData()

    fun onDriver(): LiveData<Resource<Driver>> {
        return _driver
    }

    fun getDriver() {
        viewModelScope.launch() {
            _driver.value = Resource.loading()
            try {
                val response = repository.me()
                if (response.isSuccessful) {
                    _driver.value = Resource.success(response.body())
                } else {
                    _driver.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _driver.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }


    fun onSubscription(): LiveData<Resource<Subscription>> {
        return _subscription
    }


    fun getRecentSubscription() {
        viewModelScope.launch {
            _subscription.value = Resource.loading()
            try {
                val response = repository.getRecentSubscription()
                if (response.isSuccessful) {
                    _subscription.value = Resource.success(response.body())
                } else {
                    _subscription.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _subscription.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun onTokenUpdate(): LiveData<Resource<FCMToken>> {
        return _fcmToken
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