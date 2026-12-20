package com.example.myapplication20.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 单词实体，对应 Room 表 words。
 * stage 表示艾宾浩斯复习阶段：0~7 为各复习阶段，8 表示“已掌握”（见 SpacedRepetition）。
 * nextReviewAt 为下次复习时间（毫秒时间戳），0 表示新词，立即进入复习队列。
 */
@Entity(
    tableName = "words",
    indices = [Index(value = ["word"], unique = true)]
)
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val meaning: String,
    val phonetic: String = "",
    val example: String = "",
    val book: String = "自定义",
    val stage: Int = 0,
    val nextReviewAt: Long = 0L,
    val reviewCount: Int = 0,
    val wrongCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0L
)