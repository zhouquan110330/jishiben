package com.zhouquan.jishiben.ui.notedetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.zhouquan.jishiben.NoteApplication
import com.zhouquan.jishiben.R
import com.zhouquan.jishiben.databinding.FragmentNoteDetailBinding
import com.zhouquan.jishiben.util.DateUtils
import com.zhouquan.jishiben.util.UiState

class NoteDetailFragment : Fragment() {

    private var _binding: FragmentNoteDetailBinding? = null
    private val binding get() = _binding!!

    private val noteId: Long by lazy {
        arguments?.getLong(ARG_NOTE_ID, 0L) ?: 0L
    }

    private val viewModel: NoteDetailViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = requireActivity().application as NoteApplication
                return NoteDetailViewModel(app.repository, noteId) as T
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        observeNote()
        setupClickListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.inflateMenu(R.menu.menu_note_detail)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    navigateToEdit(noteId)
                    true
                }
                R.id.action_delete -> {
                    showDeleteConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun observeNote() {
        viewModel.note.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.layoutContent.isVisible = false
                    binding.layoutError.isVisible = false
                }
                is UiState.Success -> {
                    val note = state.data
                    binding.layoutContent.isVisible = true
                    binding.layoutError.isVisible = false
                    binding.textDetailTitle.text = note.title
                    binding.textDetailContent.text = note.content
                    binding.textDetailCreated.text = getString(
                        R.string.label_created,
                        DateUtils.formatTimestamp(note.createdAt)
                    )
                    binding.textDetailUpdated.text = getString(
                        R.string.label_updated,
                        DateUtils.formatTimestamp(note.updatedAt)
                    )
                }
                is UiState.Error -> {
                    binding.layoutContent.isVisible = false
                    binding.layoutError.isVisible = true
                    binding.textDetailError.text = state.message
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnEdit.setOnClickListener {
            navigateToEdit(noteId)
        }
        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun navigateToEdit(noteId: Long) {
        val bundle = Bundle().apply {
            putLong(ARG_NOTE_ID, noteId)
        }
        findNavController().navigate(R.id.action_noteDetail_to_addEdit, bundle)
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.dialog_delete_confirm) { _, _ ->
                viewModel.deleteNote {
                    findNavController().navigateUp()
                }
            }
            .setNegativeButton(R.string.dialog_delete_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_NOTE_ID = "noteId"
    }
}
