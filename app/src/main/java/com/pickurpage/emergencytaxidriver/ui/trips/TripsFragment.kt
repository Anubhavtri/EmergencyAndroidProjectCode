/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.trips

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.cesarferreira.tempo.Tempo
import com.cesarferreira.tempo.days
import com.cesarferreira.tempo.minus
import com.cesarferreira.tempo.month
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import com.pickurpage.emergencydriver.MainActivity
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.FragmentTripsBinding
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.models.Trip
import com.pickurpage.emergencydriver.models.TripStatus
import com.pickurpage.emergencydriver.repository.Repository
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

class TripsFragment : Fragment(), TripRecyclerAdapter.OnItemClickListener {

    private var _binding: FragmentTripsBinding? = null
    private val binding: FragmentTripsBinding get() = _binding!!
    private val TAG = "BookingsFragment"
    private lateinit var tripViewModel: TripViewModel
    private val _trips = arrayListOf<Trip>()

//    private val bottomSheetBehavior get() = BottomSheetBehavior.from(binding.bottomSheet)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentTripsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (this.requireActivity() as MainActivity).supportActionBar?.setLogo(null)


        val repository = Repository()
        val viewModelFactory = TripViewModelFactory(repository)
        tripViewModel = ViewModelProvider(this, viewModelFactory).get(TripViewModel::class.java)

        val recyclerAdapter = TripRecyclerAdapter(_trips, requireContext(), this)
        binding.recyclerView.apply {
            adapter = recyclerAdapter
//            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            setHasFixedSize(true)
//            setOnTouchListener { v, event ->
//                v.parent.requestDisallowInterceptTouchEvent(true)
//                v.onTouchEvent(event)
//                return@setOnTouchListener true
//            }
        }



        binding.swipeRefresh.setOnRefreshListener {
            tripViewModel.getTrips()
        }

//        binding.tripDetails.setOnClickListener {
//            bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
//        }

        tripViewModel.getTrips().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { trips ->
                        binding.swipeRefresh.isRefreshing = false
                        _trips.clear()
                        trips.sortByDescending { trip -> trip.requestTime }
                        _trips.addAll(trips)
                        binding.recyclerView.adapter!!.notifyDataSetChanged()
                        binding.noTripsTextView.visibility = View.GONE
                        if (trips.size == 0) {
                            binding.noTripsTextView.visibility = View.VISIBLE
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
                            tripViewModel.getTrips()
                        }
                    }.show()
                }
            }
        }
    }

    override fun onClickComplete(position: Int) {
        val trip = _trips[position]
        trip.status = TripStatus.SOLVED
        tripViewModel.updateTripStatus(trip).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { trip ->
                        binding.recyclerView.adapter!!.notifyItemChanged(position, trip)
                    }
                    binding.swipeRefresh.isRefreshing = false
                }
                Status.LOADING -> {
                    binding.swipeRefresh.isRefreshing = true

                }
                Status.ERROR -> {
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}


