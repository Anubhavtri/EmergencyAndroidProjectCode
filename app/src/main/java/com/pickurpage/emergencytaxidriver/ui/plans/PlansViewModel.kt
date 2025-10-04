package com.pickurpage.emergencydriver.ui.plans

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import kotlinx.coroutines.launch

class PlansViewModel(private val repository: Repository) : ViewModel() {

    private val TAG = "PlansViewModel"
    private val _plans: MutableLiveData<Resource<ArrayList<Plan>>> = MutableLiveData()
    private val _paypalOrder: MutableLiveData<Resource<PaypalOrder>> = MutableLiveData()
    private val _subscription: MutableLiveData<Resource<Subscription>> = MutableLiveData()

    fun onPlans() : LiveData<Resource<ArrayList<Plan>>> {
        return _plans
    }

    fun onOrder(): LiveData<Resource<PaypalOrder>> {
        return  _paypalOrder
    }

    fun onSubscription(): LiveData<Resource<Subscription>> {
        return  _subscription
    }



    fun getPlans(countryDialCode: Int) {
        viewModelScope.launch {
            _plans.value = Resource.loading()
            try {
                val response = repository.getPlans(countryDialCode)
                if (response.isSuccessful) {
                    _plans.value = Resource.success(response.body())
                } else {
                    _plans.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                Log.d("exception", "getPlans: ${exception.localizedMessage}")
                _plans.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun createPaypalOrder(plan: Plan) {
        viewModelScope.launch {
            _paypalOrder.value = Resource.loading()
            try {
                val response = repository.createPaypalOrder(plan)
                if (response.isSuccessful) {
                    _paypalOrder.value = Resource.success(response.body())
                } else {
                    _paypalOrder.value = Resource.error(response.message(), response.code())
                }
            } catch (exception: Exception) {
                _paypalOrder.value = exception.localizedMessage?.toString()
                    ?.let { Resource.error(it, 500) }
            }
        }
    }

    fun capturePaypalOrder(paypalOrder: PaypalOrder) {
        viewModelScope.launch {
            _subscription.value = Resource.loading()
            try {
                val response = repository.capturePaypalOrder(paypalOrder)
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