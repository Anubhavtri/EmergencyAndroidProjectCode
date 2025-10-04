package com.pickurpage.emergencydriver.ui.driverForm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencytaxidriver.models.MonitorNameList
import com.pickurpage.emergencytaxidriver.models.OrganizationModel
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenrated
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import com.pickurpage.emergencytaxidriver.models.orgainzationModel2
import kotlinx.coroutines.launch

class DriverFormViewModel(private val repository: Repository) : ViewModel() {

    private val _driver: MutableLiveData<Resource<Driver>> = MutableLiveData()
    private val _organization: MutableLiveData<Resource<ArrayList<OrganizationModelAutoGenratedItem>>> = MutableLiveData()
    private val _monitorList: MutableLiveData<Resource<ArrayList<MonitorNameList>>> = MutableLiveData()

    fun onRegisterResult() : LiveData<Resource<Driver>> {
        return  _driver
    }

    fun registerDriver(driverForm: DriverForm){
        viewModelScope.launch {
            _driver.value = Resource.loading()
            try {
                val response = repository.registerDriver(driverForm)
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

    fun getOrganization(): LiveData<Resource<ArrayList<OrganizationModelAutoGenratedItem>>> {
        viewModelScope.launch() {
            _organization.value = Resource.loading()
            try {
                val response = repository.getOrganization()
                if (response.isSuccessful) {
                    _organization.value = Resource.success(response.body())
                } else {
                    _organization.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _organization.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
        return _organization
    }

    fun getMonitorList(): LiveData<Resource<ArrayList<MonitorNameList>>> {
        viewModelScope.launch() {
            _monitorList.value = Resource.loading()
            try {
                val response = repository.getMonitorList()
                if (response.isSuccessful) {
                    _monitorList.value = Resource.success(response.body())
                } else {
                    _monitorList.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _monitorList.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
        return _monitorList
    }

}