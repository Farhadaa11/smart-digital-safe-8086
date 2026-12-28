package com.example.data

object AssemblySource {
    const val FILE_NAME = "Smart_Digital_Safe_Source.asm"

    val FULL_CODE: String = """
; ============================================================================
; PROJECT : SMART DIGITAL SAFE (Intel 8086 Microprocessor Lab)
; TITLE   : Design & Implementation of an Intelligent Digital Safe
; STUDENT : Farhad Alizehi (فرهاد علیزهی)
; PROF    : Dr. Majid Ghasemi (جناب آقای دکتر مجید قاسمی)
; COURSE  : Microprocessor Laboratory (آزمایشگاه ریزپردازنده)
; YEAR    : 1405-1406
; TARGET  : Intel 8086 (Minimum Mode) + Intel 8255 PPI + LCD 16x2 + 4x4 Keypad
; TOOL    : EMU8086 / MASM / TASM Compatible (Proteus 8 Simulation)
; ============================================================================
; I/O PORT ADDRESS MAP (8255 PPI, A0=0, M/IO'=0, A7..A3=10000b)
;   PORT_A  = 80H  (Output) -> LCD 16x2 Data Bus (D0..D7)
;   PORT_B  = 82H  (Output) -> PB0:RS, PB1:RW, PB2:E, PB3:RedLED,
;                              PB4:GreenLED, PB5:Buzzer, PB6:Solenoid, PB7:Alert
;   PORT_C  = 84H  (Split)  -> PC0..PC3: Keypad Rows (OUT, Active Low)
;                              PC4..PC7: Keypad Cols (IN, 10k Pull-up to +5V)
;   CTRL    = 86H  (Output) -> Control Word = 88H (1000_1000b)
; ============================================================================

.MODEL SMALL
.STACK 100H

; ---- Hardware Port Equates ----
PORT_A      EQU 80H         ; LCD D0..D7 (Output)
PORT_B      EQU 82H         ; Control & Actuators (Output)
PORT_C      EQU 84H         ; Keypad Lower=OUT (Rows), Upper=IN (Cols)
PORT_CTRL   EQU 86H         ; 8255 Control Register
PPI_CFG     EQU 88H         ; Mode 0: PA=OUT, PB=OUT, PC_LO=OUT, PC_HI=IN

; ---- Port B Bit Masks ----
LCD_RS      EQU 01H         ; PB0
LCD_RW      EQU 02H         ; PB1 (always 0 = write)
LCD_EN      EQU 04H         ; PB2
LED_RED     EQU 08H         ; PB3 (Locked / Denied)
LED_GREEN   EQU 10H         ; PB4 (Unlocked / Granted)
BUZZER_BIT  EQU 20H         ; PB5 (Active High via 2N2222)
SOLENOID    EQU 40H         ; PB6 (1 = Unlocked, 0 = Locked)
ALERT_STROBE EQU 80H        ; PB7 (Security Alarm Strobe)

; ---- Constants ----
PIN_LEN     EQU 4
MAX_TRIES   EQU 3

.DATA
    ; Password buffers in RAM Data Segment
    CURRENT_PASS    DB '1','2','3','4'      ; Default 4-digit PIN
    ADMIN_CODE      DB '9','9','9','9'      ; Recovery PIN for Security Lockout
    INPUT_BUF       DB PIN_LEN DUP(0)       ; User entered digits
    NEW_PASS_BUF    DB PIN_LEN DUP(0)       ; Temporary new PIN buffer
    CONF_PASS_BUF   DB PIN_LEN DUP(0)       ; Confirmation new PIN buffer

    ; System state variables
    FAIL_COUNT      DB 0                    ; Wrong attempt counter (0..3)
    SAFE_STATE      DB 0                    ; 0 = LOCKED, 1 = UNLOCKED
    LOCKOUT_FLAG    DB 0                    ; 0 = NORMAL, 1 = SECURITY LOCKOUT
    PORTB_SHADOW    DB LED_RED              ; Shadow register for Port B outputs

    ; Exact 16x2 LCD Messages (null-terminated)
    MSG_WEL_1       DB 'SMART DIGI SAFE ',0
    MSG_WEL_2       DB 'A:PIN B:CHG D:LK',0

    MSG_ENT_1       DB 'ENTER PASSWORD: ',0
    MSG_ENT_2       DB '____ [TRY:3/3]  ',0

    MSG_GRT_1       DB ' ACCESS GRANTED ',0
    MSG_GRT_2       DB '  SAFE OPENING  ',0

    MSG_DEN_1       DB ' ACCESS DENIED! ',0
    MSG_DEN_2       DB ' TRIES LEFT: 0  ',0

    MSG_ALR_1       DB '!SECURITY ALERT!',0
    MSG_ALR_2       DB ' ALARM ACTIVE!  ',0

    MSG_LCK_1       DB ' SYSTEM LOCKED! ',0
    MSG_LCK_2       DB '*:ADMIN RECOVERY',0

    MSG_UNL_1       DB ' SAFE UNLOCKED  ',0
    MSG_UNL_2       DB 'B:CHG D:LOCK    ',0

    MSG_OLD_1       DB 'ENTER OLD PIN:  ',0
    MSG_NEW_1       DB 'ENTER NEW PIN:  ',0
    MSG_NEW_2       DB '____ (4 DIGITS) ',0
    MSG_CNF_1       DB 'CONFIRM NEW PIN:',0
    MSG_BLANK_2     DB '____            ',0

    MSG_CHG_1       DB 'PASSWORD CHANGED',0
    MSG_CHG_2       DB ' SAVED TO RAM   ',0

    MSG_INV_1       DB ' INVALID INPUT! ',0
    MSG_INV_2       DB ' TRY AGAIN...   ',0

    MSG_REC_1       DB 'ADMIN RECOVERY: ',0

    ; 4x4 Keypad Lookup Table (Row-major: PC0..PC3 x PC4..PC7)
    KEY_TABLE       DB '1','2','3','A'
                    DB '4','5','6','B'
                    DB '7','8','9','C'
                    DB '*','0','#','D'

.CODE
MAIN PROC FAR
    MOV AX, @DATA
    MOV DS, AX
    MOV ES, AX

    CALL INIT_SYSTEM

MAIN_LOOP:
    CMP LOCKOUT_FLAG, 1
    JE  HANDLE_LOCKOUT

    CMP SAFE_STATE, 1
    JE  UNLOCKED_MENU

    CALL DISPLAY_MENU

WAIT_MENU_KEY:
    CALL KEYPAD_SCAN
    CMP AL, 'A'             ; Enter password to unlock
    JE  DO_UNLOCK
    CMP AL, 'B'             ; Change password
    JE  DO_CHANGE
    CMP AL, 'D'             ; Lock safe
    JE  DO_LOCK
    CMP AL, '*'             ; Hardware soft reset check (only when unlocked/safe)
    JE  WAIT_MENU_KEY
    JMP WAIT_MENU_KEY

DO_UNLOCK:
    CALL VERIFY_AND_OPEN
    JMP MAIN_LOOP

DO_CHANGE:
    CALL CHANGE_PASSWORD
    JMP MAIN_LOOP

DO_LOCK:
    CALL CLOSE_SAFE
    JMP MAIN_LOOP

UNLOCKED_MENU:
    CALL KEYPAD_SCAN
    CMP AL, 'B'             ; Allow password change while unlocked
    JE  DO_CHANGE
    CMP AL, 'D'             ; Re-lock safe
    JE  DO_LOCK
    JMP UNLOCKED_MENU

HANDLE_LOCKOUT:
    CALL SECURITY_LOCKOUT
    JMP MAIN_LOOP

MAIN ENDP

; ============================================================================
; 1. INIT_SYSTEM : Configure 8255 PPI, state flags, LEDs and LCD 16x2
; ============================================================================
INIT_SYSTEM PROC
    PUSH AX
    PUSH DX

    MOV DX, PORT_CTRL
    MOV AL, PPI_CFG         ; 88H: PA=OUT, PB=OUT, PC_LO=OUT, PC_HI=IN
    OUT DX, AL

    MOV FAIL_COUNT, 0
    MOV SAFE_STATE, 0
    MOV LOCKOUT_FLAG, 0
    MOV PORTB_SHADOW, LED_RED

    MOV DX, PORT_B
    MOV AL, PORTB_SHADOW
    OUT DX, AL

    ; All keypad rows inactive (HIGH)
    MOV DX, PORT_C
    MOV AL, 0FH
    OUT DX, AL

    CALL LCD_INIT
    CALL DISPLAY_MENU

    POP DX
    POP AX
    RET
INIT_SYSTEM ENDP

; ============================================================================
; 2. LCD_INIT : Standard HD44780 8-bit initialization sequence
; ============================================================================
LCD_INIT PROC
    PUSH AX
    CALL DELAY_LONG
    MOV AL, 38H             ; 8-bit bus, 2 lines, 5x7 font
    CALL LCD_COMMAND
    CALL DELAY_SHORT
    MOV AL, 0CH             ; Display ON, Cursor OFF, Blink OFF
    CALL LCD_COMMAND
    MOV AL, 06H             ; Entry mode: auto-increment cursor
    CALL LCD_COMMAND
    MOV AL, 01H             ; Clear display
    CALL LCD_COMMAND
    CALL DELAY_LONG
    POP AX
    RET
LCD_INIT ENDP

; ============================================================================
; 3. LCD_COMMAND : Send command byte in AL to LCD (RS=0, RW=0, E pulse)
; ============================================================================
LCD_COMMAND PROC
    PUSH AX
    PUSH BX
    PUSH DX

    MOV BL, AL
    ; Put command on Port A
    MOV DX, PORT_A
    OUT DX, AL

    ; Keep actuator bits (PB3..PB7), clear RS, RW, E
    MOV AL, PORTB_SHADOW
    AND AL, 0F8H
    MOV DX, PORT_B
    OUT DX, AL

    ; E = 1 (pulse high)
    OR  AL, LCD_EN
    OUT DX, AL
    CALL DELAY_TINY

    ; E = 0 (latch on falling edge)
    AND AL, NOT LCD_EN
    OUT DX, AL
    CALL DELAY_SHORT

    POP DX
    POP BX
    POP AX
    RET
LCD_COMMAND ENDP

; ============================================================================
; 4. LCD_DATA : Send ASCII character in AL to LCD (RS=1, RW=0, E pulse)
; ============================================================================
LCD_DATA PROC
    PUSH AX
    PUSH DX

    MOV DX, PORT_A
    OUT DX, AL

    ; Preserve actuator bits, set RS=1, RW=0, E=0
    MOV AL, PORTB_SHADOW
    AND AL, 0F8H
    OR  AL, LCD_RS
    MOV DX, PORT_B
    OUT DX, AL

    ; E = 1
    OR  AL, LCD_EN
    OUT DX, AL
    CALL DELAY_TINY

    ; E = 0
    AND AL, NOT LCD_EN
    OUT DX, AL
    CALL DELAY_TINY

    POP DX
    POP AX
    RET
LCD_DATA ENDP

; ============================================================================
; 5. LCD_PRINT : Print null-terminated string pointed by SI
; ============================================================================
LCD_PRINT PROC
    PUSH AX
    PUSH SI
PRINT_NEXT:
    LODSB
    CMP AL, 0
    JE  PRINT_DONE
    CALL LCD_DATA
    JMP PRINT_NEXT
PRINT_DONE:
    POP SI
    POP AX
    RET
LCD_PRINT ENDP

; ============================================================================
; 6. KEYPAD_SCAN : Scan 4x4 matrix keypad on Port C with debounce
;    Output : AL = ASCII key code ('0'..'9','A'..'D','*','#')
; ============================================================================
KEYPAD_SCAN PROC
    PUSH BX
    PUSH CX
    PUSH DX
    PUSH SI

SCAN_LOOP:
    MOV BL, 0               ; Row index (0..3)
    MOV BH, 0FEH            ; Active-low row pattern: 1111_1110b

NEXT_ROW:
    MOV DX, PORT_C
    MOV AL, BH
    AND AL, 0FH             ; Drive PC0..PC3
    OUT DX, AL

    CALL DELAY_TINY
    IN  AL, DX              ; Read PC4..PC7 (columns)
    AND AL, 0F0H
    CMP AL, 0F0H            ; Any column pulled LOW?
    JNE KEY_DETECTED

    ROL BH, 1               ; Shift 0 to next row bit
    INC BL
    CMP BL, 4
    JL  NEXT_ROW
    JMP SCAN_LOOP

KEY_DETECTED:
    CALL DELAY_SHORT        ; Software debounce (~20 ms)
    IN  AL, DX
    AND AL, 0F0H
    CMP AL, 0F0H
    JE  SCAN_LOOP           ; Reject glitch

    ; Identify column index (0..3)
    MOV CL, 0
    CMP AL, 0E0H            ; PC4 = 0 (Col 0)
    JE  COL_FOUND
    INC CL
    CMP AL, 0D0H            ; PC5 = 0 (Col 1)
    JE  COL_FOUND
    INC CL
    CMP AL, 0B0H            ; PC6 = 0 (Col 2)
    JE  COL_FOUND
    INC CL
    CMP AL, 070H            ; PC7 = 0 (Col 3)
    JE  COL_FOUND
    JMP SCAN_LOOP

COL_FOUND:
    ; Index = Row*4 + Col
    MOV AL, BL
    SHL AL, 2
    ADD AL, CL
    XOR AH, AH
    LEA SI, KEY_TABLE
    ADD SI, AX
    MOV BL, [SI]            ; Save ASCII key in BL

WAIT_RELEASE:
    MOV DX, PORT_C
    IN  AL, DX
    AND AL, 0F0H
    CMP AL, 0F0H
    JNE WAIT_RELEASE
    CALL DELAY_SHORT

    ; Short confirmation beep
    MOV AL, 1
    CALL BUZZER_CONTROL

    MOV AL, BL              ; Return ASCII key in AL
    POP SI
    POP DX
    POP CX
    POP BX
    RET
KEYPAD_SCAN ENDP

; ============================================================================
; 7. READ_PASSWORD : Read exactly 4 digits into buffer pointed by DI
;    Displays '*' masking on LCD line 2. 'C' clears, '#' confirms.
;    Output : CF = 0 if valid 4-digit PIN, CF = 1 if cancelled/invalid
; ============================================================================
READ_PASSWORD PROC
    PUSH AX
    PUSH BX
    PUSH CX
    PUSH DI

    XOR CX, CX              ; Digit count (0..4)
    MOV AL, 0C0H            ; LCD line 2, col 0
    CALL LCD_COMMAND

READ_LOOP:
    CALL KEYPAD_SCAN

    CMP AL, 'C'             ; Clear / Backspace
    JE  CLEAR_ENTRY
    CMP AL, '#'             ; Confirm / Enter
    JE  FINISH_ENTRY
    CMP AL, '0'
    JL  BAD_KEY
    CMP AL, '9'
    JG  BAD_KEY

    CMP CX, PIN_LEN         ; Max 4 digits
    JAE READ_LOOP

    MOV [DI], AL            ; Store ASCII digit
    INC DI
    INC CX

    MOV AL, '*'             ; Mask digit on LCD
    CALL LCD_DATA
    JMP READ_LOOP

CLEAR_ENTRY:
    POP DI
    PUSH DI
    XOR CX, CX
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_BLANK_2
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    JMP READ_LOOP

BAD_KEY:
    ; Non-digit rejected with brief beep
    MOV AL, 2
    CALL BUZZER_CONTROL
    JMP READ_LOOP

FINISH_ENTRY:
    CMP CX, PIN_LEN
    JNE INVALID_LEN
    CLC                     ; CF=0 -> Success
    JMP READ_EXIT

INVALID_LEN:
    STC                     ; CF=1 -> Incomplete PIN

READ_EXIT:
    POP DI
    POP CX
    POP BX
    POP AX
    RET
READ_PASSWORD ENDP

; ============================================================================
; 8. CHECK_PASSWORD : Compare 4 bytes at [SI] and [DI]
;    Output : ZF = 1 (CF=0) if equal, ZF = 0 (CF=1) if mismatch
; ============================================================================
CHECK_PASSWORD PROC
    PUSH CX
    PUSH SI
    PUSH DI
    CLD
    MOV CX, PIN_LEN
    REPE CMPSB
    JE  PASS_MATCH
    STC                     ; CF=1 -> Mismatch
    JMP CHECK_END
PASS_MATCH:
    CLC                     ; CF=0 -> Match
CHECK_END:
    POP DI
    POP SI
    POP CX
    RET
CHECK_PASSWORD ENDP

; ============================================================================
; VERIFY_AND_OPEN : Password entry + 3-strike security logic
; ============================================================================
VERIFY_AND_OPEN PROC
    PUSH AX
    PUSH SI
    PUSH DI

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_ENT_1
    CALL LCD_PRINT

    MOV AL, 0C0H
    CALL LCD_COMMAND
    ; Display remaining tries
    MOV AL, MAX_TRIES
    SUB AL, FAIL_COUNT
    ADD AL, '0'
    MOV MSG_ENT_2[10], AL
    LEA SI, MSG_ENT_2
    CALL LCD_PRINT

    LEA DI, INPUT_BUF
    CALL READ_PASSWORD
    JC  SHOW_INVALID

    LEA SI, CURRENT_PASS
    LEA DI, INPUT_BUF
    CALL CHECK_PASSWORD
    JC  WRONG_PIN

    ; Correct password -> reset fails & open safe
    MOV FAIL_COUNT, 0
    CALL OPEN_SAFE
    JMP VAO_EXIT

WRONG_PIN:
    INC FAIL_COUNT
    MOV AL, 2               ; Double warning beep
    CALL BUZZER_CONTROL

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_DEN_1
    CALL LCD_PRINT

    MOV AL, 0C0H
    CALL LCD_COMMAND
    MOV AL, MAX_TRIES
    SUB AL, FAIL_COUNT
    ADD AL, '0'
    MOV MSG_DEN_2[13], AL
    LEA SI, MSG_DEN_2
    CALL LCD_PRINT

    CALL DELAY_LONG
    CALL DELAY_LONG

    CMP FAIL_COUNT, MAX_TRIES
    JB  VAO_EXIT

    ; Reached 3 failed attempts -> trigger Security Lockout
    MOV LOCKOUT_FLAG, 1
    JMP VAO_EXIT

SHOW_INVALID:
    MOV AL, 2
    CALL BUZZER_CONTROL
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_INV_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_INV_2
    CALL LCD_PRINT
    CALL DELAY_LONG

VAO_EXIT:
    POP DI
    POP SI
    POP AX
    RET
VERIFY_AND_OPEN ENDP

; ============================================================================
; 9. OPEN_SAFE : Energize Green LED & Solenoid, turn off Red LED
; ============================================================================
OPEN_SAFE PROC
    PUSH AX
    PUSH DX
    PUSH SI

    MOV SAFE_STATE, 1
    MOV AL, LED_GREEN OR SOLENOID
    MOV PORTB_SHADOW, AL
    MOV DX, PORT_B
    OUT DX, AL

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_GRT_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_GRT_2
    CALL LCD_PRINT

    MOV AL, 3               ; Success chime
    CALL BUZZER_CONTROL
    CALL DELAY_LONG

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_UNL_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_UNL_2
    CALL LCD_PRINT

    POP SI
    POP DX
    POP AX
    RET
OPEN_SAFE ENDP

; ============================================================================
; 10. CLOSE_SAFE : Lock solenoid, Red LED ON, Green LED OFF
; ============================================================================
CLOSE_SAFE PROC
    PUSH AX
    PUSH DX

    MOV SAFE_STATE, 0
    MOV AL, LED_RED
    MOV PORTB_SHADOW, AL
    MOV DX, PORT_B
    OUT DX, AL

    CALL DISPLAY_MENU
    POP DX
    POP AX
    RET
CLOSE_SAFE ENDP

; ============================================================================
; 11. BUZZER_CONTROL : AL=1 key beep, AL=2 error beep, AL=3 alarm/chime
; ============================================================================
BUZZER_CONTROL PROC
    PUSH AX
    PUSH CX
    PUSH DX

    MOV CL, AL
    CMP AL, 1
    JE  BEEP_SINGLE
    CMP AL, 2
    JE  BEEP_DOUBLE
    JMP BEEP_ALARM

BEEP_SINGLE:
    MOV AL, PORTB_SHADOW
    OR  AL, BUZZER_BIT
    MOV DX, PORT_B
    OUT DX, AL
    CALL DELAY_TINY
    AND AL, NOT BUZZER_BIT
    OUT DX, AL
    JMP BUZ_EXIT

BEEP_DOUBLE:
    MOV CX, 2
DBL_LOOP:
    MOV AL, PORTB_SHADOW
    OR  AL, BUZZER_BIT
    MOV DX, PORT_B
    OUT DX, AL
    CALL DELAY_SHORT
    AND AL, NOT BUZZER_BIT
    OUT DX, AL
    CALL DELAY_SHORT
    LOOP DBL_LOOP
    JMP BUZ_EXIT

BEEP_ALARM:
    MOV CX, 3
ALM_LOOP:
    MOV AL, PORTB_SHADOW
    OR  AL, BUZZER_BIT OR ALERT_STROBE
    MOV DX, PORT_B
    OUT DX, AL
    CALL DELAY_LONG
    AND AL, NOT (BUZZER_BIT OR ALERT_STROBE)
    OUT DX, AL
    CALL DELAY_SHORT
    LOOP ALM_LOOP

BUZ_EXIT:
    POP DX
    POP CX
    POP AX
    RET
BUZZER_CONTROL ENDP

; ============================================================================
; 12. SECURITY_LOCKOUT : Sound alarm, strobe LED, require Admin PIN 9999
; ============================================================================
SECURITY_LOCKOUT PROC
    PUSH AX
    PUSH DX
    PUSH SI
    PUSH DI

    ; Red LED + Alert Strobe ON
    MOV AL, LED_RED OR ALERT_STROBE
    MOV PORTB_SHADOW, AL
    MOV DX, PORT_B
    OUT DX, AL

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_ALR_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_ALR_2
    CALL LCD_PRINT

    MOV AL, 3
    CALL BUZZER_CONTROL

LOCK_SCREEN:
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_LCK_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_LCK_2
    CALL LCD_PRINT

WAIT_RECOVERY:
    CALL KEYPAD_SCAN
    CMP AL, '*'             ; Only '*' enters Admin Recovery
    JNE WAIT_RECOVERY

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_REC_1
    CALL LCD_PRINT
    LEA DI, INPUT_BUF
    CALL READ_PASSWORD
    JC  LOCK_SCREEN

    LEA SI, ADMIN_CODE
    LEA DI, INPUT_BUF
    CALL CHECK_PASSWORD
    JC  BAD_ADMIN

    CALL RESET_SYSTEM
    JMP LOCK_EXIT

BAD_ADMIN:
    MOV AL, 3
    CALL BUZZER_CONTROL
    JMP LOCK_SCREEN

LOCK_EXIT:
    POP DI
    POP SI
    POP DX
    POP AX
    RET
SECURITY_LOCKOUT ENDP

; ============================================================================
; 13. CHANGE_PASSWORD : Verify old PIN -> new PIN -> confirm -> save to RAM
; ============================================================================
CHANGE_PASSWORD PROC
    PUSH AX
    PUSH CX
    PUSH SI
    PUSH DI

    ; Step 1: Verify old password
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_OLD_1
    CALL LCD_PRINT
    LEA DI, INPUT_BUF
    CALL READ_PASSWORD
    JC  CHG_INVALID

    LEA SI, CURRENT_PASS
    LEA DI, INPUT_BUF
    CALL CHECK_PASSWORD
    JC  CHG_INVALID

    ; Step 2: Enter new password
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_NEW_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_NEW_2
    CALL LCD_PRINT
    LEA DI, NEW_PASS_BUF
    CALL READ_PASSWORD
    JC  CHG_INVALID

    ; Step 3: Confirm new password
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_CNF_1
    CALL LCD_PRINT
    LEA DI, CONF_PASS_BUF
    CALL READ_PASSWORD
    JC  CHG_INVALID

    LEA SI, NEW_PASS_BUF
    LEA DI, CONF_PASS_BUF
    CALL CHECK_PASSWORD
    JC  CHG_INVALID

    ; Step 4: Copy NEW_PASS_BUF -> CURRENT_PASS in RAM
    CLD
    LEA SI, NEW_PASS_BUF
    LEA DI, CURRENT_PASS
    MOV CX, PIN_LEN
    REP MOVSB

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_CHG_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_CHG_2
    CALL LCD_PRINT
    CALL DELAY_LONG
    CALL DELAY_LONG
    JMP CHG_EXIT

CHG_INVALID:
    MOV AL, 2
    CALL BUZZER_CONTROL
    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_INV_1
    CALL LCD_PRINT
    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_INV_2
    CALL LCD_PRINT
    CALL DELAY_LONG

CHG_EXIT:
    POP DI
    POP SI
    POP CX
    POP AX
    RET
CHANGE_PASSWORD ENDP

; ============================================================================
; 14. DISPLAY_MENU : Show Welcome Screen on LCD 16x2
; ============================================================================
DISPLAY_MENU PROC
    PUSH AX
    PUSH SI

    MOV AL, 01H
    CALL LCD_COMMAND
    LEA SI, MSG_WEL_1
    CALL LCD_PRINT

    MOV AL, 0C0H
    CALL LCD_COMMAND
    LEA SI, MSG_WEL_2
    CALL LCD_PRINT

    POP SI
    POP AX
    RET
DISPLAY_MENU ENDP

; ============================================================================
; 15. RESET_SYSTEM : Exit Security Lockout, restore counters & locked state
; ============================================================================
RESET_SYSTEM PROC
    PUSH AX
    PUSH DX

    MOV FAIL_COUNT, 0
    MOV LOCKOUT_FLAG, 0
    MOV SAFE_STATE, 0
    MOV PORTB_SHADOW, LED_RED

    MOV DX, PORT_B
    MOV AL, PORTB_SHADOW
    OUT DX, AL

    CALL DISPLAY_MENU
    POP DX
    POP AX
    RET
RESET_SYSTEM ENDP

; ============================================================================
; DELAY ROUTINES (calibrated for ~5 MHz 8086 clock in Proteus)
; ============================================================================
DELAY_TINY PROC
    PUSH CX
    MOV CX, 0060H
DT_LOOP:
    NOP
    LOOP DT_LOOP
    POP CX
    RET
DELAY_TINY ENDP

DELAY_SHORT PROC
    PUSH CX
    MOV CX, 1FFFH
DS_LOOP:
    NOP
    LOOP DS_LOOP
    POP CX
    RET
DELAY_SHORT ENDP

DELAY_LONG PROC
    PUSH BX
    MOV BX, 000CH
DL_OUTER:
    CALL DELAY_SHORT
    DEC BX
    JNZ DL_OUTER
    POP BX
    RET
DELAY_LONG ENDP

END MAIN
""".trimIndent()
}
