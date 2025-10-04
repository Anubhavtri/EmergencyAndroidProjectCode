/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Context.CLIPBOARD_SERVICE
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.content.ContextCompat.getSystemServiceName
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import coil.load
import com.firebase.ui.auth.AuthUI
import com.pickurpage.emergencydriver.BuildConfig
import com.google.android.material.snackbar.Snackbar
import com.maxkeppeler.sheets.core.SheetStyle
import com.maxkeppeler.sheets.info.InfoSheet
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.databinding.FragmentSettingsBinding
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.ui.driverEditForm.DriverEditFormFragment


class SettingsFragment : Fragment() {

    private val binding: FragmentSettingsBinding get() = _binding!!
    private var _binding: FragmentSettingsBinding? = null
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var settingsViewModel: SettingsViewModel
    private var myPlanCode: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.getDriver()

        "${getString(R.string.version)} ${BuildConfig.VERSION_NAME}".also { binding.versionTextView.text = it }

        binding.editProfileButton.setOnClickListener {
            val title = resources.getString(R.string.note)
            val content = resources.getString(R.string.after_editing_dialog_text)
            val ok = resources.getString(R.string.ok)
            val cancel = resources.getString(R.string.cancel)

            InfoSheet().show(requireContext()) {
                title(title)
                content(content)
                drawable(R.drawable.ic_round_warning_24)
                drawableColor(R.color.colorPrimary)
                style(SheetStyle.DIALOG)
                onPositive(ok) {
                    Snackbar.make(binding.root, getString(R.string.ok_text), Snackbar.LENGTH_LONG)
                        .show()
                    val bundle = bundleOf("isEditing" to true)
                    findNavController().navigate(R.id.to_login_activity, bundle)
                    this.activity?.finish()
                }
                onNegative(cancel) {}
            }
        }

        binding.logoutButton.setOnClickListener {
            AuthUI.getInstance().signOut(this.requireContext()).addOnSuccessListener {
                Log.d(TAG, "onViewCreated: logged out")
            }
        }

        viewModel.onDriver().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    Log.d(TAG, "onViewCreated: Loading...")
                }
                Status.ERROR -> {
                    Log.d(TAG, "onViewCreated: Error...")
                }
                Status.SUCCESS -> {
                    Log.d(TAG, "onViewCreated: ${it.data}")
                    it.data?.let { driver ->
                        binding.nameTextView.text = driver.fullName
                        binding.profileImage.load(driver.images?.profile?.url) {
                            crossfade(true)
                            placeholder(R.drawable.avatar)
                        }
                        binding.phoneNumberTextView.text = driver.phoneNumber
                    }
                }
            }
        }

        val repository = Repository()
        val viewModelFactory = SettingsViewModelFactory(repository)
        settingsViewModel =
            ViewModelProvider(this, viewModelFactory).get(SettingsViewModel::class.java)

        settingsViewModel.getMyPlan()
        settingsViewModel.onMyPlan().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    binding.fabCopyCode.visibility = View.GONE
                    binding.fabMessageCode.visibility = View.GONE
                    binding.codeTextView.text = "- - - - - -"
                }
                Status.ERROR -> {

                    binding.fabCopyCode.visibility = View.GONE
                    binding.fabMessageCode.visibility = View.GONE
                    binding.codeTextView.text = "- - - - - -"
                    Snackbar.make(
                        this.requireView(),
                        R.string.something_went_wrong,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                Status.SUCCESS -> {
                    it.data?.let {
                        binding.fabCopyCode.visibility = View.VISIBLE
                        binding.fabMessageCode.visibility = View.VISIBLE
                        binding.codeTextView.text = it.code
                        myPlanCode = it.code
                    }
                }
            }
        }

        binding.fabCopyCode.setOnClickListener {
            val clipboard = activity?.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip: ClipData = ClipData.newPlainText(getString(R.string.referral_code), myPlanCode)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(
                this.requireContext(),
                getString(R.string.referral_code_copied_to_clipboard),
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.fabMessageCode.setOnClickListener {
            val uri: Uri = Uri.fromParts("sms", "", null)
            val messageIntent = Intent(Intent.ACTION_VIEW, uri)
            val chooser = Intent.createChooser(messageIntent, "")
            activity?.packageManager?.let {
                if (messageIntent.resolveActivity(it) != null) {
                    startActivity(chooser)
                }
            }
        }

//        binding.fabMessageCode.setOnClickListener {
//            settingsViewModel.getNotification()
//        }


//        viewModel.driver.observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.SUCCESS -> {
//                    Log.d(TAG, "onViewCreated: ${it.data}")
//                    it.data?.let { driver ->
//                        binding.profileImage.load(driver.images?.profile?.url) {
//                            transformations(CircleCropTransformation())
//                            placeholder(R.drawable.avatar)
//                            crossfade(true)
//                        }
//                        binding.phoneNumberTextView.text = driver.phoneNumber
//                        binding.verificationStatusTextView.text =
//                            driver.verificationStatus.toString()
//                    }
//
//                }
//            }
//        }


    }

    companion object {
        private const val TAG = "SettingsFragment"
    }
}