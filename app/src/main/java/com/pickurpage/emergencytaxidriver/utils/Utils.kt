/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.utils

import android.view.View
import androidx.fragment.app.Fragment
import com.firebase.ui.auth.data.model.Resource
import com.google.android.material.snackbar.Snackbar
import com.pickurpage.emergencydriver.models.Status
import com.vmadalin.easypermissions.EasyPermissions

fun View.showSnackbar(message: String?, length: Int = Snackbar.LENGTH_SHORT) {
    message?.let {
        Snackbar.make(rootView, message, length).show()
    }
}



