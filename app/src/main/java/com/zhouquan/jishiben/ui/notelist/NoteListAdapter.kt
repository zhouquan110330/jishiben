package com.zhouquan.jishiben.ui.notelist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.zhouquan.jishiben.data.NoteEntity
import com.zhouquan.jishiben.databinding.ItemNoteCardBinding
import com.zhouquan.jishiben.util.DateUtils

class NoteListAdapter(
    private val onItemClick: (NoteEntity) -> Unit
) : ListAdapter<NoteEntity, NoteListAdapter.ViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNoteCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemNoteCardBinding
    ) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {

        fun bind(note: NoteEntity) {
            binding.textTitle.text = note.title
            binding.textContentPreview.text = note.content
            binding.textTimestamp.text = DateUtils.formatRelativeTime(note.updatedAt)
            binding.root.setOnClickListener { onItemClick(note) }
        }
    }
}
