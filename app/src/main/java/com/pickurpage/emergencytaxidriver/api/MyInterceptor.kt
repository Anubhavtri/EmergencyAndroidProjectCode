/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.api

import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit

class MyInterceptor : Interceptor {

    companion object {
        private const val TAG = "MyInterceptor"
    }

    override fun intercept(chain: Interceptor.Chain): Response {

        try {
            val result =
                Tasks.await(FirebaseAuth.getInstance().getAccessToken(false), 10, TimeUnit.SECONDS)
            val token = result.token
            Log.d(TAG, "intercept token: ${result.token}")
            Log.d(TAG, "intercept tokenrrrr:="+ token)

            if (token == null) {
                val request = chain.request()
                    .newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .addHeader("X-Platform", "Android")
                    .addHeader("Accept-Encoding", "gzip, compress, br")
                    .build()
                return chain.proceed(request)
            }
            val request = chain.request()
                .newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("X-Platform", "Android")
                .addHeader("Accept-Encoding", "gzip, compress, br")
                .addHeader("X-Firebase-token", "$token")
                .build()
            val response = chain.proceed(request)
//        Log.d(TAG, "intercept: ${response.code}")
            return response
        } catch (exception: Exception) {
            Log.d(TAG, "intercept: ${exception.localizedMessage}")
            return chain.proceed(chain.request())
        }

    }
}

//override fun gfgInter(chain: GfgInteror.Chain): Response {
//    val gfgAuthToken = // our access Token
//    val ourRequest = chain.ourRequest().newBuilder()
//        .addHeader("Authorization", gfgAuthToken)
//        .build()
//    val response = chain.proceed(ourRequest)
//    if (response.code() == 401) {
//        val newToken: String =
//            if (newToken != null) {
//                val newOurRequest =  chain.ourRequest().newBuilder()
//                    .addHeader("GFGAuth", newToken)
//                    .build()
//                return chain.proceed(newOurRequest)
//            }
//    }
//    return response
//}