package com.example.myapplication20.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query("SELECT * FROM words ORDER BY id DESC")
    fun observeAll(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE id = :id")
    fun observeById(id: Long): Flow<Word?>

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getById(id: Long): Word?

    @Query("SELECT * FROM words ORDER BY stage ASC, nextReviewAt ASC")
    suspend fun getAll(): List<Word>

    @Query("SELECT * FROM words WHERE stage < :masteredStage AND nextReviewAt <= :now ORDER BY nextReviewAt ASC")
    suspend fun getDue(now: Long, masteredStage: Int): List<Word>

    @Query("SELECT * FROM words WHERE word = :word LIMIT 1")
    suspend fun findByWord(word: String): Word?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countAll(): Int

    @Query("SELECT COUNT(*) FROM words WHERE stage >= :masteredStage")
    suspend fun countMastered(masteredStage: Int): Int

    @Query("SELECT COUNT(*) FROM words WHERE lastReviewedAt >= :since")
    suspend fun countReviewedSince(since: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: Word): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(words: List<Word>): List<Long>

    @Update
    suspend fun update(word: Word)

    @Delete
    suspend fun delete(word: Word)
}