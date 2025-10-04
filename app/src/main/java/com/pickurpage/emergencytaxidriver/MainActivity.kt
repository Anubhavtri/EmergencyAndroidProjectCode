/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.*
import com.google.android.material.navigation.NavigationView
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import coil.load
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.ViewModels.MainViewModelFactory
import com.pickurpage.emergencydriver.models.FCMToken
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.VerificationStatus
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.ActivityMainBinding
import com.pickurpage.emergencydriver.databinding.NavHeaderMainBinding

class MainActivity : AppCompatActivity(), FirebaseAuth.AuthStateListener {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private val TAG = "MainActivity"
    private lateinit var viewModel: MainViewModel
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)



//        appBarBinding = AppBarMainBinding.inflate(LayoutInflater.from(this.requireContext()))
//        appBarBinding.toolbarImage.visibility = View.GONE

        val repository = Repository()
        val viewModelFactory = MainViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MainViewModel::class.java)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)


        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        navController = findNavController(R.id.nav_host_fragment_content_main)
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_home, R.id.nav_statistics, R.id.nav_subscriptions, R.id.nav_settings
            ), drawerLayout
        )

//        appBarConfiguration = AppBarConfiguration(navController.graph, drawerLayout)

        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)


        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.nav_home) {
                Log.d(TAG, "onCreate: On home")
                binding.appBarMain.toolbar.setLogo(R.drawable.logo_8080_app_cropped)
            } else {
                binding.appBarMain.toolbar.setLogo(null)
            }
        }


        val headerView = binding.navView.getHeaderView(0)
        val headerBinding = NavHeaderMainBinding.bind(headerView)

        viewModel.onDriver().observe(this) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { driver ->
                        headerBinding.imageView.load(driver.images?.profile?.url) {
                            crossfade(true)
                            placeholder(R.drawable.avatar)
                        }
                        headerBinding.nameTextView.text = driver.fullName
                        headerBinding.phoneTextView.text = driver.phoneNumber

                        if (driver.verificationStatus != VerificationStatus.APPROVED) {
                            // Take him to first screen
                            val bundle = bundleOf("isForced" to true)
                            navController.navigate(R.id.to_login_activity, bundle)
                            this.finish()
                        }
                    }
                }
                Status.LOADING -> {
                    Log.d(TAG, "onCreate: Status Loading")
                }
                Status.ERROR -> {
                    Log.d(TAG, "onCreate: Status Error")
                }
            }
        }

        viewModel.getRecentSubscription()



        viewModel.onTokenUpdate().observe(this) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { fcmToken: FCMToken ->
                        Log.d(TAG, "onCreate fcmToken: $fcmToken")
                    }
                }
                Status.LOADING -> {
                    Log.d(TAG, "onCreate: Status Loading")
                }
                Status.ERROR -> {
                    Log.d(TAG, "onCreate: Status Error")
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
//        menuInflater.inflate(R.menu.main, menu)
        return true
    }


    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    override fun onStart() {
        super.onStart()
        FirebaseAuth.getInstance().addAuthStateListener(this)
    }

    override fun onResume() {
        super.onResume()
        viewModel.getDriver()
    }

    override fun onStop() {
        super.onStop()
        FirebaseAuth.getInstance().removeAuthStateListener(this)


    }

    override fun onAuthStateChanged(firebaseAuth: FirebaseAuth) {
        if (firebaseAuth.currentUser == null) {
            Log.d(TAG, "onAuthStateChanged: current user is NULL")
            navController.navigate(R.id.to_login_activity)
            return
        }
        // Means we have a user and we can send the FCM Token to server
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            // Get new FCM registration token
            val token = task.result
            // Log and toast
            Log.d(TAG, "FCM Token: $token")
            val fcmToken = FCMToken(token, null)
            viewModel.updateFcmToken(fcmToken)
        })
    }


}