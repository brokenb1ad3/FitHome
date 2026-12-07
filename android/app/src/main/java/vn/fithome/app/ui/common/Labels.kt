package vn.fithome.app.ui.common

import androidx.annotation.StringRes
import vn.fithome.app.R

/** Chuyển mã từ server sang nhãn tiếng Việt trong strings.xml. */
object Labels {
    val goals = listOf("lose_weight", "build_muscle", "endurance", "maintain")
    val muscles = listOf("abs", "chest", "legs", "glutes", "shoulders", "back", "arms", "fullbody")
    val equipments = listOf("none", "dumbbell", "band")
    val feelings = listOf("easy", "ok", "hard")

    @StringRes fun goal(code: String) = when (code) {
        "lose_weight" -> R.string.goal_lose_weight
        "build_muscle" -> R.string.goal_build_muscle
        "endurance" -> R.string.goal_endurance
        else -> R.string.goal_maintain
    }

    @StringRes fun goalDesc(code: String) = when (code) {
        "lose_weight" -> R.string.goal_lose_weight_desc
        "build_muscle" -> R.string.goal_build_muscle_desc
        "endurance" -> R.string.goal_endurance_desc
        else -> R.string.goal_maintain_desc
    }

    @StringRes fun level(level: Int) = when (level) {
        1 -> R.string.level_1
        2 -> R.string.level_2
        else -> R.string.level_3
    }

    @StringRes fun levelDesc(level: Int) = when (level) {
        1 -> R.string.level_1_desc
        2 -> R.string.level_2_desc
        else -> R.string.level_3_desc
    }

    @StringRes fun muscle(code: String) = when (code) {
        "abs" -> R.string.muscle_abs
        "chest" -> R.string.muscle_chest
        "legs" -> R.string.muscle_legs
        "glutes" -> R.string.muscle_glutes
        "shoulders" -> R.string.muscle_shoulders
        "back" -> R.string.muscle_back
        "arms" -> R.string.muscle_arms
        else -> R.string.muscle_fullbody
    }

    @StringRes fun equipment(code: String) = when (code) {
        "dumbbell" -> R.string.equipment_dumbbell
        "band" -> R.string.equipment_band
        else -> R.string.equipment_none
    }

    @StringRes fun feeling(code: String) = when (code) {
        "easy" -> R.string.feeling_easy
        "hard" -> R.string.feeling_hard
        else -> R.string.feeling_ok
    }

    @StringRes fun phase(code: String) = when (code) {
        "warmup" -> R.string.phase_warmup
        "cooldown" -> R.string.phase_cooldown
        else -> R.string.phase_main
    }

    @StringRes fun dayShort(dayOfWeek: Int) = when (dayOfWeek) {
        1 -> R.string.day_short_1
        2 -> R.string.day_short_2
        3 -> R.string.day_short_3
        4 -> R.string.day_short_4
        5 -> R.string.day_short_5
        6 -> R.string.day_short_6
        else -> R.string.day_short_7
    }

    @StringRes fun dayLong(dayOfWeek: Int) = when (dayOfWeek) {
        1 -> R.string.day_long_1
        2 -> R.string.day_long_2
        3 -> R.string.day_long_3
        4 -> R.string.day_long_4
        5 -> R.string.day_long_5
        6 -> R.string.day_long_6
        else -> R.string.day_long_7
    }
}
