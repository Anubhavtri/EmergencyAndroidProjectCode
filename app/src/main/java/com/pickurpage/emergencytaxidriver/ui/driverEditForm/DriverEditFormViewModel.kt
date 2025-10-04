package com.pickurpage.emergencydriver.ui.driverEditForm

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencytaxidriver.models.OrganizationModel
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenrated
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import com.pickurpage.emergencytaxidriver.models.orgainzationModel2
import kotlinx.coroutines.launch

class DriverEditFormViewModel(private val repository: Repository) : ViewModel() {

    private val _driver: MutableLiveData<Resource<Driver>> = MutableLiveData()
//    private val _organization: MutableLiveData<Resource<Driver>> = MutableLiveData()
    private val _organization: MutableLiveData<Resource<ArrayList<OrganizationModelAutoGenratedItem>>> = MutableLiveData()

    fun onUpdateResult() : LiveData<Resource<Driver>> {
        return  _driver
    }

    fun updateDriver(driverForm: DriverForm){
        viewModelScope.launch {
            _driver.value = Resource.loading()
            try {
                Log.e("TAG","driver -from =="+driverForm.toString())
                val response = repository.updateDriver(driverForm)
                if (response.isSuccessful) {
                    _driver.value = Resource.success(response.body())
                    Log.e("TAG","driverr=="+Resource.success(response.body()))
                } else {
                    _driver.value = Resource.error(response.message(), response.code())
                    Log.e("TAG","driverrorr=="+response.message()+"=="+response.code())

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

}