package com.example.mytalabat.ui.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.mytalabat.data.remote.FirebaseDataSource
import com.example.mytalabat.data.repository.AuthRepository
import com.example.mytalabat.data.repository.UserRepository
import com.example.mytalabat.databinding.FragmentProfileBinding
import com.example.mytalabat.ui.auth.login.LoginActivity
import com.example.mytalabat.util.Resource

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        val dataSource = FirebaseDataSource()
        ProfileViewModelFactory(
            AuthRepository(dataSource),
            UserRepository(dataSource)
        )
    }

    private var isEditMode = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.userProfile.observe(viewLifecycleOwner) { resource ->
            Log.d("ProfileFragment", "Profile state: ${resource::class.simpleName}")
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    resource.data?.let { profile ->
                        Log.d("ProfileFragment", "Displaying profile: ${profile.name}, ${profile.phoneNumber}")
                        binding.etName.setText(profile.name)
                        binding.etPhone.setText(profile.phoneNumber)
                        binding.tvEmail.text = profile.email
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(context, "Error: ${resource.message}", Toast.LENGTH_LONG).show()
                    Log.e("ProfileFragment", "Error loading profile: ${resource.message}")
                }
            }
        }

        viewModel.updateState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnEdit.isEnabled = false
                    binding.btnLogout.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnEdit.isEnabled = true
                    binding.btnLogout.isEnabled = true
                    Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                    toggleEditMode()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnEdit.isEnabled = true
                    binding.btnLogout.isEnabled = true
                    Toast.makeText(context, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnEdit.setOnClickListener {
            if (isEditMode) {
                val name = binding.etName.text.toString().trim()
                val phone = binding.etPhone.text.toString().trim()
                viewModel.updateProfile(name, phone)
            } else {
                toggleEditMode()
            }
        }

        binding.btnLogout.setOnClickListener {
            viewModel.signOut()
            navigateToLogin()
        }
    }

    private fun toggleEditMode() {
        isEditMode = !isEditMode
        binding.etName.isEnabled = isEditMode
        binding.etPhone.isEnabled = isEditMode
        binding.btnEdit.text = if (isEditMode) "Save" else "Edit Profile"
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}