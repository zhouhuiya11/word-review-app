package com.example.myapplication20.domain

import com.example.myapplication20.data.Word

/** 复习时用户对单词的反馈 */
enum class ReviewRating(val label: String) {
    FORGOT("忘记了"),
    FUZZY("有点模糊"),
    KNOW("认识")
}

/**
 * 自定义业务逻辑模块：艾宾浩斯遗忘曲线复习调度。
 *
 * 采用 8 个复习阶段，对应间隔（分钟）：
 *   5 分钟 -> 30 分钟 -> 12 小时 -> 1 天 -> 2 天 -> 4 天 -> 7 天 -> 15 天
 * 每次复习后：
 *   - 认识：阶段 +1，下次复习间隔取当前阶段的间隔；
 *   - 有点模糊：停留在当前阶段，间隔减半（最少 5 分钟）；
 *   - 忘记了：阶段重置为 0，5 分钟后重新复习。
 */
object SpacedRepetition {

    val INTERVALS_MINUTES: LongArray = longArrayOf(
        5L,                 // 阶段 0：5 分钟
        30L,                // 阶段 1：30 分钟
        12L * 60,           // 阶段 2：12 小时
        24L * 60,           // 阶段 3：1 天
        2L * 24 * 60,       // 阶段 4：2 天
        4L * 24 * 60,       // 阶段 5：4 天
        7L * 24 * 60,       // 阶段 6：7 天
        15L * 24 * 60       // 阶段 7：15 天
    )

    /** 阶段达到该值即视为“已掌握” */
    val MASTERED_STAGE: Int = INTERVALS_MINUTES.size

    fun isMastered(stage: Int): Boolean = stage >= MASTERED_STAGE

    /** 当前阶段对应的复习间隔（分钟） */
    fun intervalMinutes(stage: Int): Long {
        val index = stage.coerceIn(0, INTERVALS_MINUTES.size - 1)
        return INTERVALS_MINUTES[index]
    }

    /**
     * 根据本次复习评分计算新的阶段与下次复习时间。
     * @return Pair(新阶段, 下次复习时间戳)
     */
    fun nextState(stage: Int, rating: ReviewRating, now: Long): Pair<Int, Long> {
        val current = stage.coerceAtLeast(0)
        return when (rating) {
            ReviewRating.KNOW -> {
                val nextStage = (current + 1).coerceAtMost(MASTERED_STAGE)
                val interval = if (current >= MASTERED_STAGE) {
                    INTERVALS_MINUTES.last()
                } else {
                    INTERVALS_MINUTES[current]
                }
                nextStage to (now + interval * 60_000L)
            }
            ReviewRating.FUZZY -> {
                val interval = (intervalMinutes(current) / 2).coerceAtLeast(5L)
                current to (now + interval * 60_000L)
            }
            ReviewRating.FORGOT -> {
                0 to (now + INTERVALS_MINUTES[0] * 60_000L)
            }
        }
    }

    /** 对单词应用一次复习结果，返回更新后的新对象 */
    fun applyReview(word: Word, rating: ReviewRating, now: Long): Word {
        val (newStage, nextAt) = nextState(word.stage, rating, now)
        return word.copy(
            stage = newStage,
            nextReviewAt = nextAt,
            reviewCount = word.reviewCount + 1,
            wrongCount = word.wrongCount + if (rating == ReviewRating.FORGOT) 1 else 0,
            lastReviewedAt = now
        )
    }

    /** 阶段名称，用于界面展示 */
    fun stageLabel(stage: Int): String = when {
        stage >= MASTERED_STAGE -> "已掌握"
        stage <= 0 -> "新词"
        else -> "第 ${stage} 阶段"
    }

    /** 人类可读的复习间隔描述，如“5 分钟后” */
    fun intervalLabel(minutes: Long): String = when {
        minutes < 60 -> "$minutes 分钟后"
        minutes < 24 * 60 -> "${minutes / 60} 小时后"
        else -> "${minutes / (24 * 60)} 天后"
    }

    /** 阶段对应的间隔描述 */
    fun stageIntervalLabel(stage: Int): String = intervalLabel(intervalMinutes(stage))
}