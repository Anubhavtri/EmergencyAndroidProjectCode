/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.plans

import android.content.Context
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.math.MathUtils
import androidx.recyclerview.widget.RecyclerView
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.PlanItemBinding
import com.pickurpage.emergencydriver.databinding.TripsItemBinding
import com.pickurpage.emergencydriver.models.Plan
import com.pickurpage.emergencydriver.models.Trip
import com.pickurpage.emergencydriver.models.TripStatus
import java.math.RoundingMode
import java.text.DecimalFormat
import kotlin.collections.ArrayList

class PlanRecyclerAdapter(private var planList: ArrayList<Plan>, private val context: Context, private val onItemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<PlanRecyclerAdapter.ViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = PlanItemBinding.inflate(layoutInflater, parent, false)
        return ViewHolder(binding, context, onItemClickListener)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val plan = planList[position]
        holder.bind(plan)
    }

    override fun getItemCount(): Int = planList.size

    class ViewHolder(_binding: PlanItemBinding, val context: Context, onItemClickListener: OnItemClickListener) : RecyclerView.ViewHolder(_binding.root) {
        private val binding: PlanItemBinding = _binding
        init {
            binding.selectPlanButton.setOnClickListener {
                onItemClickListener.onClickComplete(bindingAdapterPosition)
            }
        }

        fun bind(plan: Plan) {
            "${plan.name} ${context.getString(R.string.days_text)}".also { binding.nameTextView.text = it }
            binding.validityInDaysTextView.text = plan.validityInDays.toString()
            "${plan.price} ${plan.currency}".also { binding.priceTextView.text = it }

            val perday = plan.price / plan.validityInDays
            val df = DecimalFormat("#.##")
            df.roundingMode = RoundingMode.UP
            val roundoff = df.format(perday)
            val displayPerDay = "(~$roundoff ${plan.currency}${context.getString(R.string.per_day)})"
            binding.perDayTextView.text =  displayPerDay

        }

    }

    interface OnItemClickListener {
        fun onClickComplete(position: Int)
    }
}