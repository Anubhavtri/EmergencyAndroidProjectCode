/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.trips

import android.content.Context
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pickurpage.emergencydriver.databinding.TripsItemBinding
import com.pickurpage.emergencydriver.models.Trip
import com.pickurpage.emergencydriver.models.TripStatus
import kotlin.collections.ArrayList
import kotlin.math.ceil

class TripRecyclerAdapter(private var tripList: ArrayList<Trip>,private val context: Context, private val onItemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<TripRecyclerAdapter.ViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = TripsItemBinding.inflate(layoutInflater, parent, false)
        return ViewHolder(binding, context, onItemClickListener)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val trip = tripList[position]
        holder.bind(trip)
    }

    override fun getItemCount(): Int = tripList.size

    class ViewHolder(_binding: TripsItemBinding,val context: Context, onItemClickListener: OnItemClickListener) : RecyclerView.ViewHolder(_binding.root) {
        private val binding: TripsItemBinding = _binding
        init {
            binding.completeTripButton.setOnClickListener {
                onItemClickListener.onClickComplete(bindingAdapterPosition)
            }
        }

        fun bind(trip: Trip) {
            binding.originTextView.text = trip.origin.address + trip._id
            binding.destinationTextView.text = trip.destination.address
            binding.fareTextView.text = ceil(trip.fare).toString()
            binding.durationTextView.text = trip.durationText
            binding.distanceTextView.text = trip.distanceText
            binding.statusTextView.text = trip.status.name
            binding.dateTextView.text = DateFormat.getMediumDateFormat(context).format(trip.requestTime)
            if (trip.status == TripStatus.STARTED) {
                binding.completeTripButton.visibility = View.VISIBLE
            } else {
                binding.completeTripButton.visibility = View.GONE
            }
        }

    }

    interface OnItemClickListener {
        fun onClickComplete(position: Int)
    }
}