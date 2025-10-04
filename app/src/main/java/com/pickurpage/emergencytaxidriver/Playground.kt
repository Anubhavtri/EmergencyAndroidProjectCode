/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.lifecycleScope
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageView
import com.canhub.cropper.options
import com.google.firebase.storage.FirebaseStorage
import com.pickurpage.emergencydriver.databinding.FragmentPlaygroundBinding
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.*
import kotlin.random.Random

class Playground : Fragment() {

    private var _binding: FragmentPlaygroundBinding? = null
    private val binding get() = _binding!!

//    private val uuid get() = UUID.randomUUID().toString()

    private val uuid: String get() {
        return  UUID.randomUUID().toString()
    }

    private var personalImageName = UUID.randomUUID().toString()

    private val cropImageContract =
        registerForActivityResult(CropImageContract()) { result: CropImageView.CropResult ->
            if (result.isSuccessful) {
                Log.d(TAG, "Thread name: ${Thread.currentThread().name}")
                uploadImage(result.uriContent!!, "my-image")
                binding.photoView.setImageURI(result.uriContent!!)
                // use the returned uri
//            val uriFilePath = result.getUriFilePath(requireContext()) // optional usage
//            val bitmap = BitmapFactory.decodeFile(uriFilePath)
//            Log.d(TAG, ": ${result.bitmap}")
//            binding.photoView.setImageBitmap(bitmap)
//            uploadImage(bitmap, "my-image-name-1")
            } else {
                // an error occurred
                val exception = result.error
                Log.d(TAG, ": ${result.error?.localizedMessage}")
            }
        }

    private fun uploadImage(uri: Uri, name: String) {

        Log.d(TAG, "Thread name UPload image func: ${Thread.currentThread().name}")
        val storage = FirebaseStorage.getInstance().reference
//        val imagesFolderRef = storage.child("images")
//        val imageRef = imagesFolderRef.child(name)
//        val baos = ByteArrayOutputStream()
//        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos)
//        val data = baos.toByteArray()

        val name = UUID.randomUUID().toString()
        val imageRef = storage.child("driver-images/$name")
        imageRef.putFile(uri).addOnProgressListener {
            val progress = (it.bytesTransferred / it.totalByteCount) * 100
            Log.d(TAG, "uploadImage: Progress: $progress")
        }.continueWithTask {
            if (!it.isSuccessful) {
                it.exception?.let {
                    throw it
                }
            }
            imageRef.downloadUrl
        }.addOnCompleteListener {
            if (it.isSuccessful) {
                Log.d(TAG, "uploadImage: ${it}")
                Log.d(TAG, "uploadImage: ${it.result}")
            } else {
                Log.d(TAG, "uploadImage: FAILED")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPlaygroundBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        Log.d(TAG, "onViewCreated: $uuid")
        Log.d(TAG, "onViewCreated: $uuid")
        Log.d(TAG, "onViewCreated: $uuid")
        Log.d(TAG, "onViewCreated: $uuid")

        binding.button2.setOnClickListener {
            cropImageContract.launch(
                options {
                    setGuidelines(CropImageView.Guidelines.ON)
                    setAspectRatio(16, 10)
                    setImageSource(true, true)
                }
            )
        }
    }

    companion object {
        private const val TAG = "Playground"
    }
}