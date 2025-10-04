package com.pickurpage.emergencydriver.ui.home

import android.location.Location
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.pickurpage.emergencydriver.api.SocketManager
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import io.socket.client.Ack
import io.socket.client.Socket
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: Repository) : ViewModel() {

    private val TAG = "HomeViewModel"

    private val _trip: MutableLiveData<Trip?> = MutableLiveData()
    private val _isConnected: MutableLiveData<Boolean> = MutableLiveData(false)
    private val _countDown: MutableLiveData<Int?> = MutableLiveData(null)
    val countDownRunning: MutableLiveData<Boolean> = MutableLiveData(false)
    private val __trip: MutableLiveData<Resource<Trip>> = MutableLiveData()

    fun onTrip(): LiveData<Trip?> {
        return _trip
    }

    fun onConnectedListener(): LiveData<Boolean> {
        return _isConnected
    }

    fun initSocket() {
        FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.addOnSuccessListener {
            Log.e("TAG","itttt"+it.toString())
            SocketManager.setSocket(it.token.toString())
            SocketManager.establishConnection()
            SocketManager.getSocket().on("NEW_BOOKING") { args ->
                if (args[0] != null) {
                    val data = args[0]
                    val gson = Gson()
                    val trip = gson.fromJson(data.toString(), Trip::class.java)
                    Log.e("TAG","booking Details=="+data.toString() )
                    Log.e("TAG","booking Detailsss=="+trip.toString() )
                    _trip.postValue(trip)
                    // May be used for acknowledgement if emitting to particular socket id, currently not used
                    if (args.size > 1 && args[1] != null) {
                        (args[1] as Ack).call("OK")
                    }
                }
            }
            SocketManager.getSocket().on(Socket.EVENT_CONNECT) {
                _isConnected.postValue(true)
            }
            SocketManager.getSocket().on(Socket.EVENT_DISCONNECT) {
                _isConnected.postValue(false)
            }
            SocketManager.getSocket().on(Socket.EVENT_CONNECT_ERROR) {
                _isConnected.postValue(false)
            }
        }
    }

    fun closeSocketConection() {
        SocketManager.closeConnection()
    }

    fun updateLocation(location: Location) {
        val mLocation = MLocation(location.latitude, location.longitude)
        val gson = Gson()
        val mLocationJson = gson.toJson(mLocation)
        SocketManager.getSocket().emit("LOCATION_UPDATE", mLocationJson)
    }

    fun updateIsAvailable(isAvailable: Boolean) {
        Log.e("TAG","isvailable"+isAvailable)
        SocketManager.getSocket().emit("IS_AVAILABLE_UPDATE", isAvailable)
    }

    private val countDownTimer = object : CountDownTimer(60000*2, 1000) {
        override fun onTick(millisUntilFinished: Long) {
            val value = (millisUntilFinished / 1000).toInt()
            _countDown.postValue(value)
            if (countDownRunning.value != true) {
                countDownRunning.postValue(true)
            }
        }

        override fun onFinish() {
            countDownRunning.postValue(false)
        }
    }

    fun cancelTimer() {
        countDownTimer.cancel()
        countDownTimer.onFinish()
        _countDown.postValue(null)
    }

    fun startTimer() {
        countDownTimer.start()
    }

    fun getCountDown(): LiveData<Int?> {
        return _countDown
    }

    fun updateTripStatus(status: TripStatus) {
        val trip = _trip.value
        if (status != TripStatus.PENDING) {
            cancelTimer()
        }

        if (trip != null) {
            trip.status = status
            Log.d(TAG, "handleNewTrip Status: "+trip.status)
            Log.d(TAG, "handleNewTrip Status trippp body: "+Gson().toJson(trip))
            SocketManager.getSocket().emit("UPDATE_STATUS", Gson().toJson(trip),Ack { args ->
                val ack = args[0]
                Log.d(TAG, "updateTripStatus: $ack")
                if (args[0] != null) {
                    val data = args[0]
                    Log.d(TAG, "handleNewTrip Status args: "+data)
                    val gson = Gson()
                    val trip = gson.fromJson(data.toString(), Trip::class.java)
                    if (trip.status == TripStatus.CANCELLED || trip.status == TripStatus.DECLINED || trip.status == TripStatus.COMPLETED) {
                        Log.d(TAG, "handleNewTrip Status args trip11: "+data)
                        _trip.postValue(null)
                    } else {
                        Log.d(TAG, "handleNewTrip Status args trip: "+data)
                        _trip.postValue(trip)
                    }
                }
            })
        }
    }

//    private val trip: MutableLiveData<Resource<Trip>> = MutableLiveData()

//    fun updateTripStatus(status: TripStatus): Resource<Trip> {
//        viewModelScope.launch() {
//            try {
//                _trip.value?.let {
//                    val response = repository.updateTripStatus(status, it._id)
//                    if (response.isSuccessful) {
//                        Resource.success(response.body())
////                        trip.value = Resource.success(response.body())
//                    } else {
////                        trip.value = Resource.error(response.message(), response.code())
//                    }
//                }
//            } catch (exception: Exception) {
////                trip.value = exception.localizedMessage?.toString()
////                    ?.let { Resource.error(it, 500) }
//            }
//        }
//    }


        fun updateDriverStatus(driverStatus: DriverStatus) {
            viewModelScope.launch {
                try {
                    val response = repository.updateDriverStatus(driverStatus)
                    Log.d("getStatus", " Succesfullll"+response.toString())

                    if (response.isSuccessful) {
                        Log.d("getStatus", " SuccesfullllYesss"+response.body())

                        //  _trip.value = Resource.success(response.body())
                        _trip.postValue(response.body())
                        Log.d("getStatus", " Succesfull")
                    } else {
                        //_trip.value = Resource.error(response.message(), response.code())

                    }
                } catch (exception: Exception) {
                }
            }
      }

//    fun updateTripStatus(trip: Trip): LiveData<Resource<Trip>> {
//        viewModelScope.launch {
//            __trip.value = Resource.loading()
//            try {
//                val response = repository.updateTripStatus(trip)
//                if (response.isSuccessful) {
//                    __trip.value = Resource.success(response.body())
//                } else {
//                    __trip.value = Resource.error(response.message(), response.code())
//                }
//            } catch (exception: Exception) {
//                __trip.value = exception.localizedMessage?.toString()
//                    ?.let { Resource.error(it, 500) }
//            }
//        }
//        return __trip
//    }

//    fun updateDriverStatusSocket(isAvailable: Boolean) {
//        SocketManager.getSocket().emit("IS_AVAILABLE_UPDATE", isAvailable)
//    }

}


/*
Log.d(TAG, "initSocket: $trip")
Log.d(TAG, "initSocket: ${trip._id}")
Log.d(TAG, "initSocket: ${trip.passengerPhoneNumber}")
Log.d(TAG, "initSocket: ${trip.status}")
Log.d(TAG, "initSocket: ${trip.origin}")
Log.d(TAG, "initSocket: ${trip.origin.address}")
Log.d(TAG, "initSocket: ${trip.origin.location}")
Log.d(TAG, "initSocket: ${trip.origin.location.longitude}")
Log.d(TAG, "initSocket: ${trip.origin.location.latitude}")
Log.d(TAG, "initSocket: ${trip.requestTime}")
Log.d(TAG, "initSocket: ${trip.tripStartTime}")
*/