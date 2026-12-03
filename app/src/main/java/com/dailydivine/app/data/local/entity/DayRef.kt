package com.dailydivine.app.data.local.entity

/** A row's day number and reference line only: enough to decide which rows can be the daily verse (see DailyRotation). */
data class DayRef(val dayNumber: Int, val sourceReference: String)
