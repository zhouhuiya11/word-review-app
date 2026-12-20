package com.example.myapplication20

import com.example.myapplication20.data.Word
import com.example.myapplication20.domain.ReviewRating
import com.example.myapplication20.domain.SpacedRepetition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpacedRepetitionTest {

    private val now = 1_000_000L
    private val minute = 60_000L

    @Test
    fun know_advancesStageAndUsesCurrentInterval() {
        // 新词（阶段 0）认识一次 -> 阶段 1，5 分钟后复习
        val (stage, next) = SpacedRepetition.nextState(0, ReviewRating.KNOW, now)
        assertEquals(1, stage)
        assertEquals(now + 5 * minute, next)

        // 阶段 1 认识 -> 阶段 2，间隔取阶段 1 的 30 分钟
        val (stage2, next2) = SpacedRepetition.nextState(1, ReviewRating.KNOW, now)
        assertEquals(2, stage2)
        assertEquals(now + 30 * minute, next2)
    }

    @Test
    fun know_capsAtMasteredStage() {
        val (stage, next) = SpacedRepetition.nextState(7, ReviewRating.KNOW, now)
        assertEquals(SpacedRepetition.MASTERED_STAGE, stage)
        assertTrue(SpacedRepetition.isMastered(stage))
        assertEquals(now + 15 * 24 * 60 * minute, next)

        // 已掌握的单词再认识仍停留在已掌握
        val (stage2, _) = SpacedRepetition.nextState(SpacedRepetition.MASTERED_STAGE, ReviewRating.KNOW, now)
        assertEquals(SpacedRepetition.MASTERED_STAGE, stage2)
    }

    @Test
    fun fuzzy_staysAtStageAndHalvesInterval() {
        val (stage, next) = SpacedRepetition.nextState(3, ReviewRating.FUZZY, now)
        assertEquals(3, stage)
        // 阶段 3 间隔 1440 分钟，减半为 720 分钟
        assertEquals(now + 720 * minute, next)

        // 最小间隔为 5 分钟
        val (_, nextMin) = SpacedRepetition.nextState(0, ReviewRating.FUZZY, now)
        assertEquals(now + 5 * minute, nextMin)
    }

    @Test
    fun forgot_resetsToStageZero() {
        val (stage, next) = SpacedRepetition.nextState(5, ReviewRating.FORGOT, now)
        assertEquals(0, stage)
        assertEquals(now + 5 * minute, next)
    }

    @Test
    fun applyReview_updatesCounters() {
        val word = Word(id = 1, word = "abandon", meaning = "放弃", stage = 2)
        val reviewed = SpacedRepetition.applyReview(word, ReviewRating.FORGOT, now)
        assertEquals(0, reviewed.stage)
        assertEquals(1, reviewed.reviewCount)
        assertEquals(1, reviewed.wrongCount)
        assertEquals(now, reviewed.lastReviewedAt)

        val known = SpacedRepetition.applyReview(word, ReviewRating.KNOW, now)
        assertEquals(3, known.stage)
        assertEquals(1, known.reviewCount)
        assertEquals(0, known.wrongCount)
    }

    @Test
    fun labels_areHumanReadable() {
        assertEquals("新词", SpacedRepetition.stageLabel(0))
        assertEquals("第 2 阶段", SpacedRepetition.stageLabel(2))
        assertEquals("已掌握", SpacedRepetition.stageLabel(8))
        assertFalse(SpacedRepetition.isMastered(7))
        assertEquals("5 分钟后", SpacedRepetition.intervalLabel(5))
        assertEquals("12 小时后", SpacedRepetition.intervalLabel(720))
        assertEquals("15 天后", SpacedRepetition.intervalLabel(15 * 24 * 60))
        assertEquals("30 分钟后", SpacedRepetition.stageIntervalLabel(1))
    }
}