/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.api

import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException
import java.util.concurrent.TimeUnit

//object SocketManager {
//
//    lateinit var mSocket: Socket
//
//    @Synchronized
//    fun setSocket(token: String) {
//        try {
//            val query = "x-firebase-token=${token}"
//            val options = IO.Options.builder().setQuery(query).build()
//            mSocket = IO.socket(Constants.SOCKET_URL, options)
//        } catch (e: URISyntaxException) {
//
//        }
//    }
//
//    @Synchronized
//    fun getSocket(): Socket {
//        return mSocket
//    }
//
//    @Synchronized
//    fun establishConnection() {
//        mSocket.connect()
//    }
//
//    @Synchronized
//    fun closeConnection() {
//        mSocket.disconnect()
//    }
//}
//
object SocketManager {

    private const val TAG = "SocketManager"
    private lateinit var mSocket: Socket

    fun setSocket(token: String) {
        try {
            val query = "x-firebase-token=${token}"
            val options = IO.Options.builder().setQuery(query).build()
            mSocket = IO.socket(Constants.SOCKET_URL, options)
        } catch (e: URISyntaxException) {
            Log.e(TAG, "URISyntaxException setSocket: ${e.localizedMessage}", )
        }
    }

    fun getSocket(): Socket {
        return mSocket
    }

    fun establishConnection() {
        Log.d(TAG, "establishConnection: ${mSocket.isActive} ${mSocket.connected()}")
        if (!mSocket.isActive) {
            mSocket.connect()
//            handleEvents()
        }
    }

    fun closeConnection() {
        if (mSocket.connected()) {
            mSocket.disconnect()
        }
    }

//    fun handleEvents() {
//        mSocket.on(Socket.EVENT_CONNECT) {
//            Log.d(TAG, "handleEvents: EVENT_CONNECT")
//        }
//        mSocket.on(Socket.EVENT_CONNECT_ERROR) {
//            Log.d(TAG, "handleEvents: EVENT_CONNECT_ERROR")
//        }
//        mSocket.on(Socket.EVENT_DISCONNECT) {
//            Log.d(TAG, "handleEvents: EVENT_DISCONNECT")
//        }
//    }
}