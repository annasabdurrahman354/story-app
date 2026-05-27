package com.bangkit.storyapp.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.PopupMenu
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.MenuCompat.setGroupDividerEnabled
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import cn.pedant.SweetAlert.SweetAlertDialog
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.ActivityMainBinding
import com.bangkit.storyapp.utils.*
import com.bangkit.storyapp.view.fragment.HomeFragment
import com.bangkit.storyapp.view.fragment.HomeFragmentDirections
import com.bangkit.storyapp.view.fragment.MapFragment
import com.bangkit.storyapp.view.fragment.MapFragmentDirections
import com.bangkit.storyapp.viewmodel.MainViewModel
import com.bangkit.storyapp.viewmodel.MainViewModelFactory
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.yariksoffice.lingver.Lingver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app")

class MainActivity : AppCompatActivity() {
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var pref : AppPreferences
    private lateinit var mainViewModel: MainViewModel
    private lateinit var navController: NavController
    private lateinit var languageSetting: String
    private lateinit var userToken: String
    private lateinit var userName: String
    private var mapMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pref = AppPreferences.getInstance(dataStore)
        runBlocking {
            languageSetting = pref.getLanguageSetting().first()
            userToken = pref.getUserToken().first()
            userName = pref.getUserName().first()
        }

        when(languageSetting){
            Language.English.Value -> {
                Lingver.getInstance().setLocale(this, "en", "US")
            }
            Language.Indonesian.Value -> {
                Lingver.getInstance().setLocale(this, "id", "ID")
            }
        }
        mainViewModel = ViewModelProvider(this, MainViewModelFactory(pref))[MainViewModel::class.java]
        mainViewModel.userToken = userToken
        mainViewModel.getStories()
        mainViewModel.state.observe(this){
            if(it == State.Success.Value){
                mainViewModel.getStories()
                mainViewModel.clearState()
            }
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(!isNetworkAvailable(this)){
            val pDialog = SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
            pDialog.titleText = getString(R.string.str_oops)
            pDialog.contentText = getString(R.string.str_no_network_available)
            pDialog.confirmText = getString(R.string.str_retry)
            pDialog.setConfirmClickListener {
                restart()
            }
            pDialog.show()
        }


        navController = findNavController(R.id.nav_host_fragment_content_main)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.HomeFragment-> {
                    binding.appbar.setExpanded(true, true)
                    binding.fabNewStory.show()
                }
                R.id.MapFragment-> {
                    binding.appbar.setExpanded(true, true)
                    binding.fabNewStory.show()
                }
                else -> {
                    binding.appbar.setExpanded(false, true)
                    binding.fabNewStory.hide()
                }
            }
        }


        Glide.with(this)
            .load(getAvatarUrl(userName))
            .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
            .into(binding.imgProfile)
        binding.txtUsername.text = userName

        val dateInString = getCurrentDateTime().toString("EEE, d MMM yyyy")
        binding.txtDate.text = dateInString

        binding.btnMainMenu.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.btnMainMenu)
            popupMenu.menuInflater.inflate(R.menu.menu_main, popupMenu.menu)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                popupMenu.menu.setGroupDividerEnabled(true)
            }
            else{
                setGroupDividerEnabled(popupMenu.menu, true)
            }

            when(languageSetting){
                Language.English.Value -> popupMenu.menu.findItem(R.id.menu_english).isChecked = true
                Language.Indonesian.Value -> popupMenu.menu.findItem(R.id.menu_indonesian).isChecked = true
            }
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_english -> {
                        popupMenu.menu.findItem(R.id.menu_english).isChecked = true
                        runBlocking {
                            pref.saveLanguageSetting(Language.English.Value)
                        }
                        restart()
                    }
                    R.id.menu_indonesian -> {
                        popupMenu.menu.findItem(R.id.menu_indonesian).isChecked = true
                        runBlocking {
                            pref.saveLanguageSetting(Language.Indonesian.Value)
                        }
                        restart()
                    }
                    R.id.menu_logout -> {
                        Log.i("onLogout:", "Logout Clicked")
                        startActivity(Intent(applicationContext, AuthenticationActivity::class.java))
                        mainViewModel.logout()
                        finish()
                    }
                }
                true
            }
            popupMenu.show()
        }

        binding.btnMode.setOnClickListener{
            if (!mapMode){
                mapMode = true
                binding.btnMode.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_list_24))
                mainViewModel.clearState()
                navController.navigate(HomeFragmentDirections.actionHomeFragmentToMapsFragment())
                binding.fabNewStory.show()
            }
            else{
                mapMode = false
                binding.btnMode.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_map_24))
                mainViewModel.clearState()
                navController.navigateUp()
            }
        }

        binding.fabNewStory.setOnClickListener{
            mainViewModel.clearState()
            if(getCurrentFragment() is HomeFragment) navController.navigate(HomeFragmentDirections.actionHomeFragmentToAddStoryFragment())
            else if(getCurrentFragment() is MapFragment) navController.navigate(MapFragmentDirections.actionMapFragmentToAddStoryFragment())
        }

        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE_PERMISSIONS
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (!allPermissionsGranted()) {
                Toast.makeText(
                    this,
                    getString(R.string.str_not_getting_permission),
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    companion object {
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
        private const val REQUEST_CODE_PERMISSIONS = 10
    }

    private fun restart() {
        val i = Intent(this, MainActivity::class.java)
        startActivity(i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun getCurrentFragment(): Fragment? {
        val navHostFragment: Fragment? =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)
        return navHostFragment?.childFragmentManager?.fragments?.get(0)
    }
}