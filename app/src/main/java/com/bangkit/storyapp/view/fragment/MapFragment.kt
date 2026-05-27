package com.bangkit.storyapp.view.fragment

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import cn.pedant.SweetAlert.SweetAlertDialog
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.FragmentMapBinding
import com.bangkit.storyapp.model.Story
import com.bangkit.storyapp.viewmodel.MainViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val model: MainViewModel by activityViewModels()
    private lateinit var mMap: GoogleMap
    private val listMarker: MutableList<Marker> = mutableListOf()
    private val listStoryWithLocation: MutableList<Story> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        val jakarta = LatLng(-6.229728,106.6894303)
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jakarta, 5f))

        if(!model.storyList.isNullOrEmpty()){
            for (element in  model.storyList){
                val latLng = element.lat?.let { element.lon?.let { it1 -> LatLng(it, it1) } } ?: continue
                googleMap.addMarker (
                    MarkerOptions()
                        .position(latLng)
                        .title(element.name)
                        .snippet(element.description)
                )?.let {
                    listMarker.add(
                        it
                    )
                }
                listStoryWithLocation.add(element)
            }
        }
        else{
            val dialog = SweetAlertDialog(requireContext(), SweetAlertDialog.WARNING_TYPE)
            dialog.titleText = getString(R.string.str_no_story_has_location)
            dialog.contentText = getString(R.string.str_load_more_story_to_view_on_the_map)
            dialog.setCancelable(true)
            dialog.show()
        }
        googleMap.setOnInfoWindowClickListener { marker ->
            val index = listMarker.indexOf(marker)
            val data = listStoryWithLocation[index]
            val bundle = Bundle()
            bundle.putParcelable("STORY", data)
            findNavController().navigate(R.id.action_MapFragment_to_StoryDetailFragment, bundle)
            true
        }

        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMapToolbarEnabled = true
        googleMap.uiSettings.setAllGesturesEnabled(true)
        googleMap.setPadding(0,0,37, 500)
        requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission())
        { isGranted: Boolean ->
            if (isGranted) {
                getMyLocation()
            }
            else{
                Toast.makeText(
                    requireContext(),
                    getString(R.string.str_grant_location_permission_fail),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private fun getMyLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            mMap.isMyLocationEnabled = true
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}