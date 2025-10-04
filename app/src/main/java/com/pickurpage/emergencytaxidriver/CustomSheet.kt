/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.maxkeppeler.sheets.core.IconButton
import com.maxkeppeler.sheets.core.Sheet
import com.maxkeppeler.sheets.core.SheetStyle
import com.maxkeppeler.sheets.core.TopStyle
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.databinding.CustomSheetBinding
import com.pickurpage.emergencydriver.models.Status

private typealias PositiveListener = () -> Unit

@Suppress("unused")
class CustomSheet : Sheet() {

    private val TAG = "CustomSheet"
    override val dialogTag = "CustomSheet"
    lateinit var binding: CustomSheetBinding

    private val viewModel: MainViewModel by activityViewModels()

    fun onPositive(positiveListener: PositiveListener) {
        this.positiveListener = positiveListener
    }

    fun onPositive(@StringRes positiveRes: Int, positiveListener: PositiveListener? = null) {
        this.positiveText = windowContext.getString(positiveRes)
        this.positiveListener = positiveListener
    }

    fun onPositive(positiveText: String, positiveListener: PositiveListener? = null) {
        this.positiveText = positiveText
        this.positiveListener = positiveListener
    }

    /**
     * Implement this method and add your own layout, which will be appended to the default sheet with toolbar and buttons.
     */
    override fun onCreateLayoutView(): View {

        // Inflate layout through binding class and return the root view
        return CustomSheetBinding.inflate(LayoutInflater.from(activity)).also { binding = it }.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        setButtonPositiveListener {  } If you want to override the default positive click listener
//        displayButtonsView() If you want to change the visibility of the buttons view
//        displayButtonPositive() Hiding the positive button will prevent clicks
//        hideToolbar() Hide the toolbar of the sheet, the title and the icon

        binding.countDown.start(60000)
        binding.countDown.setOnCountdownEndListener {
        }
//        binding.toDetailMapsFragment.setOnClickListener {
//            findNavController().navigate(R.id.detailMapsFragment)
//            this.dismiss()
//        }


//        viewModel.getDriver()
//        viewModel.driver.observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.ERROR -> binding.contentTextView.text = it.message
//            }
//        }
    }


    /** Build [CustomSheet] and show it later. */
    fun build(ctx: Context, width: Int? = null, func: CustomSheet.() -> Unit): CustomSheet {
        this.windowContext = ctx
        this.width = width
        this.func()
        return this
    }

    /** Build and show [CustomSheet] directly. */
    fun show(ctx: Context, width: Int? = null, func: CustomSheet.() -> Unit): CustomSheet {
        this.windowContext = ctx
        this.width = width
        this.func()
        this.show()
        return this
    }

}