package com.bangkit.storyapp.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.ActivityAuthenticationBinding
import com.bangkit.storyapp.utils.AppPreferences
import com.bangkit.storyapp.utils.Language
import com.bangkit.storyapp.viewmodel.AuthViewModel
import com.bangkit.storyapp.viewmodel.AuthViewModelFactory
import com.yariksoffice.lingver.Lingver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app")

class AuthenticationActivity : AppCompatActivity() {
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityAuthenticationBinding
    private lateinit var authViewModel: AuthViewModel
    private lateinit var pref: AppPreferences
    private lateinit var languageSetting: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pref = AppPreferences.getInstance(dataStore)
        runBlocking {
            languageSetting = pref.getLanguageSetting().first()
        }

        when(languageSetting){
            Language.English.Value -> {
                Lingver.getInstance().setLocale(this, "en", "US")
            }
            Language.Indonesian.Value -> {
                Lingver.getInstance().setLocale(this, "id", "ID")
            }
        }

        authViewModel = ViewModelProvider(this, AuthViewModelFactory(pref))[AuthViewModel::class.java]
        authViewModel.getUserToken().observe(this) { token ->
            if (token !== "") {
                startActivity(Intent(applicationContext, MainActivity::class.java))
                finish()
            }
        }

        binding = ActivityAuthenticationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        when(languageSetting){
            Language.English.Value -> {
                binding.rdbEnglish.isChecked = true
            }
            Language.Indonesian.Value -> {
                binding.rdbIndonesian.isChecked = true
            }
        }

        binding.rdgLanguage.setOnCheckedChangeListener{_,id ->
            when(id){
                R.id.rdbEnglish -> {
                    runBlocking {
                        pref.saveLanguageSetting(Language.English.Value)
                    }
                    restart()
                }
                R.id.rdbIndonesian -> {
                    runBlocking {
                        pref.saveLanguageSetting(Language.Indonesian.Value)
                    }
                    restart()
                }
            }
        }

        binding.fabLanguage.setOnClickListener {
            binding.fabLanguage.isExpanded = true
        }

        binding.btnClose.setOnClickListener{
            binding.fabLanguage.isExpanded = false
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_authentication)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    private fun restart() {
        val i = Intent(this, AuthenticationActivity::class.java)
        startActivity(i)
        finish()
    }
}