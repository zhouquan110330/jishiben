package com.example.jishiben.ui.addedit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import com.example.jishiben.NoteApplication
import com.example.jishiben.R
import com.example.jishiben.databinding.FragmentAddEditNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditNoteFragment : Fragment() {

    private var _binding: FragmentAddEditNoteBinding? = null
    private val binding get() = _binding!!

    private val noteId: Long by lazy {
        arguments?.getLong(ARG_NOTE_ID, -1L) ?: -1L
    }

    private val viewModel: AddEditNoteViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = requireActivity().application as NoteApplication
                val id = if (noteId > 0) noteId else null
                return AddEditNoteViewModel(app.repository, id) as T
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.toolbar.inflateMenu(R.menu.menu_add_edit_note)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_save -> {
                    saveNote()
                    true
                }
                else -> false
            }
        }

        binding.toolbar.title = if (viewModel.isEditing) {
            getString(R.string.title_edit_note)
        } else {
            getString(R.string.title_new_note)
        }
    }

    private fun observeViewModel() {
        if (viewModel.isEditing) {
            viewModel.title.observe(viewLifecycleOwner) { title ->
                if (binding.editTitle.text.toString() != title) {
                    binding.editTitle.setText(title)
                }
            }
            viewModel.content.observe(viewLifecycleOwner) { content ->
                if (binding.editContent.text.toString() != content) {
                    binding.editContent.setText(content)
                }
            }
        }
    }

    private fun saveNote() {
        val title = binding.editTitle.text?.toString()?.trim() ?: ""
        if (title.isEmpty()) {
            binding.textInputTitle.error = getString(R.string.error_title_required)
            return
        }
        binding.textInputTitle.error = null

        val content = binding.editContent.text?.toString()?.trim() ?: ""

        viewModel.title.value = title
        viewModel.content.value = content

        // 用 lifecycleScope 绑定生命周期，避免协程泄漏
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            viewModel.saveNoteSync()
            withContext(Dispatchers.Main) {
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_NOTE_ID = "noteId"
    }
}
