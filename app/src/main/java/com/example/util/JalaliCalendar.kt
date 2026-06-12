package com.example.util

import java.util.Calendar

object JalaliCalendar {
    data class JalaliDate(val year: Int, val month: Int, val day: Int) {
        override fun toString(): String {
            return String.format(java.util.Locale.US, "%04d/%02d/%02d", year, month, day)
        }
        
        fun toPersianNumbers(): String {
            return toString().toPersianDigits()
        }
    }

    private val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    private val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        var gY = gy
        var gM = gm
        var gD = gd

        var gDayNo = 365 * (gY - 1600) + (gY - 1597) / 4 - (gY - 1501) / 100 + (gY - 1501) / 400
        for (i in 0 until gM - 1) {
            gDayNo += gDaysInMonth[i]
        }
        if (gM > 2 && ((gY % 4 == 0 && gY % 100 != 0) || (gY % 400 == 0))) {
            gDayNo++
        }
        gDayNo += gD - 1

        var jDayNo = gDayNo - 79

        val jNP = jDayNo / 12053
        jDayNo %= 12053

        var jY = 979 + 33 * jNP + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jY += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var jM = 0
        var i = 0
        while (i < 11 && jDayNo >= jDaysInMonth[i]) {
            jDayNo -= jDaysInMonth[i]
            i++
        }
        jM = i + 1
        val jD = jDayNo + 1

        return JalaliDate(jY, jM, jD)
    }

    fun fromTimestamp(timestamp: Long): JalaliDate {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun format(timestamp: Long, includeTime: Boolean = false): String {
        val jalali = fromTimestamp(timestamp)
        if (!includeTime) return jalali.toPersianNumbers()

        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        val hour = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.HOUR_OF_DAY))
        val minute = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.MINUTE))
        return "${jalali.toPersianNumbers()} $hour:$minute".toPersianDigits()
    }
}

// Extension to convert standard digits to Persian (Farsi) digits
fun String.toPersianDigits(): String {
    var out = ""
    for (ch in this) {
        val unicode = when (ch) {
            '0' -> '۰'
            '1' -> '۱'
            '2' -> '۲'
            '3' -> '۳'
            '4' -> '۴'
            '5' -> '۵'
            '6' -> '۶'
            '7' -> '۷'
            '8' -> '۸'
            '9' -> '۹'
            else -> ch
        }
        out += unicode
    }
    return out
}
