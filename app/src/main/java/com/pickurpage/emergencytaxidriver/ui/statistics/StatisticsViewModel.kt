package com.pickurpage.emergencydriver.ui.statistics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch

class StatisticsViewModel(private val repository: Repository) : ViewModel() {

    private val _trips: MutableLiveData<Resource<ArrayList<Trip>>> = MutableLiveData()

    fun getTrips(): LiveData<Resource<ArrayList<Trip>>> {
        viewModelScope.launch() {
            _trips.value = Resource.loading()
            try {
                val response = repository.getTrips()
                if (response.isSuccessful) {
                    _trips.value = Resource.success(response.body())
                } else {
                    _trips.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _trips.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
        return _trips
    }

}