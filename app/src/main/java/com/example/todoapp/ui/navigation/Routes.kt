package com.example.todoapp.ui.navigation

object Routes {
    const val ONBOARDING  = "onboarding"
    const val TASK_LIST   = "task_list"
    const val SCRATCH_PAD = "scratch_pad"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val ORGANIZE    = "organize"
    const val IMPORT      = "import"
    const val WORK        = "work"
    const val REVIEW      = "review"

    fun taskDetail(taskId: String) = "task_detail/$taskId"
}
