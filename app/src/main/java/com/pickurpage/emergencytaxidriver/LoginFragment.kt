package com.pickurpage.emergencydriver

import android.app.Activity
import android.os.Bundle
import android.telephony.PhoneNumberUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavArgs
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navArgs
import coil.load
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.pickurpage.emergencydriver.ViewModels.LoginViewModel
import com.pickurpage.emergencydriver.databinding.FragmentLoginBinding
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.VerificationStatus
import com.pickurpage.emergencydriver.ui.settings.SettingsFragmentDirections
import kotlin.math.log


class LoginFragment : Fragment(), FirebaseAuth.AuthStateListener {

    companion object {
        private const val TAG = "LoginFragment"
    }

    private val TAG = "LoginFragment"
    private var _binding: FragmentLoginBinding? = null
    private val binding: FragmentLoginBinding get() = _binding!!

    private var isEditing: Boolean = false

    private val viewModel: LoginViewModel by activityViewModels()

    private val signInLauncher = registerForActivityResult(
        FirebaseAuthUIActivityResultContract()
    ) { result ->
        onSignInResult(result)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {


        // Inflate the layout for this fragment
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        FirebaseAuth.getInstance().addAuthStateListener(this)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val bundle = requireActivity().intent?.extras
        val value = bundle?.getBoolean("isEditing")

        if (value != null) {
            isEditing = value
        }
        if (isEditing) {
            binding.toVerificationStatus.text = getString(R.string.continue_without_updating)
        }

        val isForced = bundle?.getBoolean("isForced")
        if (isForced != null && isForced == true) {
            findNavController().navigate(R.id.action_loginFragment_to_verifyingStatusFragment)
        }

        binding.loginRegister.setOnClickListener {
            showLoginScreen()
        }
        binding.changeNumber.setOnClickListener {
            AuthUI.getInstance().signOut(requireContext())
        }

        binding.toVerificationStatus.isEnabled = false
        binding.toVerificationStatus.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_verifyingStatusFragment)
        }

        binding.toEditDriverForm.isEnabled = false
        binding.toEditDriverForm.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_driverEditFormFragment)
        }

        viewModel.me()
        viewModel.driver.observe(this.viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    Log.d(TAG, "onViewCreated: Loading")
                    binding.progressBar.visibility = View.VISIBLE
                }
                Status.SUCCESS -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    binding.toEditDriverForm.isEnabled = true
                    binding.toVerificationStatus.isEnabled = true
//                    when(it.data?.verificationStatus) {
//                        VerificationStatus.APPROVED -> {
//                            Log.d(TAG, "onViewCreated: To main activity")
//                            findNavController().navigate(R.id.mainActivity)
//                            this.activity?.finish()
//                        }
//                    }
                    if (it.data?.verificationStatus == VerificationStatus.APPROVED && !isEditing) {
                        findNavController().navigate(R.id.mainActivity)
                        this.activity?.finish()
                    } else {
                        Log.d(TAG, "onViewCreated: Leave it here...")
//                        findNavController().navigate(R.id.action_loginFragment_to_verifyingStatusFragment)
                    }
                }
                Status.ERROR -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    if (it.statusCode == 404) {
                        findNavController().navigate(R.id.action_loginFragment_to_verifyingStatusFragment)
                    }
                    if (it.statusCode == 500) {
                        Snackbar.make(binding.root, getString(R.string.something_went_wrong), Snackbar.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }
    }


    private fun showLoginScreen() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.PhoneBuilder().build()
        )
        val intent =
            AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .setLogo(R.drawable.logo)
                .setTheme(R.style.Theme_RadioTaxiDriver_NoActionBar)
                .build()
        signInLauncher.launch(intent)
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        val response = result.idpResponse
        Log.d(TAG, "onSignInResult: " + result.resultCode)
        if (result.resultCode == Activity.RESULT_OK) {
            // once he is logged in check wheather his profile is already complete on need to give his details on the backend
            findNavController().navigate(R.id.action_loginFragment_to_verifyingStatusFragment)
        } else {
            if (response == null) {
                return
            }
            Log.e(TAG, "onSignInResult: " + response.error.toString())
            Toast.makeText(context, response.error?.localizedMessage, Toast.LENGTH_LONG).show()
        }
    }

    override fun onStart() {
        super.onStart()
//        (this.activity as LoginActivity).supportActionBar?.hide()
//        (this.activity as LoginActivity).supportActionBar?.subtitle = "Subtitle"

//        val view = layoutInflater.inflate(R.layout.action_bar, null)
//        (this.activity as LoginActivity).supportActionBar?.customView = view
    }


    override fun onDestroyView() {
        super.onDestroyView()
        FirebaseAuth.getInstance().removeAuthStateListener(this)
//        (this.activity as LoginActivity).supportActionBar?.show()
        _binding = null
    }

    override fun onAuthStateChanged(firebaseAuth: FirebaseAuth) {
//        Log.d(TAG, "onAuthStateChanged: CURRENT USER IS ${firebaseAuth.currentUser}")
        if (firebaseAuth.currentUser == null) {
            binding.changeNumber.visibility = View.GONE
            binding.phoneNumberTextview.visibility = View.GONE
            binding.toVerificationStatus.visibility = View.GONE
            binding.toEditDriverForm.visibility = View.GONE

            binding.loginRegister.visibility = View.VISIBLE

        } else {
            binding.changeNumber.visibility = View.VISIBLE
            binding.phoneNumberTextview.visibility = View.VISIBLE
            binding.toVerificationStatus.visibility = View.VISIBLE
            binding.toEditDriverForm.visibility = View.VISIBLE

            binding.loginRegister.visibility = View.GONE
            val phoneNumber = firebaseAuth.currentUser?.phoneNumber
            binding.phoneNumberTextview.text = phoneNumber
            binding.phoneNumberTextview.text = PhoneNumberUtils.formatNumber(phoneNumber, "in")
            firebaseAuth.currentUser!!.getIdToken(false).addOnSuccessListener {
                Log.d(TAG, "onAuthStateChanged: ${it.token}")
                Log.d(TAG, "onAuthStateChanged: ${it.claims}")
            }
        }
    }


}

