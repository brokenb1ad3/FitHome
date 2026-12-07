package vn.fithome.app.ui.common

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object Dates {
    private val zone = ZoneId.systemDefault()
    private val dayMonth = DateTimeFormatter.ofPattern("dd/MM")
    private val full = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy")

    fun dayMonth(iso: String): String = runCatching { Instant.parse(iso).atZone(zone).format(dayMonth) }.getOrDefault("")
    fun full(iso: String): String = runCatching { Instant.parse(iso).atZone(zone).format(full) }.getOrDefault("")

    /** 1 = Thứ 2 ... 7 = Chủ nhật */
    fun todayDayOfWeek(): Int = java.time.LocalDate.now().dayOfWeek.value

    fun clock(totalSeconds: Int): String {
        val s = totalSeconds.coerceAtLeast(0)
        return "%02d:%02d".format(s / 60, s % 60)
    }
}
