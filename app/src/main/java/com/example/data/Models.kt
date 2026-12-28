package com.example.data

enum class SafeMode {
    WELCOME,
    ENTER_PASSWORD,
    ACCESS_GRANTED,
    ACCESS_DENIED,
    SECURITY_ALERT,
    SYSTEM_LOCKED,
    ADMIN_RECOVERY,
    SAFE_UNLOCKED,
    CHANGE_OLD_PIN,
    CHANGE_NEW_PIN,
    CHANGE_CONFIRM_PIN,
    PASSWORD_CHANGED,
    INVALID_INPUT
}

data class LcdScreenSpec(
    val id: Int,
    val titleFa: String,
    val titleEn: String,
    val line1: String,
    val line2: String,
    val conditionFa: String,
    val durationFa: String,
    val nextEventFa: String
)

data class CpuTelemetry(
    val portA: Int = 0x20, // LCD Data bus D0-D7
    val portB: Int = 0x08, // PB3=Red LED ON (locked), PB4=Green OFF, PB5=Buzzer OFF, PB6=Solenoid OFF
    val portC: Int = 0xFF, // Lower PC0-PC3 rows, Upper PC4-PC7 cols (pull-up high)
    val ctrlWord: Int = 0x88,
    val ax: Int = 0x0088,
    val bx: Int = 0x0003,
    val cx: Int = 0x0004,
    val si: Int = 0x0000,
    val activeSubroutine: String = "INIT_SYSTEM",
    val lastKey: String = "-",
    val lastPortOp: String = "OUT 86H, 88H"
) {
    val redLedOn: Boolean get() = (portB and 0b0000_1000) != 0
    val greenLedOn: Boolean get() = (portB and 0b0001_0000) != 0
    val buzzerOn: Boolean get() = (portB and 0b0010_0000) != 0
    val solenoidUnlocked: Boolean get() = (portB and 0b0100_0000) != 0
    val alertStrobeOn: Boolean get() = (portB and 0b1000_0000) != 0
}

data class EventLogEntry(
    val id: Long,
    val timeLabel: String,
    val message: String,
    val isError: Boolean = false,
    val isSuccess: Boolean = false
)

data class SafeUiState(
    val mode: SafeMode = SafeMode.WELCOME,
    val lcdLine1: String = "SMART DIGI SAFE ",
    val lcdLine2: String = "A:PIN B:CHG D:LK",
    val lcdScreenId: Int = 1,
    val inputBuffer: String = "",
    val storedPassword: String = "1234",
    val pendingNewPassword: String = "",
    val failedAttempts: Int = 0,
    val maxAttempts: Int = 3,
    val isUnlocked: Boolean = false,
    val isSecurityLocked: Boolean = false,
    val isMuted: Boolean = false,
    val activePressedKey: String? = null,
    val telemetry: CpuTelemetry = CpuTelemetry(),
    val eventLog: List<EventLogEntry> = emptyList()
) {
    val triesLeft: Int get() = (maxAttempts - failedAttempts).coerceAtLeast(0)
}

data class WiringRow(
    val col1: String,
    val col2: String,
    val col3: String,
    val col4: String = ""
)

data class ComponentItem(
    val name: String,
    val model: String,
    val qty: String,
    val role: String,
    val proteusCompatible: String
)

data class ProteusStep(
    val number: Int,
    val title: String,
    val details: String,
    val tip: String = ""
)

data class SubroutineDoc(
    val name: String,
    val purpose: String,
    val inputs: String,
    val outputs: String,
    val registers: String,
    val callsAndCallers: String
)

enum class TestStatus {
    NOT_RUN,
    PASSED,
    FAILED
}

data class TestCaseItem(
    val id: Int,
    val title: String,
    val objective: String,
    val input: String,
    val steps: String,
    val expected: String,
    val criterion: String,
    val quickHint: String
)

data class ReportSection(
    val badge: String,
    val title: String,
    val body: String
)

data class PresentationSlide(
    val number: Int,
    val title: String,
    val subtitle: String,
    val bullets: List<String>,
    val visualTag: String = ""
)

data class DefenseQa(
    val id: Int,
    val category: String,
    val question: String,
    val answer: String
)
