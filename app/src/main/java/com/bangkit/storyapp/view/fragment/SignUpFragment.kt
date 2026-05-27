package com.bangkit.storyapp.view.fragment

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import cn.pedant.SweetAlert.SweetAlertDialog
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.FragmentSignupBinding
import com.bangkit.storyapp.model.RegisterRequest
import com.bangkit.storyapp.utils.State
import com.bangkit.storyapp.utils.isNetworkAvailable
import com.bangkit.storyapp.viewmodel.AuthViewModel

class SignUpFragment : Fragment() {
    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!

    private val model: AuthViewModel by activityViewModels()
    private lateinit var message: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("ResourceType")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val loadingDialog = SweetAlertDialog(requireContext(), SweetAlertDialog.PROGRESS_TYPE)
        loadingDialog.progressHelper.barColor = Color.parseColor(resources.getString(R.color.secondaryColor))
        loadingDialog.titleText = getString(R.string.str_loading)
        loadingDialog.contentText = ""
        loadingDialog.setCancelable(false)

        model.message.observe(viewLifecycleOwner){
            message = it
        }

        model.state.observe(viewLifecycleOwner){ state ->
            if(state == State.Success.Value){
                if (loadingDialog.isShowing) loadingDialog.dismiss()
                Toast.makeText(requireContext(), getString(R.string.str_your_new_account_has_been_created), Toast.LENGTH_LONG).show()
                model.clearState()
                findNavController().navigateUp()
            }
            else{
                when(state){
                    State.Loading.Value -> {
                        loadingDialog.show()
                    }
                    State.Error.Value -> {
                        loadingDialog.dismiss()
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        binding.btnGoToLogin.setOnClickListener {
            model.clearState()
            findNavController().navigateUp()
        }

        binding.btnRegister.setOnClickListener{
            if(validate()){
                val name = binding.inputName.text.toString()
                val email = binding.inputEmail.text.toString()
                val password = binding.inputPassword.text.toString()
                val registerRequest = RegisterRequest(name, email, password)
                model.register(registerRequest)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validate(): Boolean {
        if( binding.inputName.text.toString().isEmpty() || binding.inputEmail.text.toString().isEmpty() || binding.inputPassword.text.toString().isEmpty()) {
            var pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = getString(R.string.str_fill_form)
            pDialog.show()
            return false
        }
        if(binding.inputEmail.error != null) {
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = binding.inputEmail.error.toString()
            pDialog.show()
            return false
        }
        if(binding.inputPassword.error != null) {
            val pDialog = SweetAlertDialog(activity, SweetAlertDialog.ERROR_TYPE)
            pDialog.contentText = binding.inputPassword.error.toString()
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
}