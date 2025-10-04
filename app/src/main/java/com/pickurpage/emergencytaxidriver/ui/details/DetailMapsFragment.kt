/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.details

import android.Manifest
import android.annotation.SuppressLint
import androidx.fragment.app.Fragment

import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.maxkeppeler.sheets.core.SheetStyle
import com.maxkeppeler.sheets.info.InfoSheet
import com.pickurpage.emergencydriver.MainActivity
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.databinding.FragmentDetailMapsBinding
import com.vmadalin.easypermissions.EasyPermissions
import com.vmadalin.easypermissions.dialogs.SettingsDialog
import com.pickurpage.emergencydriver.R

class DetailMapsFragment : Fragment(), EasyPermissions.PermissionCallbacks {

    private var _binding: FragmentDetailMapsBinding? = null
    private val binding get() = _binding!!
    private val TAG = "DetailMapsFragment"

    private val viewModel: MainViewModel by activityViewModels()

    private val REQUEST_CODE_PERMISSION_FOR_LOCATION = 2000
    private lateinit var mMap: GoogleMap
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireContext())
    }
    private val locationRequest: LocationRequest by lazy {
        LocationRequest.create().apply {
            interval = 60000
            fastestInterval = 30000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }
    }

    private val locationCallback by lazy {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult ?: return
                for (location in locationResult.locations) {
                    // Update UI with location data
                    Log.d(TAG, "onLocationResult: $location")
                    // Send location to server
                }
            }
        }
    }




    @SuppressLint("MissingPermission")
    private val callback = OnMapReadyCallback { googleMap ->
        mMap = googleMap
        /**
         * Manipulates the map once available.
         * This callback is triggered when the map is ready to be used.
         * This is where we can add markers or lines, add listeners or move the camera.
         * In this case, we just add a marker near Sydney, Australia.
         * If Google Play services is not installed on the device, the user will be prompted to
         * install it inside the SupportMapFragment. This method will only be triggered once the
         * user has installed Google Play services and returned to the app.
         */
        mMap.isMyLocationEnabled = hasLocationPermission()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        stopLocationUpdates()
        (requireActivity() as MainActivity).supportActionBar?.show()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (requireActivity() as MainActivity).supportActionBar?.hide()
        _binding = FragmentDetailMapsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment?.getMapAsync(callback)

        YoYo.with(Techniques.BounceInUp)
            .duration(500)
            .repeat(0)
            .playOn(binding.bookingSheet.root)


//        viewModel.getCountDown().observe(viewLifecycleOwner) {
//            binding.bookingSheet.countDownView.countDown.text = it?.toString()
//        }
//
//
//
//        binding.bookingSheet.bookingDetails.declineButton.setOnClickListener {
//            viewModel.cancelTimer()
//        }
//
//        binding.bookingSheet.bookingDetails.acceptBooking.setOnClickListener {
//            viewModel.startTimer()
//        }

        if (!hasLocationPermission()) {
            InfoSheet().show(requireContext()) {
                title("Allow Precise location permission")
                content("Precise Location permission is need for the application to work correctly. ")
                drawable(R.drawable.ic_round_my_location_24)
                drawableColor(R.color.colorPrimary)
                style(SheetStyle.DIALOG)
                displayNegativeButton(false)
                onPositive("Ok") {
                    requestLocationPermission()
                }
            }
        } else {
            checkSettingsAndStartLocationUpdates()
        }
    }

    private fun checkSettingsAndStartLocationUpdates() {
        val locationSettingsRequest =
            LocationSettingsRequest.Builder().addLocationRequest(locationRequest).build()
        val settingsClient = LocationServices.getSettingsClient(requireContext())
        val task = settingsClient.checkLocationSettings(locationSettingsRequest)

        task.addOnSuccessListener {
            // Settings of device satisfied, so start location updates
            startLocationUpdates()
        }
        task.addOnFailureListener {
            if (it is ResolvableApiException) {
                it.startResolutionForResult(this.requireActivity(), 1001)
            }
            Log.d(TAG, "checkSettingsAndStartLocationUpdates: Excepted ${it.localizedMessage}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
        // Also zoom to current user location
        mMap.isMyLocationEnabled = true
        zoomToUserLocation()
    }

    @SuppressLint("MissingPermission")
    private fun zoomToUserLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            mMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(
                        location.latitude,
                        location.longitude
                    ), 15.0f
                )
            )
        }
    }


    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun hasLocationPermission() =
        EasyPermissions.hasPermissions(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)

    private fun requestLocationPermission() {
        EasyPermissions.requestPermissions(
            this,
            "Location permission is needed for application to work",
            REQUEST_CODE_PERMISSION_FOR_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsDenied(requestCode: Int, perms: List<String>) {
        Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_LONG).show()
        if (EasyPermissions.permissionPermanentlyDenied(this, Manifest.permission.CAMERA)) {
            SettingsDialog.Builder(requireContext()).build().show()
        } else {
            requestLocationPermission()
        }
    }

    override fun onPermissionsGranted(requestCode: Int, perms: List<String>) {
        checkSettingsAndStartLocationUpdates()
    }
}