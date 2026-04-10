package com.accompany.checkin.domain.model

data class Phase(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val status: PhaseStatus = PhaseStatus.PENDING,
    val sortOrder: Int = 0,
    val startDate: String? = null,
    val targetWeeks: Int? = null,
    val actions: List<String> = emptyList()
)

enum class PhaseStatus(val displayName: String) {
    PENDING("待开始"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成");

    companion object {
        fun fromString(value: String): PhaseStatus {
            return entries.find { it.name == value } ?: PENDING
        }
    }
}
