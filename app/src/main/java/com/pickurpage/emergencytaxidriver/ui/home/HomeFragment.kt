/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Typeface
import android.location.Location
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.pickurpage.emergencydriver.ViewModels.MainViewModel
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.utils.IPreferenceHelper
import com.pickurpage.emergencydriver.utils.PreferenceManager
import com.pickurpage.emergencydriver.databinding.FragmentHomeBinding
import com.vmadalin.easypermissions.EasyPermissions
import com.vmadalin.easypermissions.dialogs.SettingsDialog
import java.util.*
import kotlin.math.ceil
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.DirectionPickerViewBinding


class HomeFragment : Fragment(), EasyPermissions.PermissionCallbacks {

    private var _binding: FragmentHomeBinding? = null
    private val TAG = "HomeFragment"
//    private val bottomSheetBehavior get() = BottomSheetBehavior<View>.

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private var _isSocketConnected = false

    private var userLocationMarker: Marker? = null

    private lateinit var homeViewModel: HomeViewModel


    private var driverStatus= true
    private val REQUEST_CODE_PERMISSION_FOR_LOCATION = 2000
    private lateinit var mMap: GoogleMap
    private val preferenceHelper: IPreferenceHelper by lazy { PreferenceManager(context!!) }
    private val _trips = arrayListOf<Trip>()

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
//        val sydney = LatLng(-34.0, 151.0)
//        googleMap.addMarker(MarkerOptions().position(sydney).title("Marker in Sydney"))
//        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15.0f))
        mMap.isMyLocationEnabled = hasLocationPermission()
    }

    private val locationCallback by lazy {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult ?: return
                for (location in locationResult.locations) {
                    // Update UI with location data
                    Log.d(TAG, "onLocationResult: $location")
                    homeViewModel.updateLocation(location)
                    setUserLocationMarker(locationResult.lastLocation)
                }
            }
        }
    }

    private fun setUserLocationMarker(location: Location) {
        val latlng = LatLng(location.latitude, location.longitude)
        if (userLocationMarker == null) {
            Log.d(TAG, "setUserLocationMarker: Marker is null")
            val markerOptions = MarkerOptions().apply {
                position(latlng)
                icon(BitmapDescriptorFactory.fromResource(R.drawable.taxi))
                anchor(0.5f, 0.5f)
            }
            userLocationMarker = mMap.addMarker(markerOptions)
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlng, 17f))
        } else {
            Log.d(TAG, "setUserLocationMarker: Marker is NOT null, changing position")
            userLocationMarker?.position = latlng
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlng, 17f))
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        stopLocationUpdates()
        homeViewModel.closeSocketConection()
    }

    private val bottomSheetBehavior get() = BottomSheetBehavior.from(binding.bottomSheet.bottomSheetView)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().currentDestination?.label = ""


        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment?.getMapAsync(callback)

        val repository = Repository()
        val viewModelFactory = HomeViewModelFactory(repository)
        homeViewModel = ViewModelProvider(this, viewModelFactory).get(HomeViewModel::class.java)

        Log.e("TAG","SocketINITTT"+preferenceHelper.getApiKey())
        getSystemLocale()
//        if(!preferenceHelper.getApiKey().equals("") || preferenceHelper.getApiKey() !=""){
//            Log.e("TAG","SocketINITTTGiv")
//
//            homeViewModel.initSocket()
//
//
//
//            binding.mToggleSwitch.typeface = Typeface.DEFAULT_BOLD
//
//            homeViewModel.onConnectedListener().observe(viewLifecycleOwner) {
//                if (it) {
//                    _isSocketConnected = true
//                    binding.socketConnectedImageView.setColorFilter(
//                        ContextCompat.getColor(
//                            this.requireContext(),
//                            R.color.green
//                        )
//                    )
//                    binding.socketConnectedImageView.clearAnimation()
//                } else {
//                    _isSocketConnected = false
//                    binding.socketConnectedImageView.setColorFilter(
//                        ContextCompat.getColor(
//                            this.requireContext(),
//                            R.color.red
//                        )
//                    )
//
//                    val animation: Animation =
//                        AlphaAnimation(1F, 0F) // Change alpha from fully visible to invisible
//                    animation.duration = 200 // duration - half a second
//                    animation.interpolator = AccelerateInterpolator()// do not alter animation rate
//                    animation.repeatCount = Animation.INFINITE // Repeat animation infinitely
//                    animation.repeatMode =
//                        Animation.REVERSE // Reverse animation at the end so the button will fade back in
//                    binding.socketConnectedImageView.startAnimation(animation)
//                }
//            }
////        binding.isAvailableSwitch.setOnCheckedChangeListener { _, isChecked ->
////            homeViewModel.updateIsAvailable(isChecked)
////        }
//
//            binding.mToggleSwitch.setOnToggledListener() { _, isOn: Boolean ->
//                Log.d(TAG, "Socket status: $_isSocketConnected")
//                changeToggleSwitchColor(isOn)
//                homeViewModel.updateIsAvailable(isOn)
//            }
//
//            homeViewModel.getCountDown().observe(viewLifecycleOwner) {
//                Log.d(TAG, "handleNewTrip: $it")
//                if (it != null) {
//                    binding.bottomSheet.bookingDetailsView.countDownView.countDown.text =
//                        it.toString()
//                }
//                if (it == 0) {
//                    Log.d(TAG, "handleNewTrip: To auto cancel trip")
//                    Snackbar.make(
//                        this.requireView(),
//                        getString(R.string.trip_rejected_auto_snackbar),
//                        Snackbar.LENGTH_LONG
//                    ).show()
//                    homeViewModel.cancelTimer()
//                    homeViewModel.updateTripStatus(TripStatus.DECLINED)
//                }
//            }
//
//
//
//
//
//
//
//
//            homeViewModel.onTrip().observe(viewLifecycleOwner) {
//                Log.e("TAG","trippppp")
//                Log.d(TAG, "onViewCreated: Trip $it")
//                it?.let {
//                    binding.mToggleSwitch.isEnabled = false
////                binding.isAvailableSwitch.isEnabled = false
//                    binding.mToggleSwitch.isOn = false
//                    changeToggleSwitchColor(false)
//                    homeViewModel.updateIsAvailable(false)
//                    handleNewTrip(it)
//                }
//                if (it == null) {
//                    Log.e("TAG","tripppppssssss")
//
//                    binding.mToggleSwitch.isEnabled = true
////                binding.isAvailableSwitch.isEnabled = true
//                    changeToggleSwitchColor(true)
//                    homeViewModel.updateIsAvailable(true)
//                    binding.mToggleSwitch.isOn = true
//                    resetBookingSheet()
//                }
//            }
//
//        }
//        homeViewModel = ViewModelProvider(this).get(HomeViewModelhorizontal_logo.png::class.java)
        //Connect to socket instance
//        homeViewModel.initSocket()

//        Log.d(TAG, "onViewCreated: ${context?.resources?.configuration?.locale?.country}")
//        Log.d(TAG, "onViewCreated: ${context?.resources?.configuration?.locale?.displayCountry}")
//        Log.d(TAG, "onViewCreated: ${context?.resources?.configuration?.locale?.isO3Country}")


//        this.context?.let { context ->
//            val locale: String
//            locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                context.resources.configuration.locales[0].country
//            } else {
//                context.resources.configuration.locale.country
//            }
//            Log.d(TAG, "onViewCreated: ${context.resources.configuration.locales[0].country}")
//            Log.d(TAG, "onViewCreated locale: $locale")
//        }

        binding.mToggleSwitch.typeface = Typeface.DEFAULT_BOLD

        homeViewModel.onConnectedListener().observe(viewLifecycleOwner) {
            if (it) {
                _isSocketConnected = true
                binding.socketConnectedImageView.setColorFilter(
                    ContextCompat.getColor(
                        this.requireContext(),
                        R.color.green
                    )
                )
                binding.socketConnectedImageView.clearAnimation()
            } else {
                _isSocketConnected = false
                binding.socketConnectedImageView.setColorFilter(
                    ContextCompat.getColor(
                        this.requireContext(),
                        R.color.red
                    )
                )

                val animation: Animation =
                    AlphaAnimation(1F, 0F) // Change alpha from fully visible to invisible
                animation.duration = 200 // duration - half a second
                animation.interpolator = AccelerateInterpolator()// do not alter animation rate
                animation.repeatCount = Animation.INFINITE // Repeat animation infinitely
                animation.repeatMode =
                    Animation.REVERSE // Reverse animation at the end so the button will fade back in
                binding.socketConnectedImageView.startAnimation(animation)
            }
        }
//        binding.isAvailableSwitch.setOnCheckedChangeListener { _, isChecked ->
//            homeViewModel.updateIsAvailable(isChecked)
//        }

        binding.mToggleSwitch.setOnToggledListener() { _, isOn: Boolean ->
            Log.d(TAG, "Socket status: $_isSocketConnected")
            changeToggleSwitchColor(isOn)
            homeViewModel.updateIsAvailable(isOn)
        }

        homeViewModel.getCountDown().observe(viewLifecycleOwner) {
            Log.d(TAG, "handleNewTrip: $it")
            if (it != null) {
                binding.bottomSheet.bookingDetailsView.countDownView.countDown.text =
                    it.toString()
            }
            if (it == 0) {
                Log.d(TAG, "handleNewTrip: To auto cancel trip")
                Snackbar.make(
                    this.requireView(),
                    getString(R.string.trip_rejected_auto_snackbar),
                    Snackbar.LENGTH_LONG
                ).show()
                homeViewModel.cancelTimer()
                homeViewModel.updateTripStatus(TripStatus.DECLINED)
            }
        }



        homeViewModel.onTrip().observe(viewLifecycleOwner) {
            Log.d(TAG, "onViewCreated: Trip ${it.toString()}")
            Log.d(TAG, "onViewCreated: Tripit ${it?.destination?.location?.latitude}")
            if (it?.status != null) {
                it?.let {
                    //               binding.mToggleSwitch.isEnabled = false
//                binding.isAvailableSwitch.isEnabled = false
                    binding.mToggleSwitch.isOn = false
                    changeToggleSwitchColor(false)
                    homeViewModel.updateIsAvailable(false)
                    Log.d(TAG, "handleNewTrip: Tripit" +it.status)
                    handleNewTrip(it)
                }
            } else{
                if (it == null) {
                    binding.mToggleSwitch.isEnabled = true
//                binding.isAvailableSwitch.isEnabled = true
                    changeToggleSwitchColor(true)
                    homeViewModel.updateIsAvailable(true)
                    binding.mToggleSwitch.isOn = true
                    resetBookingSheet()
                }
        }
        }

        viewModel.onDriver().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    Log.d(TAG, "onViewCreated: ${it.data}")
                    Log.d(TAG, "onViewCreated: ${it.data?.isAvailable}")
                    it.data?.let {
                        it.isAvailable?.let {
                            binding.mToggleSwitch.isOn = it
                            changeToggleSwitchColor(it)
                        }
                    }

                }
                Status.ERROR -> Log.d(TAG, "onViewCreated: ${it.statusCode} ${it.message}")
                Status.LOADING -> Log.d(TAG, "onViewCreated: Loading")
            }
        }
        // -------------------condition added for if subscription ended --------------------------------------
//        viewModel.onSubscription().observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.SUCCESS -> {
//                    it.data?.let { subscription: Subscription ->
//                        Log.d(TAG, "onViewCreated: $subscription")
//                        subscription.endDate?.after(Date())?.let {
//                            if (it) {
//                                binding.bottomSheet.titleTextView.text =
//                                    getString(R.string.waiting_for_booking)
//                                binding.bottomSheet.progressIndicator.visibility = View.VISIBLE
//                                binding.mToggleSwitch.visibility = View.VISIBLE
//                            } else {
////                                binding.bottomSheet.titleTextView.text =
////                                    getString(R.string.you_dont_have_any_subscriptions)
////                                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
////                                binding.mToggleSwitch.visibility = View.INVISIBLE
//                                // -------------------condition added for if subscription ended --------------------------------------
//                                binding.bottomSheet.titleTextView.text =
//                                    getString(R.string.waiting_for_booking)
//                                binding.bottomSheet.progressIndicator.visibility = View.VISIBLE
//                                binding.mToggleSwitch.visibility = View.VISIBLE
//                            }
//                        }
//                    }
//                }
//                Status.LOADING -> {
//                    Log.d(TAG, "onViewCreated: Loading recent subscription ")
//                }
//                Status.ERROR -> {
//                    Snackbar.make(
//                        this.requireView(),
//                        "${it.status} | ${it.message}",
//                        Snackbar.LENGTH_LONG
//                    ).show()
//                }
//            }
//        }

        if (!hasLocationPermission()) {
            MaterialAlertDialogBuilder(this.requireContext())
                .setTitle(resources.getString(R.string.allow_precise_location))
                .setMessage(resources.getString(R.string.allow_precise_location_content))
                .setPositiveButton(resources.getString(R.string.ok_text)) { dialog, which ->
                    requestLocationPermission()
                }
                .show()
        } else {
            checkSettingsAndStartLocationUpdates()
        }

    }

    private fun changeToggleSwitchColor(isOn: Boolean) {
        if (isOn) {
            binding.mToggleSwitch.colorOn =
                ContextCompat.getColor(this.requireContext(), R.color.green)
        } else {
            binding.mToggleSwitch.colorOn =
                ContextCompat.getColor(this.requireContext(), R.color.red)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: ")
        viewModel.getDriver()
//        homeViewModel.initSocket()

    }

    override fun onResume() {
        super.onResume()
        homeViewModel.initSocket()
        driverStatus = true
        val driverStatuss = DriverStatus(driverStatus)
        homeViewModel.updateDriverStatus(driverStatuss)
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: ")
//        changeToggleSwitchColor(false)
//        homeViewModel.updateIsAvailable(false)
        homeViewModel.closeSocketConection()
        driverStatus = false
        val driverStatuss = DriverStatus(driverStatus)
        homeViewModel.updateDriverStatus(driverStatuss)
    }

    override fun onStop() {
        super.onStop()
        driverStatus = false
        val driverStatuss = DriverStatus(driverStatus)
        homeViewModel.updateDriverStatus(driverStatuss)
        Log.d(TAG, "onStop: ")
    }

    private fun handleNewTrip(trip: Trip) {
        // Settings text views
        Log.e("TAG","adress"+trip.origin.address +"=="+trip.destination.address)
        binding.bottomSheet.root.visibility = View.VISIBLE
//        binding.bottomSheet.bookingDetailsView.originTextView.text = trip.origin.address
        binding.bottomSheet.bookingDetailsView.whenValueTextView.text = trip.destination.address
        binding.bottomSheet.bookingDetailsView.distanceTextView.text = trip.distanceText
        binding.bottomSheet.bookingDetailsView.whenValueTextView.text = trip.durationText
        binding.bottomSheet.bookingDetailsView.supervisedTextViewValue.text = trip.emergencyDetail.monitorName
//        binding.bottomSheet.bookingDetailsView.StoryOfEmeregncyNameTextView.text = trip.emergencyDetail.modalWhoCalled +"at"+trip.emergencyDetail.emergencyTime
        binding.bottomSheet.bookingDetailsView.theProblemTextViewValue.text = trip.emergencyDetail.modalProblem
//        binding.bottomSheet.bookingDetailsView.ObservationNameTextView.text = trip.emergencyDetail.modalObservations
        binding.bottomSheet.bookingDetailsView.fareTextView.text = ceil(trip.fare).toString()
        binding.bottomSheet.bookingDetailsView.passengerPhoneValueTextView.text =
            trip.passengerPhoneNumber
        binding.bottomSheet.bookingDetailsView.driverNameTextView.text =
            trip.passengerName

//        binding.bottomSheet.bookingDetailsView.originTextView.setOnClickListener {
//            mMap.animateCamera(
//                CameraUpdateFactory.newLatLngZoom(
//                    LatLng(
//                        trip.origin.location.latitude,
//                        trip.origin.location.longitude
//                    ), 15.0f
//                )
//            )
//        }

        binding.bottomSheet.bookingDetailsView.destinationTextView.setOnClickListener {
            mMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(
                        trip.destination.location.latitude,
                        trip.destination.location.longitude
                    ), 15.0f
                )
            )
        }

        //        show markers on map
        val originMarker = MarkerOptions().apply {
            position(
                LatLng(
                    trip.origin.location.latitude,
                    trip.origin.location.longitude
                )
            )
            title(trip.origin.address)
            icon(BitmapDescriptorFactory.fromResource(R.drawable.origin))
            anchor(0.5f, 0.5f)
        }

        val destinationMarker = MarkerOptions().apply {
            position(
                LatLng(
                    trip.destination.location.latitude,
                    trip.destination.location.longitude
                )
            )
            title(trip.destination.address)
            icon(BitmapDescriptorFactory.fromResource(R.drawable.destination))
            anchor(0.5f, 0.5f)
        }

        mMap.addMarker(originMarker)
        mMap.addMarker(destinationMarker)
        mMap.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(
                    trip.origin.location.latitude,
                    trip.origin.location.longitude
                ), 15.0f
            )
        )

//        binding.bottomSheet.bookingDetailsView.acceptBooking.setOnClickListener {
//          //  homeViewModel.updateTripStatus(TripStatus.ACCEPTED)
//            homeViewModel.updateTripStatus(TripStatus.DISPATCHED)
//        }

        binding.bottomSheet.bookingDetailsView.declineButton.setOnClickListener {
            homeViewModel.updateTripStatus(TripStatus.DECLINED)
        }
//        binding.bottomSheet.bookingDetailsView.startTripButton.setOnClickListener {
//            homeViewModel.updateTripStatus(TripStatus.STARTED)
//        }
        binding.bottomSheet.bookingDetailsView.startTripButton.setOnClickListener {
            homeViewModel.updateTripStatus(TripStatus.DISPATCHED)
        }

//         fun onClickComplete(position: Int) {
//            val trip = _trips[position]
//            trip.status = TripStatus.SOLVED
//            homeViewModel.updateTripStatus(trip).observe(viewLifecycleOwner) {
//                when (it.status) {
//                    Status.SUCCESS -> {
//                        it.data?.let { trip ->
//                            binding.recyclerView.adapter!!.notifyItemChanged(position, trip)
//                        }
//                        binding.swipeRefresh.isRefreshing = false
//                    }
//                    Status.LOADING -> {
//                        binding.swipeRefresh.isRefreshing = true
//
//                    }
//                    Status.ERROR -> {
//                        binding.swipeRefresh.isRefreshing = false
//                        Snackbar.make(
//                            this.requireView(),
//                            "${it.status} | ${it.message}",
//                            Snackbar.LENGTH_LONG
//                        ).show()
//                    }
//                }
//            }
//        }

//        binding.bottomSheet.bookingDetailsView.directionsToOriginButton.setOnClickListener {
//
//            val directionsPickerBinding = DirectionPickerViewBinding.inflate(
//                LayoutInflater.from(
//                    this.requireContext(),
//                ),
//                null,
//                false
//            )
//
//            val dialog = MaterialAlertDialogBuilder(this.requireContext())
//                .setView(directionsPickerBinding.root)
//                .show()
//
//
//            directionsPickerBinding.wazeButton.setOnClickListener {
//                val intUri =
//                    Uri.parse("https://waze.com/ul?q=${trip.origin.location.latitude},${trip.origin.location.longitude}&navigate=yes&zoom=17\"")
//                val mapIntent = Intent(Intent.ACTION_VIEW, intUri)
//                activity?.packageManager?.let {
//                    if (mapIntent.resolveActivity(it) != null) {
//                        startActivity(mapIntent)
//                    } else {
//                        val intent = Intent(
//                            Intent.ACTION_VIEW,
//                            Uri.parse("market://details?id=com.waze")
//                        )
//                        startActivity(intent);
//                    }
//                }
//                dialog.hide()
//            }
//            directionsPickerBinding.googleMapsButton.setOnClickListener {
//                val gmmIntentUri: Uri = Uri.parse(
//                    "google.navigation:q=${trip.origin.location.latitude},${trip.origin.location.longitude}"
//                )
//                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
//                mapIntent.setPackage("com.google.android.apps.maps")
//                activity?.packageManager?.let {
//                    if (mapIntent.resolveActivity(it) != null) {
//                        startActivity(mapIntent)
//                    }
//                }
//                dialog.hide()
//            }
//
//
//        }

        binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.setOnClickListener {

            val directionsPickerBinding = DirectionPickerViewBinding.inflate(
                LayoutInflater.from(
                    this.requireContext(),
                ),
                null,
                false
            )
            val dialog = MaterialAlertDialogBuilder(this.requireContext())
                .setView(directionsPickerBinding.root)
                .show()
            directionsPickerBinding.wazeButton.setOnClickListener {
                val intUri =
                    Uri.parse("https://waze.com/ul?q=${trip.destination.location.latitude},${trip.destination.location.longitude}&navigate=yes&zoom=17\"")
                val mapIntent = Intent(Intent.ACTION_VIEW, intUri)
                activity?.packageManager?.let {
                    if (mapIntent.resolveActivity(it) != null) {
                        startActivity(mapIntent)
                    } else {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=com.waze")
                        )
                        startActivity(intent);
                    }
                }
                dialog.hide()
            }
            directionsPickerBinding.googleMapsButton.setOnClickListener {
                val gmmIntentUri: Uri = Uri.parse(
                    "google.navigation:q=${trip.destination.location.latitude},${trip.destination.location.longitude}"
                )
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                activity?.packageManager?.let {
                    if (mapIntent.resolveActivity(it) != null) {
                        startActivity(mapIntent)
                    }
                }
                dialog.hide()
            }
        }

        binding.bottomSheet.bookingDetailsView.passengerPhoneButton.setOnClickListener {
            val phoneUri = Uri.parse("tel:" + trip.passengerPhoneNumber)
            val intent = Intent(Intent.ACTION_DIAL, phoneUri)
            activity?.packageManager?.let {
                if (intent.resolveActivity(it) != null) {
                    startActivity(intent)
                }
            }
        }



        binding.bottomSheet.bookingDetailsView.completeTripButton.setOnClickListener {
            //homeViewModel.updateTripStatus(TripStatus.COMPLETED)
            homeViewModel.updateTripStatus(TripStatus.SOLVED)

            val textView: TextView =
                LayoutInflater.from(this.requireContext())
                    .inflate(R.layout.dialog_text, null) as TextView
           // textView.text = ceil(trip.fare).toString()

            val title = getString(R.string.capture_images)
            MaterialAlertDialogBuilder(this.requireContext())
                .setTitle(title)
             //   .setView(textView)
                .setMessage("You have reached the place of the emergency.\n" +
                        "Do not forget to document the help provided by you by taking pictures and or videos and sending these to the central office using your WhatsApp.")
             //   .setIcon(R.drawable.ic_baseline_attach_money_24)
                .setPositiveButton(getString(R.string.ok_text)) { dialog, which ->
                }
                .show()
        }

        binding.bottomSheet.bookingDetailsView.canceltrip.setOnClickListener {
            homeViewModel.updateTripStatus(TripStatus.CANCELLED)
        }

        binding.bottomSheet.bookingDetailsView.root.visibility = View.VISIBLE
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        Log.e("TAG","status-----"+trip.status)
        when (trip.status) {
            TripStatus.ACTIVE -> {

                val player = MediaPlayer.create(this.requireContext(), R.raw.mess_call)
                player.start()

                bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

                binding.bottomSheet.titleTextView.text = getString(R.string.emergency_booking_details_title)

                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.startTripButton.visibility = View.VISIBLE
                binding.bottomSheet.bookingDetailsView.completeTripButton.visibility =
                    View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.passengerPhoneButton.visibility =
                    View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToOriginButton.visibility =
//                    View.VISIBLE
                binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.visibility =
                    View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.countDownView.root.visibility =
                    View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.acceptBooking.visibility = View.INVISIBLE
//                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.startTripButton.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.completeTripButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.passengerPhoneButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToOriginButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.countDownView.root.visibility = View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.acceptBooking.visibility = View.VISIBLE
//              //  binding.bottomSheet.bookingDetailsView.declineButton.visibility = View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.noteCancelBookingTextView.visibility =
//                    View.GONE
//                binding.bottomSheet.bookingDetailsView.canceltrip.visibility = View.GONE
//
//                homeViewModel.startTimer()

            }
            TripStatus.DISPATCHED -> {
//                binding.bottomSheet.titleTextView.text = getString(R.string.booking_details_title)
//
//                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.startTripButton.visibility = View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.completeTripButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.passengerPhoneButton.visibility =
//                    View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToOriginButton.visibility =
//                    View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.countDownView.root.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.acceptBooking.visibility = View.INVISIBLE
//             //   binding.bottomSheet.bookingDetailsView.declineButton.visibility = View.INVISIBLE
////                binding.bottomSheet.bookingDetailsView.noteCancelBookingTextView.visibility =
////                    View.VISIBLE
////                binding.bottomSheet.bookingDetailsView.canceltrip.visibility = View.VISIBLE

                binding.bottomSheet.titleTextView.text = getString(R.string.current_ride)
                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.passengerPhoneButton.visibility =
                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToOriginButton.visibility =
//                    View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.startTripButton.visibility = View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.completeTripButton.visibility = View.VISIBLE
                binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.visibility =
                    View.VISIBLE
                binding.bottomSheet.bookingDetailsView.countDownView.root.visibility =
                    View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.acceptBooking.visibility = View.INVISIBLE
              //  binding.bottomSheet.bookingDetailsView.declineButton.visibility = View.INVISIBLE
                binding.bottomSheet.bookingDetailsView.noteCancelBookingTextView.visibility =
                    View.GONE
                binding.bottomSheet.bookingDetailsView.canceltrip.visibility = View.GONE

            }
            TripStatus.DECLINED, TripStatus.CANCELLED -> {
                resetBookingSheet()
            }
//            TripStatus.DISPATCHED -> {
//                binding.bottomSheet.titleTextView.text = getString(R.string.current_ride)
//                binding.bottomSheet.progressIndicator.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.passengerPhoneButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToOriginButton.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.startTripButton.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.completeTripButton.visibility = View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.directionsToDestinationButton.visibility =
//                    View.VISIBLE
//                binding.bottomSheet.bookingDetailsView.countDownView.root.visibility =
//                    View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.acceptBooking.visibility = View.INVISIBLE
//              //  binding.bottomSheet.bookingDetailsView.declineButton.visibility = View.INVISIBLE
//                binding.bottomSheet.bookingDetailsView.noteCancelBookingTextView.visibility =
//                    View.GONE
//                binding.bottomSheet.bookingDetailsView.canceltrip.visibility = View.GONE
//
//            }
            TripStatus.SOLVED -> {
                resetBookingSheet()
            }

            else -> {

            }
        }

    }

    private fun resetBookingSheet() {
        binding.bottomSheet.titleTextView.text = getString(R.string.waiting_for_booking)
        binding.bottomSheet.progressIndicator.visibility = View.VISIBLE
        binding.bottomSheet.bookingDetailsView.root.visibility = View.GONE
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        mMap.clear()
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
            location?.let {
                mMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(
                            location.latitude,
                            location.longitude
                        ), 15.0f
                    )
                )
            }
        }.addOnFailureListener {
            Log.d(TAG, "zoomToUserLocation: FAiled to get last location")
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


    private fun getSystemLocale(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Log.e("TAG","languageupp"+LocaleList.getDefault().get(0).getLanguage())

            return LocaleList.getDefault().get(0).getLanguage()
        } else {
            Log.e("TAG","language"+Locale.getDefault().getLanguage())
            return Locale.getDefault().getLanguage()
        }
    }


}

// Show this custom sheet using viewmodel on new bookings
//        binding.one.setOnClickListener {
//            val sheet = CustomSheet().build(requireContext()) {
//                style(SheetStyle.BOTTOM_SHEET)
//                title("New Booking")
//                cancelableOutside(false)
//                displayCloseButton(false)
//                displayHandle(true)
//                useCover(false)
//                onNegative("Decline")
//                onPositive("Accept")
//                onDismiss {
//                    Log.d(TAG, "onViewCreated: Dismiss")
//                }
//                onPositive {
//                    acceptBooking()
//                }
//                onNegative {
//                    declineBooking()
//                }
//                onClose {
//                    Log.d(TAG, "onViewCreated: Closed")
//                }
//                addOnCreateViewListener {
//                    this.binding.showBookingOnMap.setOnClickListener {
//                        (requireActivity() as MainActivity).supportActionBar?.let {
//                            when (it.isShowing) {
//                                true -> it.hide()
//                                false -> it.show()
//                            }
//                        }
//                    }
//                }
//            }
//            sheet.show()
//        }
//        CalendarSheet().show(requireContext()) { // Build and show
//            title("What's your date of birth?") // Set the title of the sheet
//            disableTimeline(TimeLine.PAST)
//            style(SheetStyle.DIALOG)
//            selectionMode(SelectionMode.DATE)
//            onPositive { dateStart, dateEnd ->
//                // Handle date or range
//                Log.d(TAG, "onViewCreated: $dateStart $dateEnd")
//            }
//        }