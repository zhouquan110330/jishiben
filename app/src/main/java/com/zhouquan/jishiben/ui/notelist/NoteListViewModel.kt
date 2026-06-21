package com.zhouquan.jishiben.ui.notelist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.zhouquan.jishiben.data.NoteEntity
import com.zhouquan.jishiben.data.NoteRepository
import com.zhouquan.jishiben.util.LogUtils
import com.zhouquan.jishiben.util.Result
import com.zhouquan.jishiben.util.UiState
import kotlinx.coroutines.launch

class NoteListViewModel(private val repository: NoteRepository) : ViewModel() {

    companion object {
        private const val TAG = "NoteListVM"
    }

    private val searchQuery = MutableLiveData("")

    /**
     * 实时响应搜索的笔记列表。
     * 使用 switchMap 确保每次查询变更时取消上一次 Flow 收集。
     */
    val filteredNotes: LiveData<UiState<List<NoteEntity>>> = searchQuery.switchMap { query ->
        val flow = if (query.isNullOrBlank()) {
            repository.getAllNotes()
        } else {
            repository.searchNotes(query)
        }

        // Flow → LiveData: 添加加载/错误状态
        val result = MutableLiveData<UiState<List<NoteEntity>>>()
        viewModelScope.launch {
            result.value = UiState.Loading
            try {
                flow.collect { notes ->
                    result.value = UiState.Success(notes)
                }
            } catch (e: Exception) {
                LogUtils.e(TAG, "加载笔记列表失败", e)
                result.value = UiState.Error("加载失败，请重试")
            }
        }
        result
    }

    fun setSearchQuery(query: String) {
        LogUtils.d(TAG, "搜索查询变更 query=\"$query\"")
        searchQuery.value = query
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            when (val result = repository.deleteNote(note)) {
                is Result.Success -> LogUtils.i(TAG, "笔记已删除 id=${note.id}")
                is Result.Error -> LogUtils.e(TAG, "删除失败 id=${note.id}", result.exception)
            }
        }
    }
}
