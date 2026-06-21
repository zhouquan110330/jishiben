package com.zhouquan.jishiben.util

/**
 * UI 状态封装 — 替代在 Fragment 中同时观察数据 + loading 标志。
 *
 * 用法：
 *   val notes: LiveData<UiState<List<NoteEntity>>> = ...
 *
 *   viewModel.notes.observe(viewLifecycleOwner) { state ->
 *       when (state) {
 *           is UiState.Loading -> showLoading()
 *           is UiState.Success -> showData(state.data)
 *           is UiState.Error   -> showError(state.message)
 *       }
 *   }
 */
sealed class UiState<out T> {

    /** 加载中 — 显示骨架屏或进度条 */
    data object Loading : UiState<Nothing>()

    /** 成功 — 携带业务数据 */
    data class Success<T>(val data: T) : UiState<T>()

    /** 失败 — 携带用户可读的错误信息 */
    data class Error(val message: String) : UiState<Nothing>()
}
