package com.pickurpage.emergencydriver.ui.settings

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch
import retrofit2.Response

class SettingsViewModel(private val repository: Repository) : ViewModel() {

    private val _myPlan: MutableLiveData<Resource<Plan>> = MutableLiveData()

    fun onMyPlan() : LiveData<Resource<Plan>> {
        return _myPlan
    }

    fun getMyPlan() {
        viewModelScope.launch {
            _myPlan.value = Resource.loading()
            try {
                val response = repository.getMyPlan()
                if (response.isSuccessful) {
                    _myPlan.value = Resource.success(response.body())
                } else {
                    _myPlan.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _myPlan.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun getNotification() {
        viewModelScope.launch {
            try {
                val response = repository.getNotification()
                if (response.isSuccessful) {
                    Log.d("getNotification", "getNotification: Succensfull")
                } else {
                }
            } catch (exception: Exception) {
            }
        }
    }

}