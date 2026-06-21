package com.zhouquan.jishiben.data

import com.zhouquan.jishiben.util.LogUtils
import com.zhouquan.jishiben.util.Result
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    companion object {
        private const val TAG = "NoteRepo"
    }

    fun getAllNotes(): Flow<List<NoteEntity>> {
        LogUtils.d(TAG, "观察全部笔记")
        return noteDao.getAllNotes()
    }

    fun searchNotes(query: String): Flow<List<NoteEntity>> {
        LogUtils.d(TAG, "搜索笔记 query=\"$query\"")
        return noteDao.searchNotes(query)
    }

    fun getNoteById(id: Long): Flow<NoteEntity?> {
        LogUtils.d(TAG, "获取笔记 id=$id")
        return noteDao.getNoteById(id)
    }

    suspend fun insertNote(note: NoteEntity): Result<Long> {
        return try {
            val id = noteDao.insertNote(note)
            LogUtils.i(TAG, "插入笔记成功 id=$id title=\"${note.title}\"")
            Result.Success(id)
        } catch (e: Exception) {
            LogUtils.e(TAG, "插入笔记失败 title=\"${note.title}\"", e)
            Result.Error(e, "保存笔记失败，请重试")
        }
    }

    suspend fun updateNote(note: NoteEntity): Result<Unit> {
        return try {
            noteDao.updateNote(note)
            LogUtils.i(TAG, "更新笔记成功 id=${note.id} title=\"${note.title}\"")
            Result.Success(Unit)
        } catch (e: Exception) {
            LogUtils.e(TAG, "更新笔记失败 id=${note.id}", e)
            Result.Error(e, "更新笔记失败，请重试")
        }
    }

    suspend fun deleteNote(note: NoteEntity): Result<Unit> {
        return try {
            noteDao.deleteNote(note)
            LogUtils.i(TAG, "删除笔记成功 id=${note.id}")
            Result.Success(Unit)
        } catch (e: Exception) {
            LogUtils.e(TAG, "删除笔记失败 id=${note.id}", e)
            Result.Error(e, "删除笔记失败，请重试")
        }
    }
}
