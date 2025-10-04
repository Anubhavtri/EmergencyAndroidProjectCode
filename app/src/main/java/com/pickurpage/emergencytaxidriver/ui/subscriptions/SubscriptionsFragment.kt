/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.subscriptions

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.maxkeppeler.sheets.options.Option
import com.maxkeppeler.sheets.options.OptionsSheet
import com.pickurpage.emergencydriver.MainActivity
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.databinding.*
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.Subscription
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.ui.plans.PlansViewModel
import com.pickurpage.emergencydriver.ui.plans.PlansViewModelFactory
import java.util.*


class SubscriptionsFragment : Fragment() {

    private val binding: FragmentSubscriptionsBinding get() = _binding!!
    private var _binding: FragmentSubscriptionsBinding? = null
    private lateinit var subscriptionViewModel: SubscriptionViewModel

    private val mainViewModel by activityViewModels<MainViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSubscriptionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPlansButton.setOnClickListener {
            findNavController().navigate(R.id.action_nav_subscriptions_to_plansFragment)
        }

        val repository = Repository()
        val viewModelFactory = SubscriptionViewModelFactory(repository)
        subscriptionViewModel =
            ViewModelProvider(this, viewModelFactory).get(SubscriptionViewModel::class.java)

        mainViewModel.onSubscription().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { subscription: Subscription ->
                        binding.progressIndicator.visibility = View.GONE
                        binding.cardView.visibility = View.VISIBLE
                        binding.planName.text = subscription.plan?.name
                        binding.planDescriptionTextView.text = ""
                        "${subscription.plan?.price} ${subscription.plan?.currency}".also {
                            binding.planPriceTextView.text = it
                        }
                        binding.validityInDays.text = subscription.validityInDays.toString()
                        binding.subscriptionStartDateTextView.text =
                            DateFormat.getLongDateFormat(requireContext())
                                .format(subscription.startDate?.time)
                        binding.subscriptionEndDateTextView.text =
                            DateFormat.getLongDateFormat(requireContext())
                                .format(subscription.endDate?.time)

                        subscription.endDate?.after(Date())?.let {
                            if (it) {
                                binding.subscriptionStatusTextView.text = getString(R.string.active)
                                binding.subscriptionStatusTextView.setTextColor(
                                    ContextCompat.getColor(
                                        requireContext(),
                                        R.color.green
                                    )
                                )
                            } else {
                                binding.subscriptionStatusTextView.text =
                                    getString(R.string.not_active)
                                binding.subscriptionStatusTextView.setTextColor(
                                    ContextCompat.getColor(
                                        requireContext(),
                                        R.color.red
                                    )
                                )
                            }
                        }
                    }
                }
                Status.LOADING -> {
                    binding.progressIndicator.visibility = View.VISIBLE
                    binding.cardView.visibility = View.GONE
                }
                Status.ERROR -> {
                    binding.progressIndicator.visibility = View.GONE
                    binding.cardView.visibility = View.GONE
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }


//        binding.directionsButton.setOnClickListener {
//
//            val directionsPickerBinding = DirectionPickerViewBinding.inflate(
//                LayoutInflater.from(
//                    this.requireContext(),
//                )
//            )
//
//            val dialog = MaterialAlertDialogBuilder(this.requireContext())
//                .setView(directionsPickerBinding.root)
//                .show()
//
//            directionsPickerBinding.wazeButton.setOnClickListener {
//                Toast.makeText(this.requireContext(), "Waze", Toast.LENGTH_SHORT).show()
//                dialog.hide()
//            }
//
//            directionsPickerBinding.googleMapsButton.setOnClickListener {
//                Toast.makeText(this.requireContext(), "Google Maps", Toast.LENGTH_SHORT).show()
//            }
//
//
//        }

//        binding.directionsButton.setOnClickListener {
//
//            OptionsSheet().show(this.requireContext()) {
//                with(
//                    Option(R.drawable.ic_round_directions_24, "Waze"),
//                    Option(R.drawable.ic_round_map_24, "Google Maps"),
//                )
//                onPositive { index: Int, option: Option ->
//                    // Handle selected option
//                    Toast.makeText(this.requireContext(), "${index}", Toast.LENGTH_SHORT).show()
//                    when (index) {
//                        0 -> {
//                            val intUri =
//                                Uri.parse("https://waze.com/ul?q=${26.517},${80.56}&navigate=yes&zoom=17\"")
//                            val mapIntent = Intent(Intent.ACTION_VIEW, intUri)
//                            activity?.packageManager?.let {
//                                if (mapIntent.resolveActivity(it) != null) {
//                                    startActivity(mapIntent)
//                                }
//                            }
//                        }
//                        1 -> {
//                            val gmmIntentUri: Uri = Uri.parse(
//                                "google.navigation:q=${26.517},${80.56}"
//                            )
//                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
//                            mapIntent.setPackage("com.google.android.apps.maps")
//                            activity?.packageManager?.let {
//                                if (mapIntent.resolveActivity(it) != null) {
//                                    startActivity(mapIntent)
//                                }
//                            }
//                        }
//                    }
//                }
//            }


//            catch (ActivityNotFoundException e) {
//                // If Waze is not installed, open it in Google Play
//                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.waze"));
//                startActivity(intent);
//            val gmmIntentUri: Uri = Uri.parse(
//                "geo:q=" + "23.23" + "," + "82.23&navigate=yes&zoom=17"
//            )
//            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
//            activity?.packageManager?.let {
//                if (mapIntent.resolveActivity(it) != null) {
//                    startActivity(mapIntent)
//                }
//            }
//        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.subscriptions_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_refresh_subscription) {
            mainViewModel.getRecentSubscription()
//            Toast.makeText(this.requireContext(), "Refreshing", Toast.LENGTH_SHORT).show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onStart() {
        super.onStart()
        mainViewModel.getRecentSubscription()
    }


}