/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.pickurpage.emergencydriver.api.Constants

class RadioTaxiApplication: Application() {
    private val TAG = "RadioTaxiApplication"
    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(/*context=*/this)
        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        firebaseAppCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        Log.d(TAG, "onCreate: RadioTaxiApplication ")

//        PayPalCheckout.setConfig(
//            checkoutConfig = CheckoutConfig(
//                application = this,
//                clientId = "AQZMTWQ8J1QD4CrXfkrhQvfTrcDpbpN4cB4L2vjuzRMC-tu4cxs6XiJfV2KKkqk8yrE-egX3ErBOmORe",
//                environment = Environment.LIVE,
//                returnUrl = "com.pickurpage.emergencydriver://paypalpay",
////                currencyCode = CurrencyCode.USD,
////                userAction = UserAction.PAY_NOW,
//                settingsConfig = SettingsConfig(
//                    loggingEnabled = true,
//                    showWebCheckout = false,
//                )
//            )
//        )

//        PayPalCheckout.setConfig(
//            checkoutConfig = CheckoutConfig(
//                application = this,
//                clientId = Constants.PAYPAL_CLIENT_ID,
//                environment = Environment.LIVE,
//                returnUrl = "${BuildConfig.APPLICATION_ID}://paypalpay",
////                currencyCode = CurrencyCode.USD,
////                userAction = UserAction.PAY_NOW,
//                settingsConfig = SettingsConfig(
//                    loggingEnabled = true,
//                    shouldFailEligibility = false,
//                )
//            )
//        )

    }
}