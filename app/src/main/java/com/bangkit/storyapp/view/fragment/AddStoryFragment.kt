package com.bangkit.storyapp.view.fragment

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import cn.pedant.SweetAlert.SweetAlertDialog
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.FragmentAddStoryBinding
import com.bangkit.storyapp.utils.State
import com.bangkit.storyapp.utils.createCustomTempFile
import com.bangkit.storyapp.utils.isNetworkAvailable
import com.bangkit.storyapp.utils.uriToFile
import com.bangkit.storyapp.viewmodel.MainViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File

class AddStoryFragment : Fragment() {
    private var _binding: FragmentAddStoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var currentPhotoPath: String
    private var imageFile: File? = null
    private val Fragment.packageManager get() = activity?.packageManager

    private val model: MainViewModel by activityViewModels()
    private lateinit var userToken: String
    private lateinit var message: String

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude: Double? = null
    private var longitude: Double? = null

    private val LOCATION_PERMISSION_REQ_CODE = 1000

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddStoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("ResourceType")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        model.getUserToken().observe(viewLifecycleOwner){ userToken ->
            if(userToken != ""){
                this.userToken = userToken
            }
        }

        val loadingDialog = SweetAlertDialog(requireContext(), SweetAlertDialog.PROGRESS_TYPE)
        loadingDialog.progressHelper.barColor = Color.parseColor(resources.getString(R.color.secondaryColor))
        loadingDialog.titleText = getString(R.string.str_uploading_story)
        loadingDialog.contentText = ""
        loadingDialog.setCancelable(false)

        model.message.observe(viewLifecycleOwner){
            message = it
        }

        model.state.observe(viewLifecycleOwner){ state ->
            if(state == State.Success.Value){
                if (loadingDialog.isShowing) loadingDialog.dismiss()
                Toast.makeText(requireContext(), getString(R.string.str_story_has_been_uploaded), Toast.LENGTH_LONG).show()
                findNavController().navigateUp()
            }
            else{
                when(state){
                    State.Loading.Value -> {
                        loadingDialog.show()
                    }
                    State.Error.Value -> {
                        if (loadingDialog.isShowing) loadingDialog.dismiss()
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        binding.cardStoryPicture.setOnClickListener {
            val dialog = activity?.let { it1 -> BottomSheetDialog(it1) }
            val modal = layoutInflater.inflate(R.layout.modal_image_source, null)

            val btnFromCamera = modal.findViewById<Button>(R.id.btnFromCamera)
            val btnFromGallery = modal.findViewById<Button>(R.id.btnFromGallery)
            if(dialog != null){
                btnFromCamera.setOnClickListener {
                    startTakePhoto()
                    dialog.cancel()
                }

                btnFromGallery.setOnClickListener {
                    startGallery()
                    dialog.cancel()
                }

                dialog.setCancelable(true)
                dialog.setContentView(modal)
                dialog.show()
            }
        }

        binding.btnCancel.setOnClickListener{
            findNavController().navigateUp()
        }

        binding.btnAddLocation.setOnClickListener {
            getLocationHandler()
        }

        binding.fabUploadStory.setOnClickListener {
            if(validate()){
                if(latitude != null && longitude != null) binding.inputStoryDesc.editText?.text.toString()
                    .let { desc -> model.uploadStory(imageFile!!, desc, latitude, longitude) }
                else binding.inputStoryDesc.editText?.text.toString()
                    .let { desc -> model.uploadStory(imageFile!!, desc, null, null) }
            }
        }
    }

    private fun startGallery() {
        val intent = Intent()
        intent.action = Intent.ACTION_GET_CONTENT
        intent.type = "image/*"
        val chooser = Intent.createChooser(intent, getString(R.string.str_choose_a_picture))
        launcherIntentGallery.launch(chooser)
    }

    private fun startTakePhoto() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        packageManager?.let { intent.resolveActivity(it) }

        createCustomTempFile(requireContext()).also {
            val photoURI: Uri = FileProvider.getUriForFile(
                requireContext(),
                "com.bangkit.storyapp",
                it
            )
            currentPhotoPath = it.absolutePath
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            launcherIntentCamera.launch(intent)
        }
    }

    private val launcherIntentCamera = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == AppCompatActivity.RESULT_OK) {
            val myFile = File(currentPhotoPath)
            imageFile = myFile

            val result = BitmapFactory.decodeFile(imageFile?.path)
            binding.imgStoryPicture.setImageBitmap(result)
        }
    }

    private val launcherIntentGallery = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == AppCompatActivity.RESULT_OK) {
            val selectedImg: Uri = result.data?.data as Uri
            val myFile = uriToFile(selectedImg, requireContext())
            imageFile = myFile
            binding.imgStoryPicture.setImageURI(selectedImg)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @SuppressLint("RestrictedApi")
    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.setShowHideAnimationEnabled(false)
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
    }

    @SuppressLint("RestrictedApi")
    override fun onStop() {
        super.onStop()
        (requireActivity() as AppCompatActivity).supportActionBar?.setShowHideAnimationEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
    }

    private fun validate(): Boolean {
        if(binding.inputStoryDesc.editText?.text.toString().isEmpty() && imageFile == null) {
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = getString(R.string.str_fill_form)
            pDialog.show()
            return false
        }
        if(imageFile == null) {
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = getString(R.string.str_select_your_story_picture_first)
            pDialog.show()
            return false
        }
        if(binding.inputStoryDesc.editText?.text.toString().isEmpty()) {
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = getString(R.string.str_write_your_story_description_first)
            pDialog.show()
            return false
        }
        if(!isNetworkAvailable(context)){
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.WARNING_TYPE)
            pDialog.titleText = getString(R.string.str_oops)
            pDialog.contentText = getString(R.string.str_no_network_available)
            pDialog.show()
            return false
        }
        return true
    }

    private fun getLocationHandler() {
        if(latitude == null && longitude == null){
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQ_CODE)
                return
            }
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                latitude = location.latitude
                longitude = location.longitude
                binding.btnAddLocation.text = getString(R.string.str_remove_location)
            }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), getString(R.string.str_failed_to_get_location), Toast.LENGTH_SHORT).show()
                }
        }
        else{
            latitude = null
            longitude = null
            binding.btnAddLocation.text = getString(R.string.str_add_location)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            LOCATION_PERMISSION_REQ_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) getLocationHandler()
                else {
                    Toast.makeText(requireContext(), getString(R.string.str_grant_location_permission_fail), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}