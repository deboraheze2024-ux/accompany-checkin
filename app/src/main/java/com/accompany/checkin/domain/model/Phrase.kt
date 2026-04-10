package com.accompany.checkin.domain.model

data class Phrase(
    val id: Long = 0,
    val title: String? = null,
    val content: String,
    val example: String? = null,
    val category: PhraseCategory,
    val source: String? = null,
    val isActive: Boolean = true
)

enum class PhraseCategory(val displayName: String, val description: String) {
    ENCOURAGE("鼓励", "描述式鼓励话术"),
    EMOTION("情绪冲突", "处理情绪冲突四步法"),
    ADULT_MISTAKE("大人犯错", "矫正错误的三个R"),
    CHILD_MISTAKE("孩子犯错", "启发式提问");

    companion object {
        fun fromString(value: String): PhraseCategory {
            return entries.find { it.name == value } ?: ENCOURAGE
        }
    }
}
