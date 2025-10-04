/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.driverEditForm

import android.app.DatePickerDialog
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateFormat
import android.text.style.StyleSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import coil.load
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageView
import com.canhub.cropper.options
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.ViewModels.LoginViewModel
import com.pickurpage.emergencydriver.databinding.FragmentDriverEditFormBinding
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import convalida.ktx.convalida
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


class DriverEditFormFragment : Fragment() {

    private var _binding: FragmentDriverEditFormBinding? = null
    private val binding get() = _binding!!

    private var driver: Driver? = null
    private val viewModel: LoginViewModel by activityViewModels()

    private var profileImage: ImageForm? = null
    private var personalIdImage: ImageForm? = null
    private var drivingLicenseImage: ImageForm? = null
    private var vehicleImage: ImageForm? = null
    private var vehicleRegistrationImage: ImageForm? = null
    private var vehicleInsuranceImage: ImageForm? = null
    private var organsisationNameSelected : String ? =null
    private var subdomainNameSelected : String ? =null

    private lateinit var driverEditFormViewModel: DriverEditFormViewModel

    private val storage = FirebaseStorage.getInstance().reference
    //val listOrg: ArrayList<ArrayList<OrganizationModelAutoGenratedItem>> = ArrayList<ArrayList<OrganizationModelAutoGenratedItem>>()
    private val listOrg = arrayListOf<OrganizationModelAutoGenratedItem>()

    private fun uploadImage(uri: Uri, imageType: ImageType) {
        FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
            val fileName = imageType.name + uid
            val imageRef = storage.child("driver-images/$fileName")
            when (imageType) {
                ImageType.PROFILE -> binding.form.profileImage.progressBar.visibility = View.VISIBLE
                ImageType.PERSONAL_ID -> binding.form.personalIdImage.progressBar.visibility =
                    View.VISIBLE
                ImageType.DRIVING_LICENSE -> binding.form.drivingLicenseImage.progressBar.visibility =
                    View.VISIBLE
                ImageType.VEHICLE -> binding.form.vehicleImage.progressBar.visibility = View.VISIBLE
                ImageType.VEHICLE_REGISTRATION -> binding.form.vehicleRegistrationImage.progressBar.visibility =
                    View.VISIBLE
                ImageType.VEHICLE_INSURANCE -> binding.form.vehicleInsuranceImage.progressBar.visibility =
                    View.VISIBLE
            }
            imageRef.putFile(uri).continueWithTask {
                if (!it.isSuccessful) {
                    it.exception?.let {
                        throw it
                    }
                }
                imageRef.downloadUrl
            }.addOnCompleteListener {
                if (it.isSuccessful) {
                    when (imageType) {
                        ImageType.PROFILE -> {
                            profileImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.profileImage.progressBar.visibility = View.GONE
                        }
                        ImageType.PERSONAL_ID -> {
                            personalIdImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.personalIdImage.progressBar.visibility = View.GONE
                        }
                        ImageType.DRIVING_LICENSE -> {
                            drivingLicenseImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.drivingLicenseImage.progressBar.visibility = View.GONE
                        }
                        ImageType.VEHICLE -> {
                            vehicleImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.vehicleImage.progressBar.visibility = View.GONE
                        }
                        ImageType.VEHICLE_REGISTRATION -> {
                            vehicleRegistrationImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.vehicleRegistrationImage.progressBar.visibility =
                                View.GONE
                        }
                        ImageType.VEHICLE_INSURANCE -> {
                            vehicleInsuranceImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.vehicleInsuranceImage.progressBar.visibility = View.GONE
                        }
                    }
                } else {
                    Log.d(TAG, "uploadImage: FAILED")
                    Snackbar.make(this.requireView(), getString(R.string.upload_failed), Snackbar.LENGTH_LONG).show()
                    when (imageType) {
                        ImageType.PROFILE -> binding.form.profileImage.progressBar.visibility =
                            View.GONE
                        ImageType.PERSONAL_ID -> binding.form.personalIdImage.progressBar.visibility =
                            View.GONE
                        ImageType.DRIVING_LICENSE -> binding.form.drivingLicenseImage.progressBar.visibility =
                            View.GONE
                        ImageType.VEHICLE -> binding.form.vehicleImage.progressBar.visibility =
                            View.GONE
                        ImageType.VEHICLE_REGISTRATION -> binding.form.vehicleRegistrationImage.progressBar.visibility =
                            View.GONE
                        ImageType.VEHICLE_INSURANCE -> binding.form.vehicleInsuranceImage.progressBar.visibility =
                            View.GONE
                    }
                }
            }
        }
    }

    private val getProfileImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.PROFILE)
                binding.form.profileImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private val getPersonalIdImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.PERSONAL_ID)
                binding.form.personalIdImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private val getDrivingLicenseImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.DRIVING_LICENSE)
                binding.form.drivingLicenseImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private val getVehicleImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.VEHICLE)
                binding.form.vehicleImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private val getVehicleRegistrationImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.VEHICLE_REGISTRATION)
                binding.form.vehicleRegistrationImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private val getVehicleInsuranceImage =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                uploadImage(result.uriContent!!, ImageType.VEHICLE_INSURANCE)
                binding.form.vehicleInsuranceImage.imageView.setImageURI(result.uriContent!!)
            } else {
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentDriverEditFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefillForm()
        selectOrganisation()
        addValidationOnFields()
        initImageViews()
        addDateBindings()
        addImageBindings()
        binding.form.submitFormButton.text = resources.getString(R.string.update_details)

        val repository = Repository()
        val viewModelFactory = DriverEditFormViewModelFactory(repository)
        driverEditFormViewModel =
            ViewModelProvider(this, viewModelFactory).get(DriverEditFormViewModel::class.java)

        driverEditFormViewModel.onUpdateResult().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    binding.form.submitFormButton.isEnabled = true
                    Log.d(TAG, "onViewCreated: ${it.data?.verificationStatus}")
                    it.data?.let { driver ->
                        findNavController().navigate(R.id.action_driverEditFormFragment_to_verifyingStatusFragment)
                    }
                    Snackbar.make(
                        requireView(),
                        resources.getString(R.string.details_updated_snackbar_message),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                Status.LOADING -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.form.submitFormButton.isEnabled = false
                }
                Status.ERROR -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    binding.form.submitFormButton.isEnabled = true
                    Log.e("TAG","error_submit="+it.status +"=="+it.message)
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_INDEFINITE
                    ).show()
                }
            }
        }

        val vehicleTypes = resources.getStringArray(R.array.vehicle_type)
        val arrayAdapter =
            ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, vehicleTypes)
        binding.form.vehicleType.setAdapter(arrayAdapter)
        Log.d(TAG, "onViewCreated: ${binding.form.vehicleType.text}")

        val spannableString = SpannableString(binding.form.readPrivacyPolicy.text)
        val boldSpan = StyleSpan(Typeface.BOLD)
        spannableString.setSpan(boldSpan, 41, 52, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.form.readPrivacyPolicy.text = spannableString
        binding.form.readPrivacyPolicy.setOnClickListener {
         //   findNavController().navigate(R.id.action_nav_auth_to_to_auth_fragmentt)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initImageViews() {
        binding.form.profileImage.textView.text = resources.getText(R.string.profile_image)
        binding.form.personalIdImage.textView.text = resources.getText(R.string.personal_id)
        binding.form.drivingLicenseImage.textView.text = resources.getText(R.string.driving_license)
        binding.form.vehicleImage.textView.text = resources.getText(R.string.vehicle_image)
        binding.form.vehicleRegistrationImage.textView.text =
            resources.getText(R.string.vehicle_registration)
        binding.form.vehicleInsuranceImage.textView.text =
            resources.getText(R.string.vehicle_insurance)
    }

    private fun prefillForm() {
        viewModel.driver.observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { driver ->
                        binding.form.fullName.editText?.setText(driver.fullName)
//                        binding.form.postalAddress.editText?.setText(driver.postalAddress)
                        binding.form.personalId.editText?.setText(driver.personalId)
                        binding.form.street.editText?.setText(driver.postalAddress?.street)
                        binding.form.houseNumber.editText?.setText(driver.postalAddress?.houseNumber)
                        binding.form.neighborhood.editText?.setText(driver.postalAddress?.neighbourhood)
                        binding.form.city.editText?.setText(driver.postalAddress?.city)
                        binding.form.postalCode.editText?.setText(driver.postalAddress?.postalCode)
                        binding.form.country.editText?.setText(driver.postalAddress?.country)
                        binding.form.drivingLicenseNumber.editText?.setText(driver.drivingLicenseNumber)
                        binding.form.emailAddressOptional.editText?.setText(driver.email)
                        Log.e("driverEmail",driver.email.toString())
                        binding.form.phoneNumberOptional.editText?.setText(driver.additionalPhoneNumber)
                        binding.form.premiumAdvertisisngText.editText?.setText(driver.premiumAdText)
//                        binding.form.orgnisationOptional.editText?.setText(driver.organization)
                        binding.form.drivingLicenseValidUntil.editText?.setText(
                            getStringfromDate(driver.drivingLicenseValidUntil)
//                            DateFormat.getMediumDateFormat(
//                                context
//                            ).format(driver.drivingLicenseValidUntil?.time)
                        )
                        binding.form.creditCardCheckbox.isChecked = driver.acceptCreditCard == true
                        binding.form.passengerCapacity.text =
                            driver.vehicle?.passengerCapacity.toString()
                        binding.form.passengerCapacitySeekBar.progress =
                            driver.vehicle?.passengerCapacity!!

                        val type = driver.vehicle?.type
                        binding.form.vehicleType.setText(type, true)
                        val vehicleTypes = resources.getStringArray(R.array.vehicle_type)
                        val arrayAdapter =
                            ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, vehicleTypes)
                        binding.form.vehicleType.setAdapter(arrayAdapter)
                      //  -------------organisation-----------------
                        binding.form.orgaizationType.setText(driver.organizationName, true)
                        var organisationTypes = resources.getStringArray(R.array.organisation_type)
//                        val arrayAdapterOrganization =
//                            ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, organisationTypes)
//                        binding.form.orgaizationType.setAdapter(arrayAdapterOrganization)

                        driverEditFormViewModel.getOrganization().observe(viewLifecycleOwner) {
                            Log.e("TAG","organization-----111"+it.status+"==="+it.data.toString())
                            when (it.status) {
                                Status.SUCCESS -> {
                                    it.data?.let { organ ->
                                        val list: ArrayList<String> = ArrayList<String>()
                                        listOrg.addAll(organ)
                                        val linkedMonitors = organ.forEach{
                                            list.add(it.linked_monitor)
                                        }

                                        val arrayAdapterOrganization = ArrayAdapter(
                                            requireContext(),
                                            R.layout.vehicle_type_dropdown_item,
                                            list
                                        )
                                        binding.form.orgaizationType.setAdapter(arrayAdapterOrganization)
                                    }

                                }

                                else -> {}
                            }
                        }

                        binding.form.vehicleBrand.editText?.setText(driver.vehicle?.brand)
                        binding.form.vehicleYear.editText?.setText(driver.vehicle?.year.toString())

//                        when(driver.gender) {
//                            DriverGender.MALE -> binding.form.radioButtonMale.isChecked = true
//                            DriverGender.FEMALE -> binding.form.radioButtonFemale.isChecked = true
//                        }

                        binding.form.radioButtonMale.isChecked = driver.gender == DriverGender.MALE
                        binding.form.radioButtonFemale.isChecked = driver.gender == DriverGender.FEMALE

//                        when(driver.speaksEnglish) {
//                            true -> binding.form.radioButtonEnglishYes.isChecked = true
//                            false -> binding.form.radioButtonEnglishNo.isChecked = true
//                        }

                        binding.form.radioButtonEnglishYes.isChecked = driver.speaksEnglish == true
                        binding.form.radioButtonEnglishNo.isChecked = driver.speaksEnglish == false

                        binding.form.vehicleRegistrationNumber.editText?.setText(driver.vehicle?.registrationNumber)
                        binding.form.vehicleRegistrationValidUntil.editText?.setText(
                            getStringfromDate(driver.vehicle?.registrationValidUntil)
//                            DateFormat.getMediumDateFormat(
//                                context
//                            ).format(driver.vehicle?.registrationValidUntil?.time)
                        )
                        binding.form.insuranceValidUntil.editText?.setText(
                            getStringfromDate(driver.vehicle?.insuranceValidUntil)
//                            DateFormat.getMediumDateFormat(context)
//                                .format(driver.vehicle?.insuranceValidUntil?.time)
                        )
                        binding.form.profileImage.imageView.load(driver.images?.profile?.url)
                        binding.form.personalIdImage.imageView.load(driver.images?.personalId?.url)
                        binding.form.drivingLicenseImage.imageView.load(driver.images?.drivingLicense?.url)
                        binding.form.vehicleImage.imageView.load(driver.vehicle?.images?.vehicle?.url)
                        binding.form.vehicleRegistrationImage.imageView.load(driver.vehicle?.images?.registration?.url)
                        binding.form.vehicleInsuranceImage.imageView.load(driver.vehicle?.images?.insurance?.url)

                        if(driver.images?.profile?.name != null && driver.images?.profile?.url !=null)
                        profileImage =
                            ImageForm(driver.images?.profile?.name!!, driver.images?.profile?.url!!)
                        if(driver.images?.personalId?.name != null && driver.images?.personalId?.url !=null)

                        personalIdImage = ImageForm(
                            driver.images?.personalId?.name!!,
                            driver.images?.personalId?.url!!
                        )
                        if(driver.images?.drivingLicense?.name != null && driver.images?.drivingLicense?.url !=null)

                        drivingLicenseImage = ImageForm(
                            driver.images?.drivingLicense?.name!!,
                            driver.images?.drivingLicense?.url!!
                        )
                        if(driver.vehicle?.images?.vehicle?.name != null && driver.vehicle?.images?.vehicle?.url !=null)

                        vehicleImage = ImageForm(
                            driver.vehicle?.images?.vehicle?.name!!,
                            driver.vehicle?.images?.vehicle?.url!!
                        )
                        if(driver.vehicle?.images?.insurance?.name != null && driver.vehicle?.images?.insurance?.url !=null)
                        vehicleInsuranceImage = ImageForm(
                            driver.vehicle?.images?.insurance?.name!!,
                            driver.vehicle?.images?.insurance?.url!!
                        )
                        if(driver.vehicle?.images?.registration?.name != null && driver.vehicle?.images?.registration?.url !=null)
                        vehicleRegistrationImage = ImageForm(
                            driver.vehicle?.images?.registration?.name!!,
                            driver.vehicle?.images?.registration?.url!!
                        )


                        Log.d(TAG, "prefillForm: ${driver.images?.profile?.url}")
                    }
                }

                Status.ERROR -> {

                }
                Status.LOADING -> {

                }
            }
        }
    }

    private fun selectOrganisation(){

        Log.e("TAG","organization----selectAreaNameStringunmmmm"+binding.form.orgaizationType.text.toString().toString() )
        binding.form.orgnisationOptional.setOnClickListener {
            val linkedMonitorss = listOrg.forEach {
                    if (binding.form.orgaizationType.text.toString() == it.linked_monitor) {
                        organsisationNameSelected = it._id
                        subdomainNameSelected = it.linked_monitor

                        Log.e(
                            "TAG",
                            "organization----selectAreaNameStringunder" + it.linked_monitor + "==" + it._id
                        )

                    }
            }
        }
//        binding.form.orgaizationType.setOnClickListener {
//            binding.form.orgaizationType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
//                override fun onNothingSelected(parent: AdapterView<*>?) {
//
//                }
//                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
//                    val item = parent!!.getItemAtPosition(position)
//                    val selectAreaNameString = item.toString();
//                    Log.e("TAG","organization----selectAreaNameString"+selectAreaNameString)
//                    val linkedMonitorss = listOrg.forEach{
//                        it.forEach {
//                            if(selectAreaNameString == it.linked_monitor){
//                                organsisationNameSelected = it._id
//                                Log.e("TAG","organization----selectAreaNameStringunder"+it.linked_monitor +"=="+it._id)
//
//                            }
//                        }
//                    }
//                }
//
//            }
//
//        }
    }

    private fun addDateBindings() {
        val calender = Calendar.getInstance()
        val year = calender.get(Calendar.YEAR)
        val month = calender.get(Calendar.MONTH)
        val day = calender.get(Calendar.DAY_OF_MONTH)

        // Build constraints.
        val constraints =
            CalendarConstraints.Builder()
                .setStart(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

//        binding.form.drivingLicenseValidUntil.editText!!.setOnClickListener {
//            it as TextInputEditText
//            val picker = MaterialDatePicker.Builder.datePicker()
//                .setTitleText("Select date")
//                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
//                .setCalendarConstraints(constraints)
//                .build()
//
//            picker.show(this.parentFragmentManager, "123")
//            picker.addOnPositiveButtonClickListener { timeInMillis ->
//                Log.d(TAG, "addDateBindings: $timeInMillis")
//                val calender = Calendar.getInstance()
//                calender.timeInMillis = timeInMillis
//                it.setText(getStringDate(calender.get(Calendar.YEAR), calender.get(Calendar.MONTH), calender.get(Calendar.DAY_OF_MONTH)))
//            }
//        }

        binding.form.drivingLicenseValidUntil.editText!!.setOnClickListener {
            it as TextInputEditText
            DatePickerDialog(
                it.context,
                { _, year, month, dayOfMonth ->
                    it.setText(getStringDate(year, month, dayOfMonth))
                },
                year, month, day
            ).show()
        }
        binding.form.vehicleRegistrationValidUntil.editText!!.setOnClickListener {
            it as TextInputEditText
            DatePickerDialog(
                it.context,
                { _, year, month, dayOfMonth ->
                    it.setText(getStringDate(year, month, dayOfMonth))
                },
                year, month, day
            ).show()
        }
        binding.form.insuranceValidUntil.editText!!.setOnClickListener {
            it as TextInputEditText
            DatePickerDialog(
                it.context,
                { _, year, month, dayOfMonth ->
                    it.setText(getStringDate(year, month, dayOfMonth))
                },
                year, month, day
            ).show()
        }

        //Seekbar update textview
        binding.form.passengerCapacity.text =
            binding.form.passengerCapacitySeekBar.progress.toString()
        binding.form.passengerCapacitySeekBar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seek: SeekBar,
                progress: Int, fromUser: Boolean
            ) {
                Log.d(TAG, "onProgressChanged: $progress")
                binding.form.passengerCapacity.text = progress.toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })
    }

    private fun addImageBindings() {
        binding.form.profileImage.uploadButton.setOnClickListener {
            getProfileImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }
        binding.form.personalIdImage.uploadButton.setOnClickListener {
            getPersonalIdImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }
        binding.form.drivingLicenseImage.uploadButton.setOnClickListener {
            getDrivingLicenseImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }
        binding.form.vehicleImage.uploadButton.setOnClickListener {
            getVehicleImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }
        binding.form.vehicleRegistrationImage.uploadButton.setOnClickListener {
            getVehicleRegistrationImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }
        binding.form.vehicleInsuranceImage.uploadButton.setOnClickListener {
            getVehicleInsuranceImage.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setImageSource(true, true)
                }
            )
        }

    }

    private fun addValidationOnFields() {
        val errorMessage = "Required"
        convalida {
            field(binding.form.fullName.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.street.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.houseNumber.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
//            field(binding.form.postalCode.editText!!) {
//                isRequired(errorMessage = errorMessage, autoDismiss = true)
//            }
            field(binding.form.city.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.country.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.neighborhood.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.personalId.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.drivingLicenseNumber.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.drivingLicenseValidUntil.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.vehicleRegistrationNumber.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.vehicleRegistrationValidUntil.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.insuranceValidUntil.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.vehicleYear.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.vehicleBrand.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            field(binding.form.emailAddressOptional.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }
            validateOn(binding.form.submitFormButton) {
                onSuccess { onValidationSuccess() }
                onError { onValidationError() }
            }
//                clearValidationsOn(clearButton)
        }

    }

    private fun onValidationError() {
        /* Some field is invalid */
        Log.d(TAG, "onValidationError: ${binding.form.creditCardCheckbox.isChecked}")
//        Toast.makeText(context, "Please fix up the errors.", Toast.LENGTH_LONG).show()
        Snackbar.make(binding.root, getString(R.string.please_fix_up_the_errors), Snackbar.LENGTH_SHORT).show()
    }

    private fun handleEnableDisableSubmitButton(showLoading: Boolean) {
        val shouldEnable =
            !(profileImage == null || personalIdImage == null || drivingLicenseImage == null || vehicleImage == null || vehicleRegistrationImage == null || vehicleInsuranceImage == null)
        binding.form.submitFormButton.isEnabled = shouldEnable
        if (showLoading) {
            binding.form.submitFormButton.text = resources.getString(R.string.uploading_images)
        } else {
            binding.form.submitFormButton.text = resources.getString(R.string.submit_details)
        }
        if (shouldEnable) {
            binding.form.submitFormButton.text = resources.getString(R.string.submit_details)
        }
    }

    private fun onValidationSuccess() {
        /* All Text fields are valid */

        /* Validation images */
        // || vehicleRegistrationImage == null
//        if (profileImage == null || personalIdImage == null || drivingLicenseImage == null || vehicleImage == null || vehicleInsuranceImage == null) {
//            Toast.makeText(context, "Please upload every image.", Toast.LENGTH_LONG).show()
//            return
//        }

        var gender = DriverGender.MALE

        when (binding.form.genderRadioGroup.checkedRadioButtonId) {
            R.id.radio_button_male -> gender = DriverGender.MALE
            R.id.radio_button_female -> gender = DriverGender.FEMALE
        }
        Log.d(TAG, "onValidationSuccess: ${binding.form.genderRadioGroup.checkedRadioButtonId} ${R.id.radio_button_male} $gender")

        var speaksEnglish = true
        when (binding.form.speakEnglishRadioGroup.checkedRadioButtonId) {
            R.id.radio_button_english_yes -> speaksEnglish = true
            R.id.radio_button_english_no -> speaksEnglish = false
        }
        val linkedMonitorss = listOrg.forEach {
            if (binding.form.orgaizationType.text.toString() == it.linked_monitor) {
                organsisationNameSelected = it._id
                subdomainNameSelected = it.linked_monitor

                Log.e(
                    "TAG",
                    "organization----selectunderformmm" + it.linked_monitor + "==" + it._id
                )

            }
        }
        // Try submitting the form
        val vehicleForm = VehicleForm(
            brand = binding.form.vehicleBrand.editText?.text.toString(),
            year = binding.form.vehicleYear.editText?.text.toString().toInt(),
            type = binding.form.vehicleType.text.toString(),
            passengerCapacity = binding.form.passengerCapacitySeekBar.progress,
            registrationNumber = binding.form.vehicleRegistrationNumber.editText?.text.toString(),
            registrationValidUntil = binding.form.vehicleRegistrationValidUntil.editText?.text.toString(),
            insuranceValidUntil = binding.form.insuranceValidUntil.editText?.text.toString(),
            images = VehicleImagesForm(
                vehicleImage,
                vehicleRegistrationImage,
                vehicleInsuranceImage
            )
        )
        val postalAddressForm = PostalAddressForm(
            street = binding.form.street.editText?.text.toString(),
            houseNumber = binding.form.houseNumber.editText?.text.toString(),
            neighbourhood = binding.form.neighborhood.editText?.text.toString(),
            city = binding.form.city.editText?.text.toString(),
            postalCode = binding.form.postalCode.editText?.text.toString(),
            country = binding.form.country.editText?.text.toString(),
        )
        val driverForm = DriverForm(
            fullName = binding.form.fullName.editText?.text.toString(),
            gender = gender,
            speaksEnglish = speaksEnglish,
            postalAddress = postalAddressForm,
            personalId = binding.form.personalId.editText?.text.toString(),
            drivingLicenseNumber = binding.form.drivingLicenseNumber.editText?.text.toString(),
            drivingLicenseValidUntil = binding.form.drivingLicenseValidUntil.editText?.text.toString(),
            email = binding.form.emailAddressOptional.editText?.text.toString(),
            additionalPhoneNumber = binding.form.phoneNumberOptional.editText?.text.toString(),
            premiumAdText = binding.form.premiumAdvertisisngText.editText?.text.toString(),
            organization = organsisationNameSelected.toString(),
            organizationName = subdomainNameSelected.toString(),
            acceptCreditCard = true,
            vehicle = vehicleForm,
            images = DriverImagesForm(profileImage, personalIdImage, drivingLicenseImage)
        )
        submitForm(driverForm)
    }

    private fun submitForm(driverForm: DriverForm) {
        // Send to API
        driverEditFormViewModel.updateDriver(driverForm)

    }
    private fun getOrganization(){
        driverEditFormViewModel.getOrganization().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {

                }

                else -> {}
            }
        }
}

    private fun getStringDate(year: Int, month: Int, dayOfMonth: Int): String {
        val mCalender = Calendar.getInstance()
        mCalender.set(year, month, dayOfMonth)
        val dateString = DateFormat.getMediumDateFormat(context).format(mCalender.time)
        Log.d(TAG, "getStringDate: $dateString")

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
        val sdfDateString = sdf.format(mCalender.time)

        return sdfDateString

//        val mCalender = Calendar.getInstance()
//        mCalender.set(year, month, dayOfMonth)
//        val dateString = DateFormat.getMediumDateFormat(context).format(mCalender.time)
//        return dateString
    }

    private  fun getStringfromDate(date: Date?): String {
        if (date == null) {
            return ""
        }
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
        val sdfDateString = sdf.format(date.time)
        return sdfDateString
    }

    companion object {
        private const val TAG = "DriverEditFormFragment"
    }


}