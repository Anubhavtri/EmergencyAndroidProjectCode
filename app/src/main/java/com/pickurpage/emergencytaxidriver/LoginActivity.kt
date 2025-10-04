package com.pickurpage.emergencydriver

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.pickurpage.emergencydriver.ViewModels.LoginViewModel
import com.pickurpage.emergencydriver.ViewModels.LoginViewModelFactory
import com.pickurpage.emergencydriver.databinding.ActivityLoginBinding
import com.pickurpage.emergencydriver.models.FCMToken
import com.pickurpage.emergencydriver.repository.Repository


class LoginActivity : AppCompatActivity(), FirebaseAuth.AuthStateListener {

    private val TAG = "LoginActivity"
    private lateinit var binding: ActivityLoginBinding
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var navController: NavController
    private lateinit var viewModel: LoginViewModel



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = Repository()
        val viewModelFactory = LoginViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(LoginViewModel::class.java)

//        if (BuildConfig.DEBUG) {
//            FirebaseAuth.getInstance().firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
//        }
        

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        navController = findNavController(R.id.nav_host_fragment_content_login)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)


//        viewModel.me()
//        viewModel.driver.observe(this, Observer { response: Response<Driver> ->
//            if (response.isSuccessful) {
//                Log.d(TAG, "onCreate: ${response.body()?.fullName}")
//            } else {
//                Log.d(TAG, "onCreate: ${response.code()}")
//                Log.d(TAG, "onCreate: ${response.message()}")
////                Log.d(TAG, "onCreate: ${response.errorBody().toString()}")
//            }
//        })
    }

    override fun onStart() {
        super.onStart()
        FirebaseAuth.getInstance().addAuthStateListener(this)
        
        FirebaseMessaging.getInstance().token.addOnSuccessListener {
            Log.d(TAG, "onStart: $it")
        }
        
    }

    override fun onStop() {
        super.onStop()
        FirebaseAuth.getInstance().removeAuthStateListener(this)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    override fun onAuthStateChanged(firebaseAuth: FirebaseAuth) {
        if (firebaseAuth.currentUser == null) {
            Log.d(TAG, "onAuthStateChanged: current user is NULL")
            return
        }
        firebaseAuth.currentUser!!.getIdToken(false).addOnCompleteListener {
            if (it.isSuccessful) {
//                Log.d(TAG, "onAuthStateChanged: TOKEN: " + it.result.token)
            } else {
                Log.d(TAG, "onAuthStateChanged: TOKEN: NOT successfull")
            }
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