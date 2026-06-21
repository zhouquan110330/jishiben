package com.zhouquan.jishiben.ui.notelist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.zhouquan.jishiben.MainActivity
import com.zhouquan.jishiben.NoteApplication
import com.zhouquan.jishiben.R
import com.zhouquan.jishiben.databinding.FragmentNoteListBinding
import com.zhouquan.jishiben.util.UiState

class NoteListFragment : Fragment() {

    private var _binding: FragmentNoteListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NoteListViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = requireActivity().application as NoteApplication
                return NoteListViewModel(app.repository) as T
            }
        }
    }

    private lateinit var adapter: NoteListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 注册到 MainActivity，让搜索功能可靠工作
        (requireActivity() as? MainActivity)?.registerNoteListFragment(this)

        setupRecyclerView()
        observeNotes()
    }

    private fun setupRecyclerView() {
        adapter = NoteListAdapter { note ->
            val bundle = Bundle().apply {
                putLong(ARG_NOTE_ID, note.id)
            }
            findNavController().navigate(R.id.action_noteList_to_noteDetail, bundle)
        }

        binding.recyclerNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerNotes.adapter = adapter
    }

    private fun observeNotes() {
        viewModel.filteredNotes.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.recyclerNotes.isVisible = false
                    binding.emptyState.isVisible = false
                    binding.layoutError.isVisible = false
                }
                is UiState.Success -> {
                    adapter.submitList(state.data)

                    val isEmpty = state.data.isEmpty()
                    binding.recyclerNotes.isVisible = !isEmpty
                    binding.emptyState.isVisible = isEmpty
                    binding.layoutError.isVisible = false
                }
                is UiState.Error -> {
                    binding.recyclerNotes.isVisible = false
                    binding.emptyState.isVisible = false
                    binding.layoutError.isVisible = true
                    binding.textError.text = state.message
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        viewModel.setSearchQuery(query)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (requireActivity() as? MainActivity)?.unregisterNoteListFragment()
        _binding = null
    }

    companion object {
        const val ARG_NOTE_ID = "noteId"
    }
}
