package com.anton.password_gen_app.presentation.ui.passwordList

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.anton.password_gen_app.R
import com.anton.password_gen_app.databinding.FragmentPasswordListBinding
import com.anton.password_gen_app.data.local.dao.model.SourceType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PasswordListFragment : Fragment(R.layout.fragment_password_list) {

    private val viewModel: PasswordListViewModel by viewModels()
    private var _binding: FragmentPasswordListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PasswordListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPasswordListBinding.bind(view)

        adapter = PasswordListAdapter(
            onCopy = { password ->
                val clipboard =
                    requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("password", password.value)
                clipboard.setPrimaryClip(clip)
                viewModel.notifyClipboardCopied()
            },
            onDelete = { password ->
                viewModel.deletePassword(password)
            }
        )

        binding.btnAllPasswords.setOnClickListener {
            viewModel.setFilter(null)
        }

        binding.btnImportedPasswords.setOnClickListener {
            viewModel.setFilter(SourceType.IMPORTED)
        }

        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.exportButton.setOnClickListener {
            val dir = requireContext().getExternalFilesDir(null)
            if (dir != null) {
                viewModel.exportPasswords(dir)
            } else {
                viewModel.notifyNoAccessToDir()
            }
        }

        binding.exportGeneratedButton.setOnClickListener {
            val dir = requireContext().getExternalFilesDir(null)
            if (dir != null) {
                viewModel.exportPasswords(dir, SourceType.GENERATED)
            } else {
                viewModel.notifyNoAccessToDir()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Подписка на список паролей
                launch {
                    viewModel.passwords.collect { list ->
                        adapter.submitList(list)
                    }
                }
                // Подписка на UI сообщения (Toast)
                launch {
                    viewModel.uiMessage.collect { message ->
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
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
