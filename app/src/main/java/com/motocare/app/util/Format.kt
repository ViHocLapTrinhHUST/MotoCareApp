package com.motocare.app.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val usLocale: Locale = Locale.US
private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", usLocale)

fun formatNumber(value: Number): String = NumberFormat.getNumberInstance(usLocale).format(value)

fun Long.toMoney(): String = "$${formatNumber(this)}"

fun Int.toKm(): String = "${formatNumber(this)} km"

fun LocalDate.toDisplay(): String = format(dateFormatter)

fun Long.epochDayToDisplay(): String = LocalDate.ofEpochDay(this).toDisplay()

/** Giữ lại chữ số, tối đa [maxLength] ký tự — dùng cho ô nhập số. */
fun String.digitsOnly(maxLength: Int = 12): String = filter { it.isDigit() }.take(maxLength)

const val MILLIS_PER_DAY = 86_400_000L
