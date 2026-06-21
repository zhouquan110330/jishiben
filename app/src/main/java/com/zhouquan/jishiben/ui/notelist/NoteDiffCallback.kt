package com.zhouquan.jishiben.ui.notelist

import androidx.recyclerview.widget.DiffUtil
import com.zhouquan.jishiben.data.NoteEntity

class NoteDiffCallback : DiffUtil.ItemCallback<NoteEntity>() {

    override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean {
        return oldItem == newItem
    }
}
