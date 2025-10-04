package com.pickurpage.emergencydriver.ui.subscriptions

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch

class SubscriptionViewModel(private val repository: Repository) : ViewModel() {

    private val TAG = "SubscriptionViewModel"
    private val _subscription: MutableLiveData<Resource<Subscription>> = MutableLiveData()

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


}