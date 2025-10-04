package com.pickurpage.emergencydriver.ui.trips

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch

class TripViewModel(private val repository: Repository) : ViewModel() {

    private val _trips: MutableLiveData<Resource<ArrayList<Trip>>> = MutableLiveData()
    private val _trip: MutableLiveData<Resource<Trip>> = MutableLiveData()

    fun onTrips(): LiveData<Resource<ArrayList<Trip>>> {
        return _trips
    }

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

    fun updateTripStatus(trip: Trip): LiveData<Resource<Trip>> {
        viewModelScope.launch {
            _trip.value = Resource.loading()
            try {
                val response = repository.updateTripStatus(trip)
                if (response.isSuccessful) {
                    _trip.value = Resource.success(response.body())
                } else {
                    _trip.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _trip.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
        return _trip
    }

}