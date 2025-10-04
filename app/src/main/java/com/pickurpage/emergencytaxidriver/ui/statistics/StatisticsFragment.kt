/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.statistics

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.cesarferreira.tempo.Tempo
import com.cesarferreira.tempo.days
import com.cesarferreira.tempo.minus
import com.google.android.material.snackbar.Snackbar
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.databinding.FragmentStatisticsBinding
import com.pickurpage.emergencydriver.databinding.FragmentTripsBinding
import com.pickurpage.emergencydriver.models.Status
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.ui.trips.TripViewModel
import com.pickurpage.emergencydriver.ui.trips.TripViewModelFactory
import java.util.*
import kotlin.math.roundToInt


class StatisticsFragment : Fragment() {

    private val TAG = "StatisticsFragment"
    private val mainViewModel by activityViewModels<MainViewModel>()
    private var _binding: FragmentStatisticsBinding? = null
    private val binding: FragmentStatisticsBinding get() = _binding!!
    private lateinit var statViewModel: StatisticsViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = Repository()
        val viewModelFactory = StatisticsViewModelFactory(repository)
        statViewModel = ViewModelProvider(this, viewModelFactory).get(StatisticsViewModel::class.java)

        binding.viewAllTripsFragment.setOnClickListener {
            findNavController().navigate(R.id.action_nav_statistics_to_tripsFragment)
        }

        observeTrips()
    }

    private fun observeTrips() {
        statViewModel.getTrips().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { trips ->
//                        val now: Date = Tempo.now
                        val calendar = Calendar.getInstance()
                        val now = Tempo.with(
                            year = calendar.get(Calendar.YEAR),
                            month = calendar.get(Calendar.MONTH),
                            day = calendar.get(Calendar.DAY_OF_MONTH)
                        )
                        // Yesterday
                        val yesterday = now - 1.days
                        val yesterdayTrips =
                            trips.filter { trip ->
                                trip.requestTime.after(yesterday) && trip.requestTime.before(
                                    now
                                )
                            }
                        val yesterdayTripsRevenue =
                            yesterdayTrips.fold(0) { acc, trip -> (acc + trip.fare).roundToInt() }
                        "${yesterdayTrips.size}".also {
                            binding.yesterday.tripsTextView.text = it
                        }
                        "$yesterdayTripsRevenue".also {
                            binding.yesterday.revenueTextView.text = it
                        }
                        //Past 30 days
                        val past30Days = now - 30.days
                        val past30DaysTrips =
                            trips.filter { trip -> trip.requestTime.after(past30Days) }
                        val past30DaysTripsRevenue =
                            past30DaysTrips.fold(0) { acc, trip -> (acc + trip.fare).roundToInt() }
                        "${past30DaysTrips.size}".also {
                            binding.past30Days.tripsTextView.text = it
                        }
                        "$past30DaysTripsRevenue".also {
                            binding.past30Days.revenueTextView.text = it
                        }

                        // All time
                        val revenue = trips.fold(0) { acc, trip -> (acc + trip.fare).roundToInt() }
                        "${trips.size}".also {
                            binding.allTime.tripsTextView.text = it
                        }
                        "$revenue".also {
                            binding.allTime.revenueTextView.text = it
                        }

                    }
                }
                Status.LOADING -> {
                    Log.d(TAG, "observeTrips: Loading...")

                }
                Status.ERROR -> {
                    Log.d(TAG, "onViewCreated: ${it}")
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).apply {
                        setAction(getString(R.string.retry_text)) {
                            statViewModel.getTrips()
                        }
                    }.show()
                }
            }
        }
    }


}