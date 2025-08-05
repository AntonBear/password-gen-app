package com.anton.password_gen_app.presentation.ui.password

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.anton.password_gen_app.R
import com.anton.password_gen_app.databinding.FragmentPasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PasswordFragment : Fragment(R.layout.fragment_password) {

    private val viewModel: PasswordViewModel by viewModels()
    private var _binding: FragmentPasswordBinding? = null
    private val binding get() = _binding!!

    private val importLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                try {
                    requireContext().contentResolver.openInputStream(it)?.use { inputStream ->
                        val lines = inputStream.bufferedReader().readLines()
                        viewModel.importPasswordsFromFile(lines)
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.import_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } ?: Toast.makeText(
                requireContext(),
                getString(R.string.import_failed),
                Toast.LENGTH_SHORT
            ).show()
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPasswordBinding.bind(view)

        binding.btnGenerate.setOnClickListener {
            val charset = binding.inputCharset.text.toString()
            val length = binding.inputLength.text.toString().toIntOrNull()

            if (charset.isBlank()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.enter_charset),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (length == null || length <= 0) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.enter_valid_length),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            viewModel.generatePassword(length, charset)
            Toast.makeText(
                requireContext(),
                getString(R.string.password_generated),
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnImport.setOnClickListener {
            importLauncher.launch(arrayOf("text/plain"))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    // Подписываемся на состояние загрузки
                    viewModel.isLoading.collect { isLoading ->
                        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                        binding.btnImport.isEnabled = !isLoading
                        binding.btnGenerate.isEnabled = !isLoading
                        binding.inputCharset.isEnabled = !isLoading
                        binding.inputLength.isEnabled = !isLoading
                    }
                }
                launch {
                    // Подписываемся на сообщения импорта
                    viewModel.importStatus.collect { message ->
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

