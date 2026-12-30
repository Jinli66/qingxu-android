package com.qingxu.app.domain

import java.time.LocalDate
import java.time.YearMonth

enum class SelectionMode { CONTINUOUS, SINGLE }

data class DraftSnapshot(
    val month: YearMonth,
    val type: ScheduleType,
    val mode: SelectionMode,
    val selections: Map<ScheduleType, Set<LocalDate>>,
    val baselines: Map<ScheduleType, Set<LocalDate>>,
    val rangeAnchor: LocalDate?,
)

/**
 * Pure state machine for the batch editor. Nothing here touches the database:
 * selections for ALL three schedule types are kept per type until the editor is saved.
 * That means a user can choose duty dates, switch to rest, choose rest dates, and save both.
 */
data class ScheduleDraft(
    val month: YearMonth,
    val type: ScheduleType = ScheduleType.DUTY,
    val mode: SelectionMode = SelectionMode.CONTINUOUS,
    val selections: Map<ScheduleType, Set<LocalDate>> = emptyMap(),
    val baselines: Map<ScheduleType, Set<LocalDate>> = emptyMap(),
    val rangeAnchor: LocalDate? = null,
    val history: List<DraftSnapshot> = emptyList(),
) {
    val selected: Set<LocalDate> get() = selections[type].orEmpty()
    val baseline: Set<LocalDate> get() = baselines[type].orEmpty()
    val canUndo: Boolean get() = history.isNotEmpty()
    val hasUnsavedChanges: Boolean
        get() = ScheduleType.entries.any { selections[it].orEmpty() != baselines[it].orEmpty() }
    val canSave: Boolean get() = hasUnsavedChanges
    val selectedCount: Int get() = selected.size

    fun selectionFor(scheduleType: ScheduleType): Set<LocalDate> = selections[scheduleType].orEmpty()

    fun addedFor(scheduleType: ScheduleType): Set<LocalDate> =
        selections[scheduleType].orEmpty() - baselines[scheduleType].orEmpty()

    fun removedFor(scheduleType: ScheduleType): Set<LocalDate> =
        baselines[scheduleType].orEmpty() - selections[scheduleType].orEmpty()

    private fun snapshot() = DraftSnapshot(month, type, mode, selections, baselines, rangeAnchor)
    private fun remember(): ScheduleDraft = copy(history = history + snapshot())

    /**
     * Switching the active paint type only changes which type receives the next taps.
     * Unfinished edits for every other type stay in [selections].
     */
    fun changeType(newType: ScheduleType): ScheduleDraft =
        if (newType == type) this else remember().copy(type = newType, rangeAnchor = null)

    fun changeMode(newMode: SelectionMode): ScheduleDraft =
        if (newMode == mode) this else remember().copy(mode = newMode, rangeAnchor = null)

    fun previousMonth(): ScheduleDraft = copy(month = month.minusMonths(1))

    fun nextMonth(): ScheduleDraft = copy(month = month.plusMonths(1))

    /** Clears only the active type's selected dates; other types' pending edits are kept. */
    fun clearSelection(): ScheduleDraft {
        if (selected.isEmpty() && rangeAnchor == null) return this
        val nextSelections = selections + (type to emptySet<LocalDate>())
        return remember().copy(selections = nextSelections, rangeAnchor = null)
    }

    fun onDateClick(date: LocalDate): ScheduleDraft {
        if (date.month != month.month || date.year != month.year) {
            return copy(month = YearMonth.from(date)).onDateClick(date)
        }
        val current = selected
        return when (mode) {
            SelectionMode.SINGLE -> {
                val changed = remember()
                val next = if (date in current) current - date else current + date
                changed.copy(
                    selections = selections + (type to next),
                    rangeAnchor = null,
                )
            }

            SelectionMode.CONTINUOUS -> {
                if (rangeAnchor == null) {
                    remember().copy(
                        selections = selections + (type to (current + date)),
                        rangeAnchor = date,
                    )
                } else {
                    val start = minOf(rangeAnchor, date)
                    val end = maxOf(rangeAnchor, date)
                    val range = generateSequence(start) { it.plusDays(1) }
                        .takeWhile { !it.isAfter(end) }
                        .toSet()
                    remember().copy(
                        selections = selections + (type to (current + range)),
                        rangeAnchor = null,
                    )
                }
            }
        }
    }

    fun undo(): ScheduleDraft {
        val previous = history.lastOrNull() ?: return this
        return copy(
            month = previous.month,
            type = previous.type,
            mode = previous.mode,
            selections = previous.selections,
            baselines = previous.baselines,
            rangeAnchor = previous.rangeAnchor,
            history = history.dropLast(1),
        )
    }

    companion object {
        fun forMonth(
            month: YearMonth,
            existing: Map<ScheduleType, Set<LocalDate>> = emptyMap(),
            type: ScheduleType = ScheduleType.DUTY,
            mode: SelectionMode = SelectionMode.CONTINUOUS,
        ): ScheduleDraft {
            val normalized = ScheduleType.entries.associateWith { existing[it].orEmpty() }
            return ScheduleDraft(
                month = month,
                type = type,
                mode = mode,
                selections = normalized,
                baselines = normalized,
            )
        }
    }
}
