package com.example.monitoringprosesproduksimanufaktur.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Pending
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.monitoringprosesproduksimanufaktur.domain.enums.LineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.MachineStatus
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemImpact
import com.example.monitoringprosesproduksimanufaktur.domain.enums.ProblemStatus

data class StatusUiInfo(
    val color: Color,
    val containerColor: Color,
    val icon: ImageVector,
    val label: String
)

fun getMachineStatusUi(status: MachineStatus): StatusUiInfo = when (status) {
    MachineStatus.RUNNING -> StatusUiInfo(
        color = Success,
        containerColor = SuccessContainer,
        icon = Icons.Outlined.PlayCircle,
        label = "RUNNING"
    )
    MachineStatus.STOP -> StatusUiInfo(
        color = Error,
        containerColor = ErrorContainer,
        icon = Icons.Outlined.StopCircle,
        label = "CRITICAL"
    )
    MachineStatus.PROBLEM -> StatusUiInfo(
        color = Warning,
        containerColor = WarningContainer,
        icon = Icons.Outlined.Warning,
        label = "WARNING"
    )
    MachineStatus.MAINTENANCE -> StatusUiInfo(
        color = Neutral,
        containerColor = NeutralContainer,
        icon = Icons.Outlined.Build,
        label = "MAINTENANCE"
    )
}

fun getLineStatusUi(status: LineStatus): StatusUiInfo = when (status) {
    LineStatus.ACHIEVED -> StatusUiInfo(
        color = Success,
        containerColor = SuccessContainer,
        icon = Icons.Outlined.CheckCircle,
        label = "ACHIEVED"
    )
    LineStatus.ON_PROGRESS -> StatusUiInfo(
        color = Info,
        containerColor = InfoContainer,
        icon = Icons.Outlined.Pending,
        label = "ON PROGRESS"
    )
    LineStatus.BEHIND_TARGET -> StatusUiInfo(
        color = Error,
        containerColor = ErrorContainer,
        icon = Icons.AutoMirrored.Outlined.TrendingDown,
        label = "BEHIND TARGET"
    )
}

fun getProblemStatusUi(status: ProblemStatus): StatusUiInfo = when (status) {
    ProblemStatus.OPEN -> StatusUiInfo(
        color = Error,
        containerColor = ErrorContainer,
        icon = Icons.Outlined.Error,
        label = "OPEN"
    )
    ProblemStatus.IN_PROGRESS -> StatusUiInfo(
        color = Warning,
        containerColor = WarningContainer,
        icon = Icons.Outlined.Schedule,
        label = "IN PROGRESS"
    )
    ProblemStatus.PENDING_APPROVAL -> StatusUiInfo(
        color = Warning, containerColor = WarningContainer,
        icon = Icons.Outlined.Pending, label = "PENDING APPROVAL"
    )
    ProblemStatus.CLOSED -> StatusUiInfo(
        color = Success, containerColor = SuccessContainer,
        icon = Icons.Outlined.TaskAlt, label = "CLOSED"
    )
    ProblemStatus.REJECTED -> StatusUiInfo(
        color = Error, containerColor = ErrorContainer,
        icon = Icons.Outlined.Block, label = "REJECTED"
    )
    ProblemStatus.RESOLVED -> StatusUiInfo(
        color = Success,
        containerColor = SuccessContainer,
        icon = Icons.Outlined.TaskAlt,
        label = "RESOLVED"
    )
}

fun getImpactUi(impact: ProblemImpact): StatusUiInfo = when (impact) {
    ProblemImpact.STOP_PRODUCTION -> StatusUiInfo(
        color = Error,
        containerColor = ErrorContainer,
        icon = Icons.Outlined.Block,
        label = "Stop Produksi"
    )
    ProblemImpact.REDUCED_SPEED -> StatusUiInfo(
        color = Warning,
        containerColor = WarningContainer,
        icon = Icons.Outlined.Speed,
        label = "Reduced Speed"
    )
    ProblemImpact.MINOR -> StatusUiInfo(
        color = Neutral,
        containerColor = NeutralContainer,
        icon = Icons.Outlined.Info,
        label = "Minor"
    )
}
