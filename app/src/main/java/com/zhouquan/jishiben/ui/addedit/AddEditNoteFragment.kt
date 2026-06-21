package com.zhouquan.jishiben.ui.addedit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.zhouquan.jishiben.NoteApplication
import com.zhouquan.jishiben.R
import com.zhouquan.jishiben.databinding.FragmentAddEditNoteBinding
import com.zhouquan.jishiben.util.NoteValidator
import com.zhouquan.jishiben.util.UiState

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
        observeSaveState()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.toolbar.inflateMenu(R.menu.menu_add_edit_note)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_save -> {
                    onSaveClicked()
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

    private fun observeSaveState() {
        viewModel.saveState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> { /* 保存中 — 由 ViewModel 主导 */ }
                is UiState.Success -> {
                    findNavController().navigateUp()
                    viewModel.resetSaveState()
                }
                is UiState.Error -> {
                    binding.textInputTitle.error = state.message
                }
            }
        }
    }

    private fun onSaveClicked() {
        val title = binding.editTitle.text?.toString() ?: ""
        val content = binding.editContent.text?.toString() ?: ""

        val validation = NoteValidator.validate(title, content)
        if (!validation.isValid) {
            binding.textInputTitle.error = validation.titleError
            return
        }
        binding.textInputTitle.error = null

        viewModel.save()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_NOTE_ID = "noteId"
    }
}
