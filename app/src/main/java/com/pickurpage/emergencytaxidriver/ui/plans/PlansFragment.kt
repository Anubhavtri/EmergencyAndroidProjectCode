/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.plans

import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.FragmentPlansBinding
import com.pickurpage.emergencydriver.models.PaypalOrder
import com.pickurpage.emergencydriver.models.Plan
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.Subscription
import com.pickurpage.emergencydriver.repository.Repository
import java.util.*


class PlansFragment : Fragment(), PlanRecyclerAdapter.OnItemClickListener {

    private val binding: FragmentPlansBinding get() = _binding!!
    private var _binding: FragmentPlansBinding? = null
    private val _plans = arrayListOf<Plan>()
    private val TAG = "PlansFragment"
    private lateinit var repository: Repository

    private var paypalOrder: PaypalOrder? = null

    private lateinit var plansViewModel: PlansViewModel


//    private val checkoutSdk: PayPalCheckout
//        get() = PayPalCheckout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPlansBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        (this.requireActivity() as MainActivity).supportActionBar?.setLogo(null)

        repository = Repository()
        val viewModelFactory = PlansViewModelFactory(repository)
        plansViewModel = ViewModelProvider(this, viewModelFactory).get(PlansViewModel::class.java)

        val recyclerAdapter = PlanRecyclerAdapter(_plans, requireContext(), this)
        binding.recyclerView.apply {
            adapter = recyclerAdapter
            setHasFixedSize(true)
        }

        val metadata = FirebaseAuth.getInstance().currentUser?.metadata
        val providerData = FirebaseAuth.getInstance().currentUser?.providerData

        Log.d(TAG, "onViewCreated: ${metadata.toString()}")
        Log.d(TAG, "onViewCreated: ${providerData.toString()}")

        binding.swipeRefresh.setOnRefreshListener {
            FirebaseAuth.getInstance().currentUser?.phoneNumber?.let {
                val phonUtils = PhoneNumberUtil.getInstance(context)
                val info = phonUtils.parse(it, "")
                plansViewModel.getPlans(info.countryCode)
            }
        }
//        val countryInfo = PhoneNumberUtils.getCurrentCountryInfo(this.requireContext())
//        Log.d(TAG, "onViewCreated: ${countryInfo} ${countryInfo.countryCode}")
//        Log.d(TAG, "onViewCreated: ${countryInfo.locale}")

        FirebaseAuth.getInstance().currentUser?.phoneNumber?.let {
            val phonUtils = PhoneNumberUtil.getInstance(context)
            val info = phonUtils.parse(it, "")
            plansViewModel.getPlans(info.countryCode)
        }

        plansViewModel.onPlans().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { plans ->
                        binding.swipeRefresh.isRefreshing = false
                        _plans.clear()
                        _plans.addAll(plans)
                        binding.recyclerView.adapter!!.notifyDataSetChanged()
                        binding.noPlansTextView.visibility = View.GONE
                        if (plans.size == 0) {
                            binding.noPlansTextView.visibility = View.VISIBLE
                        }
                    }
                }
                Status.LOADING -> {
                    binding.swipeRefresh.isRefreshing = true
                }
                Status.ERROR -> {
                    binding.swipeRefresh.isRefreshing = false
                    Log.d(TAG, "onViewCreated: ${it}")
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_INDEFINITE
                    ).apply {
                        setAction(getString(R.string.retry_text)) {
                            FirebaseAuth.getInstance().currentUser?.phoneNumber?.let {
                                val phonUtils = PhoneNumberUtil.getInstance(context)
                                val info = phonUtils.parse(it, "")
                                plansViewModel.getPlans(info.countryCode)
                            }
                        }
                    }.show()
                }
            }
        }

//        checkoutSdk.registerCallbacks(
//            onApprove = OnApprove { approval ->
//                // Send the order ID to your own endpoint to capture or authorize the order
//                // val orderId = approval.data.orderId
//                // yourAppsCheckoutRepository.captureOrder(approval.data.orderId)
//                this.paypalOrder?.let {
//                    plansViewModel.capturePaypalOrder(it)
//                }
//            },
//            onCancel = OnCancel {
//                binding.loadingIndicator.visibility = View.GONE
//                Log.d("OnCancel", "Buyer canceled the PayPal experience.")
//            },
//            onError = OnError { errorInfo ->
//                binding.loadingIndicator.visibility = View.GONE
//                Log.d("OnError", "Error: $errorInfo")
//            }
//        )


        plansViewModel.onOrder().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { paypalOrder: PaypalOrder ->
                        this.paypalOrder = paypalOrder
                        binding.loadingIndicator.visibility = View.GONE
//                        val createOrder = CreateOrder { action ->
//                            action.set(paypalOrder.id)
//                        }
                       // checkoutSdk.startCheckout(createOrder)
                    }
                }
                Status.LOADING -> {
                    binding.loadingIndicator.visibility = View.VISIBLE
                    Log.d(TAG, "onViewCreated: Waiting for Order...")
                }
                Status.ERROR -> {
                    binding.loadingIndicator.visibility = View.GONE
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.subscriptionView.goBackButton.setOnClickListener {
            val options = NavOptions.Builder().setPopUpTo(R.id.nav_subscriptions, inclusive = true).build()
            findNavController().navigate(R.id.action_plansFragment_to_nav_subscriptions, null, options)
            binding.subscriptionView.root.visibility = View.GONE
        }

        plansViewModel.onSubscription().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { subscription: Subscription ->
                        binding.loadingIndicator.visibility = View.GONE
                        binding.validatingPaymentTextView.visibility = View.GONE
                        binding.subscriptionView.root.visibility = View.VISIBLE
                        "${getString(R.string.order_id_label)} ${subscription.order?.id}".also { binding.subscriptionView.orderIdTextView.text = it }
                        "${getString(R.string.transaction_id_label)} ${subscription.order?.transactionId}".also { binding.subscriptionView.transactionIdTextView.text = it }
                        "${getString(R.string.validity)} ${subscription.validityInDays.toString()} ${getString(R.string.days)}".also { binding.subscriptionView.validityInDaysTextView.text = it }
                        binding.subscriptionView.startDateTextView.text = DateFormat.getLongDateFormat(requireContext()).format(subscription.startDate?.time)
                        binding.subscriptionView.endDateTextView.text = DateFormat.getLongDateFormat(requireContext()).format(subscription.endDate?.time)
                    }
                }
                Status.LOADING -> {
                    binding.loadingIndicator.visibility = View.VISIBLE
                    binding.validatingPaymentTextView.visibility = View.VISIBLE
                    Log.d(TAG, "onViewCreated: Waiting for Capturing payment...")
                }
                Status.ERROR -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.validatingPaymentTextView.visibility = View.GONE
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onClickComplete(position: Int) {
        val plan = _plans[position]

        val message = "${plan.name}\n${getString(R.string.validity_text)} ${plan.validityInDays} ${getString(R.string.days_text)}\n${getString(R.string.price)} ${plan.price} ${plan.currency}"
        MaterialAlertDialogBuilder(this.requireContext())
//        com.paypal.pyplcheckout.R.string.paypal_checkout_review_order
            .setTitle(getString(R.string.review_order))
            .setMessage(message)
            .setPositiveButton(getString(R.string.pay_now)) {dialog, which ->
                plansViewModel.createPaypalOrder(plan)
            }
            .setNegativeButton(getString(R.string.cancel)) {dialog, which ->
                Log.d(TAG, "onClickComplete: Canceeled")
            }
            // Add customization options here
            .show()


    }


}