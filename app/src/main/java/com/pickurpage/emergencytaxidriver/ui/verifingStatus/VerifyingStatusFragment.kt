/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.verifingStatus

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.ViewModels.LoginViewModel
import com.pickurpage.emergencydriver.databinding.FragmentVerifyingStatusBinding
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.VerificationStatus

class VerifyingStatusFragment : Fragment() {

    companion object {
        private const val TAG = "VerifyingStatusFragment"
    }


    private var _binding: FragmentVerifyingStatusBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentVerifyingStatusBinding.inflate(inflater, container, false)
        return  binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        binding.editDriverApplicationButton.setOnClickListener {
            findNavController().navigate(R.id.action_verifyingStatusFragment_to_driverEditFormFragment)
        }


        binding.refreshDriverStatus.setOnClickListener {
            viewModel.me()
        }

        viewModel.me()
        viewModel.driver.observe(this.viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    binding.progressBar.visibility = View.VISIBLE
                    Log.d(TAG, " LOADING onViewCreated: ${it.status} ${it.data} ${it.message}")
                }
                Status.ERROR -> {
                    binding.progressBar.visibility = View.GONE
                    Log.d(TAG, "ERROR onViewCreated: ${it.status} ${it.data} ${it.message}")

                    it.statusCode?.let { statusCode ->
                        if (statusCode != 404) {
                            Snackbar.make(binding.root, it.message.toString(), Snackbar.LENGTH_LONG).show()
                        }
                        // 404 status code -> take to new driver form
                        if (statusCode == 404) {
                            findNavController().navigate(R.id.action_verifyingStatusFragment_to_driverFormFragment)
                        }
                    }
                }
                Status.SUCCESS -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    Log.d(TAG, " SUCCESS onViewCreated: ${it.status} ${it.data} ${it.message}")
//                    binding.driverStatus.text = it.data?.verificationStatus.toString()
//                    binding.status.text = it.data?.verificationStatus.toString()
                    Log.d(TAG, "onViewCreated: ${it.data?.verificationStatus}")
                    it.data?.let { driver ->
                        /*
                        Check for verification status:
                            PENDING -> stay on current screen and show edit form button
                            DECLINED -> Show reason for decline and ask to submit details again
                            APPROVED -> go to main activity
                            BLOCKED -> stay on current screen and dont show anything
                         */
                        binding.reason.visibility = View.INVISIBLE
                        binding.editDriverApplicationButton.visibility = View.INVISIBLE
                        when (driver.verificationStatus) {
                            VerificationStatus.APPROVED -> {
                                binding.verificationStatus.text = getString(R.string.approved)
//                                binding.verificationStatus.text = VerificationStatus.APPROVED.name
                                findNavController().navigate(R.id.mainActivity)
                                this.activity?.finish()
                            }
                            VerificationStatus.DECLINED -> {
                                binding.verificationStatus.text = getString(R.string.declined)
//                                binding.verificationStatus.text = VerificationStatus.DECLINED.name
                                binding.reason.visibility = View.VISIBLE
                                binding.editDriverApplicationButton.visibility = View.VISIBLE
                                binding.reason.text = "${resources.getString(R.string.reason)} ${driver.adminMessage}"
                            }
                            VerificationStatus.PENDING -> {
                                binding.editDriverApplicationButton.visibility = View.VISIBLE
                                binding.verificationStatus.text = getString(R.string.pending)
//                                binding.verificationStatus.text = VerificationStatus.PENDING.name
                            }
                            VerificationStatus.BLOCKED -> {
                                binding.verificationStatus.text = getString(R.string.blocked)
//                                binding.verificationStatus.text = VerificationStatus.BLOCKED.name
                                binding.reason.visibility = View.VISIBLE
                                binding.reason.text = "${resources.getString(R.string.reason)} ${driver.adminMessage}"
                            }
                            null -> Log.d(TAG, "onViewCreated: driver.verificationStatus is ${driver.verificationStatus} ")
                        }
                    }

                }
            }
        }
    }

}