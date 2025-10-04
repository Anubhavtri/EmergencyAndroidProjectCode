/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.ui.driverForm

import android.app.DatePickerDialog
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateFormat
import android.text.style.StyleSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageView
import com.canhub.cropper.options
import com.firebase.ui.auth.AuthUI
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.pickurpage.emergencydriver.R
import com.pickurpage.emergencydriver.databinding.FragmentDriverFormBinding
import com.pickurpage.emergencydriver.models.*
import com.pickurpage.emergencydriver.repository.Repository
import com.pickurpage.emergencydriver.ui.driverEditForm.DriverEditFormViewModel
import com.pickurpage.emergencydriver.ui.driverEditForm.DriverEditFormViewModelFactory
import com.pickurpage.emergencytaxidriver.models.OrganizationModelAutoGenratedItem
import convalida.ktx.convalida
import java.text.SimpleDateFormat
import java.util.*


class DriverFormFragment : Fragment() {

    companion object {
        private const val TAG = "DriverFormFragment"
    }

    private var _binding: FragmentDriverFormBinding? = null
    private val binding get() = _binding!!

    private var profileImage: ImageForm? = null
    private var personalIdImage: ImageForm? = null
    private var drivingLicenseImage: ImageForm? = null
    private var vehicleImage: ImageForm? = null
    private var vehicleRegistrationImage: ImageForm? = null
    private var vehicleInsuranceImage: ImageForm? = null
    private val listOrg = arrayListOf<OrganizationModelAutoGenratedItem>()

    private lateinit var driverFormViewModel: DriverFormViewModel
    private var organsisationNameSelected : String ? =null
    private var subdomainNameSelected : String ? =null

    private val storage = FirebaseStorage.getInstance().reference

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
                            vehicleRegistrationImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.vehicleImage.progressBar.visibility = View.GONE
                        }
//                        ImageType.VEHICLE_REGISTRATION -> {
//                            vehicleRegistrationImage =
//                                ImageForm(fileName, it.result.toString())
//                            binding.form.vehicleRegistrationImage.progressBar.visibility =
//                                View.GONE
//                        }
                        ImageType.VEHICLE_INSURANCE -> {
                            vehicleInsuranceImage =
                                ImageForm(fileName, it.result.toString())
                            binding.form.vehicleInsuranceImage.progressBar.visibility = View.GONE
                        }

                        else -> {

                        }
                    }
                } else {
                    Log.d(TAG, "uploadImage: FAILED")
                    Snackbar.make(
                        this.requireView(),
                        getString(R.string.upload_failed),
                        Snackbar.LENGTH_LONG
                    ).show()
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
        _binding = FragmentDriverFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        addValidationOnFields()
        addDateBindings()
        addImageBindings()
        initImageViewNames()
        val repository = Repository()
        val viewModelFactory = DriverFormViewModelFactory(repository)
        driverFormViewModel =
            ViewModelProvider(this, viewModelFactory).get(DriverFormViewModel::class.java)
        val vehicleTypes = resources.getStringArray(R.array.vehicle_type)
//        val organisationTypes = resources.getStringArray(R.array.organisation_type)
        val arrayAdapter =
            ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, vehicleTypes)
//        val arrayAdapterOrganization =
//            ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, organisationTypes)
        binding.form.vehicleType.setAdapter(arrayAdapter)
//        binding.form.orgaizationType.setAdapter(arrayAdapterOrganization)
        Log.d(TAG, "onViewCreated: ${binding.form.vehicleType.text}")
        Log.e("TAG","organization-----")
//        driverFormViewModel.getOrganization().observe(viewLifecycleOwner) {
//            Log.e("TAG","organization-----111"+it.status+"==="+it.data.toString())
//            when (it.status) {
//                Status.SUCCESS -> {
//                    Log.e("TAG","Organization"+it.data.toString())
//                    val arrayAdapterOrganization =
//                        ArrayAdapter(requireContext(), R.layout.vehicle_type_dropdown_item, it.data!!.toArray())
//                    binding.form.orgaizationType.setAdapter(arrayAdapterOrganization)
//                }
//            }
//        }
        driverFormViewModel.getOrganization().observe(viewLifecycleOwner) {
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

        driverFormViewModel.onRegisterResult().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    binding.form.submitFormButton.isEnabled = true
                    it.data?.let { driver ->
                        findNavController().navigate(R.id.action_driverFormFragment_to_driverFormSubmitStatus2)
                    }
                }
                Status.LOADING -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.form.submitFormButton.isEnabled = false
                }
                Status.ERROR -> {
                    binding.progressBar.visibility = View.INVISIBLE
                    binding.form.submitFormButton.isEnabled = true
                    Snackbar.make(
                        this.requireView(),
                        "${it.status} | ${it.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.phoneNumberTextview.visibility = View.GONE
        binding.changeNumberButton.visibility = View.GONE
        FirebaseAuth.getInstance().currentUser?.let {
            it.phoneNumber?.let {
                binding.phoneNumberTextview.visibility = View.VISIBLE
                binding.changeNumberButton.visibility = View.VISIBLE
                binding.phoneNumberTextview.setText(it)
            }
        }
        binding.changeNumberButton.setOnClickListener {
            AuthUI.getInstance().signOut(this.requireContext()).addOnSuccessListener {
                findNavController().navigate(R.id.action_driverFormFragment_to_loginFragment)
            }
        }

        val spannableString = SpannableString(binding.form.readPrivacyPolicy.text)
        val boldSpan = StyleSpan(Typeface.BOLD)
        spannableString.setSpan(boldSpan, 41, 52, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.form.readPrivacyPolicy.text = spannableString
        binding.form.readPrivacyPolicy.setOnClickListener {
  //          findNavController().navigate(R.id.action_nav_auth_to_to_auth_fragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initImageViewNames() {
        binding.form.profileImage.textView.text = resources.getText(R.string.profile_image)
        binding.form.personalIdImage.textView.text = resources.getText(R.string.personal_id)
        binding.form.drivingLicenseImage.textView.text = resources.getText(R.string.driving_license)
        binding.form.vehicleImage.textView.text = resources.getText(R.string.vehicle_image)
        binding.form.vehicleRegistrationImage.textView.text =
            resources.getText(R.string.vehicle_registration)
        binding.form.vehicleInsuranceImage.textView.text =
            resources.getText(R.string.vehicle_insurance)
    }

    private fun addDateBindings() {
        val calender = Calendar.getInstance()
        val year = calender.get(Calendar.YEAR)
        val month = calender.get(Calendar.MONTH)
        val day = calender.get(Calendar.DAY_OF_MONTH)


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
            field(binding.form.orgnisationOptional.editText!!) {
                isRequired(errorMessage = errorMessage, autoDismiss = true)
            }

//            field(binding.form.phoneNumberOptional.editText!!) {
//                isRequired(errorMessage = errorMessage, autoDismiss = true)
//            }
//            field(binding.form.premiumAdvertisisngText.editText!!) {
//                isRequired(errorMessage = errorMessage, autoDismiss = true)
//            }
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
        Snackbar.make(
            binding.root,
            getString(R.string.please_fix_up_the_errors),
            Snackbar.LENGTH_SHORT
        ).show()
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
//        if (profileImage == null || personalIdImage == null || drivingLicenseImage == null || vehicleImage == null  || vehicleInsuranceImage == null) {
//            Snackbar.make(requireView(), "Please upload every image.", Snackbar.LENGTH_LONG).show()
//            return
//        }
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
        var gender = DriverGender.MALE
        when (binding.form.genderRadioGroup.checkedRadioButtonId) {
            R.id.radio_button_male -> gender = DriverGender.MALE
            R.id.radio_button_female -> gender = DriverGender.FEMALE
        }

        var speaksEnglish = true
        when (binding.form.speakEnglishRadioGroup.checkedRadioButtonId) {
            R.id.radio_button_english_yes -> speaksEnglish = true
            R.id.radio_button_english_no -> speaksEnglish = false
        }

        var premiumText = Html.fromHtml(binding.form.premiumAdvertisisngText.editText?.text.toString())
        // Try submitting the form
//        val vehicleImage: ImageForm? = null
//        val vehicleRegistrationImage: ImageForm? = null
//        val vehicleInsuranceImage: ImageForm? = null
//        val profileImage: ImageForm? = null
//        val personalIdImage: ImageForm? = null
//        val drivingLicenseImage: ImageForm? = null
        Log.e("TAG","nulll--"+vehicleImage+"=="+vehicleRegistrationImage)
//        if(vehicleImage ==null || vehicleRegistrationImage==null ||vehicleInsuranceImage==null) {
//            Log.e("TAG","nulll--vehicle")
//            vehicleImage=null
//            vehicleRegistrationImage=null
//            vehicleInsuranceImage=null
//            Log.e("TAG","nulll--yyy"+vehicleImage+"=="+vehicleRegistrationImage)
//
//        }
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
            ),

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
//            organization = binding.form.orgnisationOptional.editText?.text.toString(),
            organization = organsisationNameSelected.toString(),
            organizationName = subdomainNameSelected.toString(),
            additionalPhoneNumber = binding.form.phoneNumberOptional.editText?.text.toString(),
            premiumAdText = binding.form.premiumAdvertisisngText.editText?.text.toString(),
            acceptCreditCard = true,
            vehicle = vehicleForm,
            images = DriverImagesForm(profileImage, personalIdImage, drivingLicenseImage)
        )
        submitForm(driverForm)
//        if(vehicleImage !=null || vehicleRegistrationImage!=null ||vehicleInsuranceImage!=null) {
//            val vehicleForm = VehicleForm(
//                brand = binding.form.vehicleBrand.editText?.text.toString(),
//                year = binding.form.vehicleYear.editText?.text.toString().toInt(),
//                type = binding.form.vehicleType.text.toString(),
//                passengerCapacity = binding.form.passengerCapacitySeekBar.progress,
//                registrationNumber = binding.form.vehicleRegistrationNumber.editText?.text.toString(),
//                registrationValidUntil = binding.form.vehicleRegistrationValidUntil.editText?.text.toString(),
//                insuranceValidUntil = binding.form.insuranceValidUntil.editText?.text.toString(),
//                images = VehicleImagesForm(
//                    vehicleImage!!,
//                    vehicleRegistrationImage!!,
//                    vehicleInsuranceImage!!
//                ),
//
//                )
//            val postalAddressForm = PostalAddressForm(
//                street = binding.form.street.editText?.text.toString(),
//                houseNumber = binding.form.houseNumber.editText?.text.toString(),
//                neighbourhood = binding.form.neighborhood.editText?.text.toString(),
//                city = binding.form.city.editText?.text.toString(),
//                postalCode = binding.form.postalCode.editText?.text.toString(),
//                country = binding.form.country.editText?.text.toString(),
//            )
//            val driverForm = DriverForm(
//                fullName = binding.form.fullName.editText?.text.toString(),
//                gender = gender,
//                speaksEnglish = speaksEnglish,
//                postalAddress = postalAddressForm,
//                personalId = binding.form.personalId.editText?.text.toString(),
//                drivingLicenseNumber = binding.form.drivingLicenseNumber.editText?.text.toString(),
//                drivingLicenseValidUntil = binding.form.drivingLicenseValidUntil.editText?.text.toString(),
//                email = binding.form.emailAddressOptional.editText?.text.toString(),
////            organization = binding.form.orgnisationOptional.editText?.text.toString(),
//                organization = binding.form.orgaizationType.text.toString(),
//                additionalPhoneNumber = binding.form.phoneNumberOptional.editText?.text.toString(),
//                premiumAdText = binding.form.premiumAdvertisisngText.editText?.text.toString(),
//                acceptCreditCard = true,
//                vehicle = vehicleForm,
//                images = DriverImagesForm(profileImage!!, personalIdImage!!, drivingLicenseImage!!)
//            )
//            submitForm(driverForm)
//
//        }else{
//
//            val vehicleForm = VehicleForm(
//                brand = binding.form.vehicleBrand.editText?.text.toString(),
//                year = binding.form.vehicleYear.editText?.text.toString().toInt(),
//                type = binding.form.vehicleType.text.toString(),
//                passengerCapacity = binding.form.passengerCapacitySeekBar.progress,
//                registrationNumber = binding.form.vehicleRegistrationNumber.editText?.text.toString(),
//                registrationValidUntil = binding.form.vehicleRegistrationValidUntil.editText?.text.toString(),
//                insuranceValidUntil = binding.form.insuranceValidUntil.editText?.text.toString(),
//                images = VehicleImagesForm(
//                    vehicleImage!!,
//                    vehicleRegistrationImage!!,
//                    vehicleInsuranceImage!!
//                ),
//
//                )
//            val postalAddressForm = PostalAddressForm(
//                street = binding.form.street.editText?.text.toString(),
//                houseNumber = binding.form.houseNumber.editText?.text.toString(),
//                neighbourhood = binding.form.neighborhood.editText?.text.toString(),
//                city = binding.form.city.editText?.text.toString(),
//                postalCode = binding.form.postalCode.editText?.text.toString(),
//                country = binding.form.country.editText?.text.toString(),
//            )
//            val driverForm = DriverForm(
//                fullName = binding.form.fullName.editText?.text.toString(),
//                gender = gender,
//                speaksEnglish = speaksEnglish,
//                postalAddress = postalAddressForm,
//                personalId = binding.form.personalId.editText?.text.toString(),
//                drivingLicenseNumber = binding.form.drivingLicenseNumber.editText?.text.toString(),
//                drivingLicenseValidUntil = binding.form.drivingLicenseValidUntil.editText?.text.toString(),
//                email = binding.form.emailAddressOptional.editText?.text.toString(),
////            organization = binding.form.orgnisationOptional.editText?.text.toString(),
//                organization = binding.form.orgaizationType.text.toString(),
//                additionalPhoneNumber = binding.form.phoneNumberOptional.editText?.text.toString(),
//                premiumAdText = binding.form.premiumAdvertisisngText.editText?.text.toString(),
//                acceptCreditCard = true,
//                vehicle = vehicleForm,
//                images = DriverImagesForm(profileImage!!, personalIdImage!!, drivingLicenseImage!!)
//            )
//            submitForm(driverForm)

//        }
    }

    private fun submitForm(driverForm: DriverForm) {
        // Send to API
        driverFormViewModel.registerDriver(driverForm)
//        Snackbar.make(requireView(), resources.getString(R.string.updating_details_message), Snackbar.LENGTH_LONG).show()
    }


    private fun getStringDate(year: Int, month: Int, dayOfMonth: Int): String {

        val mCalender = Calendar.getInstance()
        mCalender.set(year, month, dayOfMonth)
        val dateString = DateFormat.getMediumDateFormat(context).format(mCalender.time)

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
        val sdfDateString = sdf.format(mCalender.time)

        return sdfDateString

//        val mCalender = Calendar.getInstance()
//        mCalender.set(year, month, dayOfMonth)
//        val dateString = DateFormat.getMediumDateFormat(context).format(mCalender.time)
//        return dateString
    }
}


//    private fun openCamera() {
//        if (hasCameraPermission()) {
//            Toast.makeText(context, "Show camera", Toast.LENGTH_LONG).show()
//            takePicture()
//        } else {
//            requestCameraPermission()
//        }
//    }

//    private fun hasCameraPermission() =
//        EasyPermissions.hasPermissions(context, Manifest.permission.CAMERA)
//
//    private fun requestCameraPermission() {
//        EasyPermissions.requestPermissions(
//            this,
//            "This is rationale message",
//            REQUEST_CODE_PERMISSION_FOR_CAMERA,
//            Manifest.permission.CAMERA
//        )
//    }
//
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<out String>,
//        grantResults: IntArray
//    ) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
//    }
//
//    override fun onPermissionsDenied(requestCode: Int, perms: List<String>) {
//        Toast.makeText(context, "Permission denied", Toast.LENGTH_LONG).show()
//        if (EasyPermissions.permissionPermanentlyDenied(this, Manifest.permission.CAMERA)) {
//            SettingsDialog.Builder(requireActivity()).build().show()
//        } else {
//            requestCameraPermission()
//        }
//    }
//
//    override fun onPermissionsGranted(requestCode: Int, perms: List<String>) {
//        Toast.makeText(context, "Permission GRANTED", Toast.LENGTH_LONG).show()
//        openCamera()
//    }