package com.example.monitoringprosesproduksimanufaktur.domain.enums

enum class MachineStatus(val displayName: String) {
    RUNNING("RUNNING"),
    STOP("STOP"),
    PROBLEM("PROBLEM"),
    MAINTENANCE("MAINTENANCE");

    companion object {
        fun fromString(value: String?): MachineStatus = when (value?.uppercase()) {
            "STOP" -> STOP
            "PROBLEM" -> PROBLEM
            "MAINTENANCE" -> MAINTENANCE
            else -> RUNNING
        }
    }
}

enum class LineStatus(val displayName: String) {
    ACHIEVED("ACHIEVED"),
    ON_PROGRESS("ON PROGRESS"),
    BEHIND_TARGET("BEHIND TARGET");

    companion object {
        fun fromString(value: String?): LineStatus = when (value?.uppercase()?.replace("_", " ")) {
            "ACHIEVED" -> ACHIEVED
            "BEHIND TARGET" -> BEHIND_TARGET
            else -> ON_PROGRESS
        }
    }
}

enum class ProblemStatus(val displayName: String) {
    OPEN("OPEN"),
    IN_PROGRESS("IN PROGRESS"),
    RESOLVED("RESOLVED");

    companion object {
        fun fromString(value: String?): ProblemStatus = when (value?.uppercase()?.replace("_", " ")) {
            "IN PROGRESS" -> IN_PROGRESS
            "RESOLVED" -> RESOLVED
            else -> OPEN
        }
    }
}

enum class ProblemImpact(val displayName: String) {
    STOP_PRODUCTION("Stop Produksi"),
    REDUCED_SPEED("Reduced Speed"),
    MINOR("Minor");

    companion object {
        fun fromString(value: String?): ProblemImpact = when (value?.uppercase()?.replace(" ", "_")) {
            "STOP_PRODUKSI", "STOP_PRODUCTION" -> STOP_PRODUCTION
            "REDUCED_SPEED" -> REDUCED_SPEED
            else -> MINOR
        }
    }
}

enum class ProblemCategory(val displayName: String) {
    ELECTRICAL("Electrical"),
    MECHANICAL("Mechanical"),
    SENSOR("Sensor"),
    QUALITY("Quality"),
    OTHER("Other");

    companion object {
        fun fromString(value: String?): ProblemCategory = when (value?.uppercase()) {
            "ELECTRICAL" -> ELECTRICAL
            "MECHANICAL" -> MECHANICAL
            "SENSOR" -> SENSOR
            "QUALITY" -> QUALITY
            else -> OTHER
        }
    }
}

enum class Role(val displayName: String, val roleTitle: String, val taskDescription: String) {
    OPERATOR("Operator", "Operator", "Input produksi dan lapor problem"),
    LEADER("Leader", "Leader", "Input produksi, rekap, dan pantau line"),
    TECHNICIAN("Teknisi", "Teknisi", "Tangani problem dan ubah status"),
    SUPERVISOR("Supervisor", "Supervisor", "Pantau seluruh line dan histori");

    companion object {
        fun fromString(value: String?): Role = when (value?.uppercase()) {
            "OPERATOR" -> OPERATOR
            "LEADER" -> LEADER
            "TEKNISI", "TECHNICIAN" -> TECHNICIAN
            "SUPERVISOR" -> SUPERVISOR
            else -> SUPERVISOR
        }
    }
}

enum class Permission {
    INPUT_PRODUCTION,
    RECAP,
    UPDATE_PROBLEM,
    SET_MAINTENANCE,
    DELETE_PROBLEM,
    EDIT_OWN_PRODUCTION,
    DELETE_OWN_PRODUCTION
}

fun can(role: Role, permission: Permission): Boolean = when (permission) {
    Permission.INPUT_PRODUCTION -> role in setOf(Role.OPERATOR, Role.LEADER)
    Permission.RECAP -> role in setOf(Role.LEADER, Role.SUPERVISOR)
    Permission.UPDATE_PROBLEM -> role in setOf(Role.TECHNICIAN, Role.SUPERVISOR)
    Permission.SET_MAINTENANCE -> role in setOf(Role.TECHNICIAN, Role.SUPERVISOR)
    Permission.DELETE_PROBLEM -> role == Role.SUPERVISOR
    Permission.EDIT_OWN_PRODUCTION -> role in setOf(Role.OPERATOR, Role.LEADER, Role.SUPERVISOR)
    Permission.DELETE_OWN_PRODUCTION -> role in setOf(Role.OPERATOR, Role.LEADER, Role.SUPERVISOR)
}
