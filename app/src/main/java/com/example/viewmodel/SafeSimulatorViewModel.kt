package com.example.viewmodel

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CpuTelemetry
import com.example.data.EventLogEntry
import com.example.data.SafeMode
import com.example.data.SafePreferences
import com.example.data.SafeUiState
import com.example.data.TestStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SafeSimulatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = SafePreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(SafeUiState())
    val uiState: StateFlow<SafeUiState> = _uiState.asStateFlow()

    val testStatuses: StateFlow<Map<Int, TestStatus>> = prefs.testResultsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private var transientJob: Job? = null
    private var keyFlashJob: Job? = null
    private var buzzerJob: Job? = null
    private var logCounter = 1L
    private var toneGenerator: ToneGenerator? = null

    private companion object {
        const val ADMIN_CODE = "9999"
        const val BIT_RED = 0b0000_1000
        const val BIT_GREEN = 0b0001_0000
        const val BIT_BUZZER = 0b0010_0000
        const val BIT_SOLENOID = 0b0100_0000
        const val BIT_ALERT = 0b1000_0000
    }

    init {
        viewModelScope.launch {
            prefs.storedPinFlow.collect { savedPin ->
                _uiState.update { it.copy(storedPassword = savedPin) }
            }
        }
        viewModelScope.launch {
            prefs.isMutedFlow.collect { muted ->
                _uiState.update { it.copy(isMuted = muted) }
            }
        }
        addLog("INIT_SYSTEM اجرا شد (OUT 86H, 88H) — رمز پیش‌فرض: 1234", isSuccess = false)
        toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
    }

    override fun onCleared() {
        super.onCleared()
        toneGenerator?.release()
        toneGenerator = null
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        _uiState.update { it.copy(isMuted = next) }
        viewModelScope.launch { prefs.saveMuted(next) }
    }

    fun updateTestStatus(testId: Int, status: TestStatus) {
        viewModelScope.launch {
            prefs.saveTestStatus(testId, status, testStatuses.value)
        }
    }

    fun resetAllTestStatuses() {
        viewModelScope.launch { prefs.clearAllTestStatuses() }
    }

    fun onKeyPress(key: String) {
        val keyCoords = keypadPortCValue(key)
        flashKey(key, keyCoords)

        val state = _uiState.value
        if (state.mode in setOf(
                SafeMode.ACCESS_GRANTED,
                SafeMode.ACCESS_DENIED,
                SafeMode.SECURITY_ALERT,
                SafeMode.PASSWORD_CHANGED,
                SafeMode.INVALID_INPUT
            )
        ) {
            return
        }

        when (state.mode) {
            SafeMode.WELCOME -> handleWelcomeKey(key)
            SafeMode.SAFE_UNLOCKED -> handleUnlockedKey(key)
            SafeMode.SYSTEM_LOCKED -> handleLockedKey(key)
            SafeMode.ENTER_PASSWORD,
            SafeMode.CHANGE_OLD_PIN,
            SafeMode.CHANGE_NEW_PIN,
            SafeMode.CHANGE_CONFIRM_PIN,
            SafeMode.ADMIN_RECOVERY -> handlePinEntryKey(key)
            else -> Unit
        }
    }

    fun hardwareReset() {
        transientJob?.cancel()
        buzzerJob?.cancel()
        _uiState.update {
            it.copy(
                mode = SafeMode.WELCOME,
                lcdLine1 = "SMART DIGI SAFE ",
                lcdLine2 = "A:PIN B:CHG D:LK",
                lcdScreenId = 1,
                inputBuffer = "",
                pendingNewPassword = "",
                failedAttempts = 0,
                isUnlocked = false,
                isSecurityLocked = false,
                telemetry = it.telemetry.copy(
                    portA = 0x53, // 'S'
                    portB = BIT_RED,
                    portC = 0xFF,
                    ax = 0x0088,
                    bx = 0x0003,
                    cx = 0x0004,
                    si = 0x0000,
                    activeSubroutine = "RESET_SYSTEM",
                    lastKey = "RST",
                    lastPortOp = "OUT 82H, 08H"
                )
            )
        }
        playBeep(1)
        addLog("پالس RESET سخت‌افزاری اعمال شد — سیستم در وضعیت ایمن قفل است")
    }

    private fun handleWelcomeKey(key: String) {
        when (key) {
            "A" -> {
                playBeep(1)
                val tries = _uiState.value.triesLeft
                _uiState.update {
                    it.copy(
                        mode = SafeMode.ENTER_PASSWORD,
                        inputBuffer = "",
                        lcdScreenId = 2,
                        lcdLine1 = "ENTER PASSWORD: ",
                        lcdLine2 = "____ [TRY:$tries/3]  ",
                        telemetry = it.telemetry.copy(
                            activeSubroutine = "READ_PASSWORD",
                            portA = 0xC0,
                            ax = 0x0041,
                            cx = 0x0000,
                            lastPortOp = "OUT 80H, C0H"
                        )
                    )
                }
                addLog("ورود به حالت دریافت رمز (تلاش باقی‌مانده: $tries)")
            }
            "B" -> {
                playBeep(1)
                _uiState.update {
                    it.copy(
                        mode = SafeMode.CHANGE_OLD_PIN,
                        inputBuffer = "",
                        pendingNewPassword = "",
                        lcdScreenId = 8,
                        lcdLine1 = "ENTER OLD PIN:  ",
                        lcdLine2 = "____            ",
                        telemetry = it.telemetry.copy(
                            activeSubroutine = "CHANGE_PASSWORD",
                            portA = 0x01,
                            ax = 0x0042,
                            cx = 0x0000,
                            lastPortOp = "OUT 80H, 01H"
                        )
                    )
                }
                addLog("شروع فرآیند تغییر رمز — انتظار برای رمز قبلی")
            }
            "D" -> {
                playBeep(1)
                addLog("گاوصندوق هم‌اکنون قفل است (SAFE_STATE = 0)")
            }
            else -> {
                playBeep(2)
            }
        }
    }

    private fun handleUnlockedKey(key: String) {
        when (key) {
            "D" -> {
                playBeep(1)
                _uiState.update {
                    it.copy(
                        mode = SafeMode.WELCOME,
                        isUnlocked = false,
                        inputBuffer = "",
                        lcdScreenId = 1,
                        lcdLine1 = "SMART DIGI SAFE ",
                        lcdLine2 = "A:PIN B:CHG D:LK",
                        telemetry = it.telemetry.copy(
                            portB = BIT_RED,
                            activeSubroutine = "CLOSE_SAFE",
                            lastPortOp = "OUT 82H, 08H"
                        )
                    )
                }
                addLog("گاوصندوق قفل شد (LED قرمز روشن، Solenoid خاموش)")
            }
            "B" -> {
                playBeep(1)
                _uiState.update {
                    it.copy(
                        mode = SafeMode.CHANGE_OLD_PIN,
                        inputBuffer = "",
                        pendingNewPassword = "",
                        lcdScreenId = 8,
                        lcdLine1 = "ENTER OLD PIN:  ",
                        lcdLine2 = "____            ",
                        telemetry = it.telemetry.copy(
                            activeSubroutine = "CHANGE_PASSWORD",
                            lastPortOp = "OUT 80H, 01H"
                        )
                    )
                }
                addLog("شروع تغییر رمز از حالت باز")
            }
            else -> playBeep(2)
        }
    }

    private fun handleLockedKey(key: String) {
        if (key == "*") {
            playBeep(1)
            _uiState.update {
                it.copy(
                    mode = SafeMode.ADMIN_RECOVERY,
                    inputBuffer = "",
                    lcdScreenId = 6,
                    lcdLine1 = "ADMIN RECOVERY: ",
                    lcdLine2 = "____            ",
                    telemetry = it.telemetry.copy(
                        activeSubroutine = "SECURITY_LOCKOUT",
                        lastPortOp = "OUT 80H, C0H"
                    )
                )
            }
            addLog("حالت بازیابی ادمین فعال شد — کد 9999# را وارد کنید")
        } else {
            playBeep(2)
            addLog("دسترسی مسدود است! ابتدا * را برای بازیابی بزنید", isError = true)
        }
    }

    private fun handlePinEntryKey(key: String) {
        val state = _uiState.value
        when {
            key == "C" -> {
                playBeep(1)
                val line2 = if (state.mode == SafeMode.ENTER_PASSWORD) {
                    "____ [TRY:${state.triesLeft}/3]  "
                } else if (state.mode == SafeMode.CHANGE_NEW_PIN) {
                    "____ (4 DIGITS) "
                } else {
                    "____            "
                }
                _uiState.update {
                    it.copy(
                        inputBuffer = "",
                        lcdLine2 = line2,
                        telemetry = it.telemetry.copy(
                            cx = 0x0000,
                            activeSubroutine = "READ_PASSWORD",
                            lastPortOp = "OUT 80H, C0H"
                        )
                    )
                }
                addLog("بافر ورودی پاک شد (کلید C)")
            }

            key == "#" -> submitPin(state)

            key.length == 1 && key[0] in '0'..'9' -> {
                if (state.inputBuffer.length < 4) {
                    playBeep(1)
                    val newBuf = state.inputBuffer + key
                    val stars = "*".repeat(newBuf.length) + "_".repeat(4 - newBuf.length)
                    val line2 = when (state.mode) {
                        SafeMode.ENTER_PASSWORD -> "$stars [TRY:${state.triesLeft}/3]  "
                        SafeMode.CHANGE_NEW_PIN -> "$stars (4 DIGITS) "
                        else -> "$stars            "
                    }
                    _uiState.update {
                        it.copy(
                            inputBuffer = newBuf,
                            lcdLine2 = line2,
                            telemetry = it.telemetry.copy(
                                portA = '*'.code,
                                ax = key[0].code,
                                cx = newBuf.length,
                                si = newBuf.length,
                                activeSubroutine = "READ_PASSWORD",
                                lastPortOp = "OUT 80H, 2AH ('*')"
                            )
                        )
                    }
                } else {
                    playBeep(2)
                }
            }

            else -> {
                playBeep(2)
                addLog("کلید نامعتبر «$key» رد شد (فقط ارقام ۰ تا ۹ مجاز است)", isError = true)
            }
        }
    }

    private fun submitPin(state: SafeUiState) {
        val entered = state.inputBuffer
        if (entered.length != 4) {
            showInvalidInput(
                returnMode = when (state.mode) {
                    SafeMode.ADMIN_RECOVERY -> SafeMode.SYSTEM_LOCKED
                    else -> if (state.isUnlocked) SafeMode.SAFE_UNLOCKED else SafeMode.WELCOME
                },
                reason = "رمز ناقص (${entered.length} رقم وارد شد؛ ۴ رقم الزامی است)"
            )
            return
        }

        when (state.mode) {
            SafeMode.ENTER_PASSWORD -> {
                if (entered == state.storedPassword) {
                    triggerAccessGranted()
                } else {
                    triggerWrongPassword()
                }
            }

            SafeMode.CHANGE_OLD_PIN -> {
                if (entered == state.storedPassword) {
                    playBeep(1)
                    _uiState.update {
                        it.copy(
                            mode = SafeMode.CHANGE_NEW_PIN,
                            inputBuffer = "",
                            lcdScreenId = 9,
                            lcdLine1 = "ENTER NEW PIN:  ",
                            lcdLine2 = "____ (4 DIGITS) ",
                            telemetry = it.telemetry.copy(
                                activeSubroutine = "CHANGE_PASSWORD",
                                cx = 0
                            )
                        )
                    }
                    addLog("رمز قبلی تأیید شد — رمز جدید ۴ رقمی را وارد کنید", isSuccess = true)
                } else {
                    showInvalidInput(
                        returnMode = if (state.isUnlocked) SafeMode.SAFE_UNLOCKED else SafeMode.WELCOME,
                        reason = "رمز قبلی اشتباه بود — تغییر رمز لغو شد"
                    )
                }
            }

            SafeMode.CHANGE_NEW_PIN -> {
                playBeep(1)
                _uiState.update {
                    it.copy(
                        mode = SafeMode.CHANGE_CONFIRM_PIN,
                        pendingNewPassword = entered,
                        inputBuffer = "",
                        lcdScreenId = 10,
                        lcdLine1 = "CONFIRM NEW PIN:",
                        lcdLine2 = "____            ",
                        telemetry = it.telemetry.copy(
                            activeSubroutine = "CHANGE_PASSWORD",
                            cx = 0
                        )
                    )
                }
                addLog("رمز جدید دریافت شد — لطفاً برای تأیید دوباره وارد کنید")
            }

            SafeMode.CHANGE_CONFIRM_PIN -> {
                if (entered == state.pendingNewPassword) {
                    val savedPin = entered
                    viewModelScope.launch { prefs.savePin(savedPin) }
                    playBeep(3)
                    _uiState.update {
                        it.copy(
                            mode = SafeMode.PASSWORD_CHANGED,
                            storedPassword = savedPin,
                            pendingNewPassword = "",
                            inputBuffer = "",
                            lcdScreenId = 11,
                            lcdLine1 = "PASSWORD CHANGED",
                            lcdLine2 = " SAVED TO RAM   ",
                            telemetry = it.telemetry.copy(
                                activeSubroutine = "CHANGE_PASSWORD",
                                cx = 4,
                                lastPortOp = "REP MOVSB -> PASS"
                            )
                        )
                    }
                    addLog("رمز جدید با موفقیت ذخیره شد!", isSuccess = true)
                    scheduleReturn(1700L) {
                        returnToIdle(state.isUnlocked)
                    }
                } else {
                    showInvalidInput(
                        returnMode = if (state.isUnlocked) SafeMode.SAFE_UNLOCKED else SafeMode.WELCOME,
                        reason = "عدم تطابق رمز جدید با تأیید آن — رمز قبلی حفظ شد"
                    )
                }
            }

            SafeMode.ADMIN_RECOVERY -> {
                if (entered == ADMIN_CODE) {
                    hardwareReset()
                    addLog("کد ادمین تأیید شد — سیستم از Security Lockout بازیابی شد", isSuccess = true)
                } else {
                    playBeep(3)
                    pulseBuzzerBit(isAlert = true, durationMs = 700L)
                    _uiState.update {
                        it.copy(
                            mode = SafeMode.SYSTEM_LOCKED,
                            inputBuffer = "",
                            lcdScreenId = 6,
                            lcdLine1 = " SYSTEM LOCKED! ",
                            lcdLine2 = "*:ADMIN RECOVERY",
                            telemetry = it.telemetry.copy(
                                activeSubroutine = "SECURITY_LOCKOUT",
                                portB = BIT_RED or BIT_ALERT,
                                lastPortOp = "OUT 82H, A8H"
                            )
                        )
                    }
                    addLog("کد بازیابی ادمین اشتباه بود! سیستم قفل باقی ماند", isError = true)
                }
            }

            else -> Unit
        }
    }

    private fun triggerAccessGranted() {
        transientJob?.cancel()
        playBeep(3)
        _uiState.update {
            it.copy(
                mode = SafeMode.ACCESS_GRANTED,
                failedAttempts = 0,
                isUnlocked = true,
                inputBuffer = "",
                lcdScreenId = 3,
                lcdLine1 = " ACCESS GRANTED ",
                lcdLine2 = "  SAFE OPENING  ",
                telemetry = it.telemetry.copy(
                    portB = BIT_GREEN or BIT_SOLENOID,
                    activeSubroutine = "OPEN_SAFE",
                    bx = 0x0003,
                    lastPortOp = "OUT 82H, 50H"
                )
            )
        }
        addLog("ACCESS GRANTED — رمز صحیح، LED سبز و Solenoid فعال شدند", isSuccess = true)
        scheduleReturn(1400L) {
            _uiState.update {
                it.copy(
                    mode = SafeMode.SAFE_UNLOCKED,
                    lcdScreenId = 7,
                    lcdLine1 = " SAFE UNLOCKED  ",
                    lcdLine2 = "B:CHG D:LOCK    ",
                    telemetry = it.telemetry.copy(
                        portB = BIT_GREEN or BIT_SOLENOID,
                        activeSubroutine = "OPEN_SAFE"
                    )
                )
            }
        }
    }

    private fun triggerWrongPassword() {
        transientJob?.cancel()
        val newFails = _uiState.value.failedAttempts + 1
        val triesLeft = (3 - newFails).coerceAtLeast(0)

        if (newFails >= 3) {
            playBeep(3)
            pulseBuzzerBit(isAlert = true, durationMs = 1500L)
            _uiState.update {
                it.copy(
                    mode = SafeMode.SECURITY_ALERT,
                    failedAttempts = newFails,
                    isSecurityLocked = true,
                    isUnlocked = false,
                    inputBuffer = "",
                    lcdScreenId = 5,
                    lcdLine1 = "!SECURITY ALERT!",
                    lcdLine2 = " ALARM ACTIVE!  ",
                    telemetry = it.telemetry.copy(
                        portB = BIT_RED or BIT_ALERT or BIT_BUZZER,
                        activeSubroutine = "SECURITY_LOCKOUT",
                        bx = 0x0000,
                        lastPortOp = "OUT 82H, A8H"
                    )
                )
            }
            addLog("سومین خطای متوالی! آژیر امنیتی و Lockout فعال شدند", isError = true)
            scheduleReturn(1900L) {
                _uiState.update {
                    it.copy(
                        mode = SafeMode.SYSTEM_LOCKED,
                        lcdScreenId = 6,
                        lcdLine1 = " SYSTEM LOCKED! ",
                        lcdLine2 = "*:ADMIN RECOVERY",
                        telemetry = it.telemetry.copy(
                            portB = BIT_RED or BIT_ALERT,
                            activeSubroutine = "SECURITY_LOCKOUT"
                        )
                    )
                }
            }
        } else {
            playBeep(2)
            pulseBuzzerBit(isAlert = false, durationMs = 450L)
            _uiState.update {
                it.copy(
                    mode = SafeMode.ACCESS_DENIED,
                    failedAttempts = newFails,
                    inputBuffer = "",
                    lcdScreenId = 4,
                    lcdLine1 = " ACCESS DENIED! ",
                    lcdLine2 = " TRIES LEFT: $triesLeft  ",
                    telemetry = it.telemetry.copy(
                        portB = BIT_RED or BIT_BUZZER,
                        activeSubroutine = "CHECK_PASSWORD",
                        bx = triesLeft,
                        lastPortOp = "OUT 82H, 28H"
                    )
                )
            }
            addLog("ACCESS DENIED — رمز اشتباه (تلاش باقی‌مانده: $triesLeft)", isError = true)
            scheduleReturn(1400L) {
                returnToIdle(false)
            }
        }
    }

    private fun showInvalidInput(returnMode: SafeMode, reason: String) {
        transientJob?.cancel()
        playBeep(2)
        pulseBuzzerBit(isAlert = false, durationMs = 350L)
        _uiState.update {
            it.copy(
                mode = SafeMode.INVALID_INPUT,
                inputBuffer = "",
                pendingNewPassword = "",
                lcdScreenId = 12,
                lcdLine1 = " INVALID INPUT! ",
                lcdLine2 = " TRY AGAIN...   ",
                telemetry = it.telemetry.copy(
                    activeSubroutine = "READ_PASSWORD",
                    portB = (if (it.isUnlocked) BIT_GREEN or BIT_SOLENOID else BIT_RED) or BIT_BUZZER
                )
            )
        }
        addLog(reason, isError = true)
        scheduleReturn(1300L) {
            when (returnMode) {
                SafeMode.SYSTEM_LOCKED -> _uiState.update {
                    it.copy(
                        mode = SafeMode.SYSTEM_LOCKED,
                        lcdScreenId = 6,
                        lcdLine1 = " SYSTEM LOCKED! ",
                        lcdLine2 = "*:ADMIN RECOVERY",
                        telemetry = it.telemetry.copy(
                            portB = BIT_RED or BIT_ALERT,
                            activeSubroutine = "SECURITY_LOCKOUT"
                        )
                    )
                }
                else -> returnToIdle(returnMode == SafeMode.SAFE_UNLOCKED)
            }
        }
    }

    private fun returnToIdle(unlocked: Boolean) {
        _uiState.update {
            if (unlocked) {
                it.copy(
                    mode = SafeMode.SAFE_UNLOCKED,
                    lcdScreenId = 7,
                    lcdLine1 = " SAFE UNLOCKED  ",
                    lcdLine2 = "B:CHG D:LOCK    ",
                    telemetry = it.telemetry.copy(
                        portB = BIT_GREEN or BIT_SOLENOID,
                        activeSubroutine = "OPEN_SAFE"
                    )
                )
            } else {
                it.copy(
                    mode = SafeMode.WELCOME,
                    lcdScreenId = 1,
                    lcdLine1 = "SMART DIGI SAFE ",
                    lcdLine2 = "A:PIN B:CHG D:LK",
                    telemetry = it.telemetry.copy(
                        portB = BIT_RED,
                        activeSubroutine = "DISPLAY_MENU"
                    )
                )
            }
        }
    }

    private fun scheduleReturn(delayMs: Long, action: () -> Unit) {
        transientJob?.cancel()
        transientJob = viewModelScope.launch {
            delay(delayMs)
            action()
        }
    }

    private fun flashKey(key: String, portCVal: Int) {
        keyFlashJob?.cancel()
        _uiState.update {
            it.copy(
                activePressedKey = key,
                telemetry = it.telemetry.copy(
                    portC = portCVal,
                    lastKey = key,
                    lastPortOp = "IN AL, 84H -> ${portCVal.toString(16).uppercase().padStart(2, '0')}H"
                )
            )
        }
        keyFlashJob = viewModelScope.launch {
            delay(180L)
            _uiState.update {
                it.copy(
                    activePressedKey = null,
                    telemetry = it.telemetry.copy(portC = 0xFF)
                )
            }
        }
    }

    private fun pulseBuzzerBit(isAlert: Boolean, durationMs: Long) {
        buzzerJob?.cancel()
        buzzerJob = viewModelScope.launch {
            delay(durationMs)
            _uiState.update { state ->
                val basePortB = when {
                    state.isSecurityLocked -> BIT_RED or BIT_ALERT
                    state.isUnlocked -> BIT_GREEN or BIT_SOLENOID
                    else -> BIT_RED
                }
                state.copy(telemetry = state.telemetry.copy(portB = basePortB))
            }
        }
    }

    private fun playBeep(pattern: Int) {
        if (_uiState.value.isMuted) return
        val tg = toneGenerator ?: return
        viewModelScope.launch {
            runCatching {
                when (pattern) {
                    1 -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
                    2 -> {
                        tg.startTone(ToneGenerator.TONE_PROP_NACK, 130)
                        delay(160)
                        tg.startTone(ToneGenerator.TONE_PROP_NACK, 130)
                    }
                    3 -> {
                        tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
                    }
                }
            }
        }
    }

    private fun keypadPortCValue(key: String): Int {
        // Exact active-low Row (PC0..3) & Col (PC4..7) byte on Port C (84H)
        return when (key) {
            "1" -> 0xEE; "2" -> 0xDE; "3" -> 0xBE; "A" -> 0x7E
            "4" -> 0xED; "5" -> 0xDD; "6" -> 0xBD; "B" -> 0x7D
            "7" -> 0xEB; "8" -> 0xDB; "9" -> 0xBB; "C" -> 0x7B
            "*" -> 0xE7; "0" -> 0xD7; "#" -> 0xB7; "D" -> 0x77
            else -> 0xFF
        }
    }

    private fun addLog(message: String, isError: Boolean = false, isSuccess: Boolean = false) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val entry = EventLogEntry(
            id = logCounter++,
            timeLabel = time,
            message = message,
            isError = isError,
            isSuccess = isSuccess
        )
        _uiState.update { it.copy(eventLog = (listOf(entry) + it.eventLog).take(12)) }
    }
}
