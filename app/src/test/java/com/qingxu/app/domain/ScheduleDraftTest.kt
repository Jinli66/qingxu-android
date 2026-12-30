package com.qingxu.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ScheduleDraftTest {
    private val december = YearMonth.of(2026, 12)

    @Test
    fun continuousSelectionIncludesBothEndsAndSupportsUndo() {
        var draft = ScheduleDraft.forMonth(december)
        draft = draft.onDateClick(LocalDate.of(2026, 12, 22))
        assertEquals(setOf(LocalDate.of(2026, 12, 22)), draft.selected)
        assertEquals(LocalDate.of(2026, 12, 22), draft.rangeAnchor)

        draft = draft.onDateClick(LocalDate.of(2026, 12, 26))
        assertEquals(5, draft.selectedCount)
        assertEquals(LocalDate.of(2026, 12, 22), draft.selected.min())
        assertEquals(LocalDate.of(2026, 12, 26), draft.selected.max())
        assertNull(draft.rangeAnchor)
        assertTrue(draft.canSave)
        assertTrue(draft.canUndo)

        draft = draft.undo()
        assertEquals(setOf(LocalDate.of(2026, 12, 22)), draft.selected)
        assertEquals(LocalDate.of(2026, 12, 22), draft.rangeAnchor)

        draft = draft.undo()
        assertTrue(draft.selected.isEmpty())
        assertFalse(draft.canUndo)
        assertFalse(draft.canSave)
    }

    @Test
    fun continuousSelectionAcrossWeeksAndMonthBoundaryIncludesEveryDay() {
        var draft = ScheduleDraft.forMonth(december).onDateClick(LocalDate.of(2026, 12, 28))
        draft = draft.nextMonth()
        assertEquals(YearMonth.of(2027, 1), draft.month)
        draft = draft.onDateClick(LocalDate.of(2027, 1, 2))

        assertEquals(6, draft.selectedCount)
        assertTrue(LocalDate.of(2026, 12, 31) in draft.selected)
        assertTrue(LocalDate.of(2027, 1, 1) in draft.selected)
        assertEquals(LocalDate.of(2026, 12, 28), draft.selected.min())
        assertEquals(LocalDate.of(2027, 1, 2), draft.selected.max())
        assertEquals(YearMonth.of(2027, 1), draft.month)
    }

    @Test
    fun continuousSelectionAcrossSeveralWeeksDoesNotSkipDates() {
        var draft = ScheduleDraft.forMonth(december).onDateClick(LocalDate.of(2026, 12, 3))
        draft = draft.onDateClick(LocalDate.of(2026, 12, 27))
        assertEquals(25, draft.selectedCount)
        (3..27).forEach { day ->
            assertTrue(LocalDate.of(2026, 12, day) in draft.selected)
        }
    }

    @Test
    fun continuousModeAccumulatesDisjointRangesAndNeverBridgesTheGap() {
        var draft = ScheduleDraft.forMonth(december)
        // First range: 1–3.
        draft = draft.onDateClick(LocalDate.of(2026, 12, 1))
            .onDateClick(LocalDate.of(2026, 12, 3))
        assertEquals(3, draft.selectedCount)
        assertNull(draft.rangeAnchor)

        // Start a second range at 5; the previously finished range must remain selected.
        draft = draft.onDateClick(LocalDate.of(2026, 12, 5))
        assertEquals(setOf(1, 2, 3, 5).map { LocalDate.of(2026, 12, it) }.toSet(), draft.selected)
        assertEquals(LocalDate.of(2026, 12, 5), draft.rangeAnchor)

        draft = draft.onDateClick(LocalDate.of(2026, 12, 8))
        val expected = setOf(1, 2, 3, 5, 6, 7, 8)
        assertEquals(7, draft.selectedCount)
        assertEquals(expected.map { LocalDate.of(2026, 12, it) }.toSet(), draft.selected)
        assertFalse(LocalDate.of(2026, 12, 4) in draft.selected)
        assertNull(draft.rangeAnchor)

        // Undo walks back through the second range, then the first, without losing earlier days.
        draft = draft.undo()
        assertEquals(setOf(1, 2, 3, 5).map { LocalDate.of(2026, 12, it) }.toSet(), draft.selected)
        assertEquals(LocalDate.of(2026, 12, 5), draft.rangeAnchor)
        draft = draft.undo()
        assertEquals(setOf(1, 2, 3).map { LocalDate.of(2026, 12, it) }.toSet(), draft.selected)
        assertNull(draft.rangeAnchor)
    }

    @Test
    fun singlePointSelectionTogglesOffAndMultipleDatesCanBeChosen() {
        var draft = ScheduleDraft.forMonth(december)
            .changeMode(SelectionMode.SINGLE)
            .onDateClick(LocalDate.of(2026, 12, 5))
            .onDateClick(LocalDate.of(2026, 12, 7))
            .onDateClick(LocalDate.of(2026, 12, 19))
        assertEquals(3, draft.selectedCount)
        assertNull(draft.rangeAnchor)

        draft = draft.onDateClick(LocalDate.of(2026, 12, 7))
        assertEquals(
            setOf(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 19)),
            draft.selected,
        )

        draft = draft.onDateClick(LocalDate.of(2027, 1, 2))
        assertEquals(YearMonth.of(2027, 1), draft.month)
        assertTrue(LocalDate.of(2027, 1, 2) in draft.selected)
    }

    @Test
    fun clearOnlyClearsCurrentDraftAndCanBeUndone() {
        var draft = ScheduleDraft.forMonth(december)
            .onDateClick(LocalDate.of(2026, 12, 10))
            .onDateClick(LocalDate.of(2026, 12, 12))
        val before = draft.selected
        draft = draft.clearSelection()
        assertTrue(draft.selected.isEmpty())
        assertFalse(draft.canSave)
        assertTrue(draft.canUndo)

        draft = draft.undo()
        assertEquals(before, draft.selected)
    }

    @Test
    fun changingTypeKeepsPendingEditsForEachTypeAndIsUndoable() {
        var draft = ScheduleDraft.forMonth(december)
            .onDateClick(LocalDate.of(2026, 12, 10))
            .onDateClick(LocalDate.of(2026, 12, 11))
            .changeType(ScheduleType.WEEK_DUTY)
        assertEquals(ScheduleType.WEEK_DUTY, draft.type)
        assertEquals(0, draft.selectedCount)
        assertEquals(2, draft.selectionFor(ScheduleType.DUTY).size)

        draft = draft.onDateClick(LocalDate.of(2026, 12, 19))
            .changeType(ScheduleType.DUTY)
        assertEquals(2, draft.selectedCount)
        assertEquals(setOf(LocalDate.of(2026, 12, 19)), draft.selectionFor(ScheduleType.WEEK_DUTY))
        assertTrue(draft.hasUnsavedChanges)

        draft = draft.undo()
        assertEquals(ScheduleType.WEEK_DUTY, draft.type)
        assertEquals(1, draft.selectedCount)
        assertEquals(2, draft.selectionFor(ScheduleType.DUTY).size)
    }

    @Test
    fun dutyAndRestEditsInOneSessionAreBothPendingAndNoSavedBaselineIsLost() {
        val existing = mapOf(
            ScheduleType.DUTY to setOf(LocalDate.of(2026, 12, 30)),
            ScheduleType.REST to setOf(LocalDate.of(2026, 12, 31)),
        )
        var draft = ScheduleDraft.forMonth(december, existing)
            .onDateClick(LocalDate.of(2026, 12, 17))
            .onDateClick(LocalDate.of(2026, 12, 18))
            .changeType(ScheduleType.REST)
            .onDateClick(LocalDate.of(2026, 12, 19))

        assertEquals(setOf(17, 18, 30).map { LocalDate.of(2026, 12, it) }.toSet(), draft.selectionFor(ScheduleType.DUTY))
        assertEquals(setOf(LocalDate.of(2026, 12, 19), LocalDate.of(2026, 12, 31)), draft.selectionFor(ScheduleType.REST))
        assertEquals(setOf(LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 18)), draft.addedFor(ScheduleType.DUTY))
        assertEquals(setOf(LocalDate.of(2026, 12, 19)), draft.addedFor(ScheduleType.REST))
        assertTrue(draft.hasUnsavedChanges)

        // Undo only undoes the last rest tap; the duty pending edits remain in the same draft.
        draft = draft.undo()
        assertEquals(ScheduleType.REST, draft.type)
        assertEquals(setOf(17, 18, 30).map { LocalDate.of(2026, 12, it) }.toSet(), draft.selectionFor(ScheduleType.DUTY))
        assertEquals(setOf(LocalDate.of(2026, 12, 31)), draft.selectionFor(ScheduleType.REST))
    }

    @Test
    fun switchingMonthAloneDoesNotCountAsUnsavedSelection() {
        val draft = ScheduleDraft.forMonth(december).nextMonth().previousMonth()
        assertEquals(december, draft.month)
        assertFalse(draft.hasUnsavedChanges)
        assertFalse(draft.canUndo)
    }
}
