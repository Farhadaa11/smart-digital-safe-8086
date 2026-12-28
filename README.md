<div dir="rtl" align="right">

# 🔐 گاوصندوق هوشمند دیجیتال مبتنی بر Intel 8086 (Smart Digital Safe)

اپلیکیشن اندرویدی شبیه‌ساز تعاملی، کد کامل اسمبلی 8086، طراحی سخت‌افزار و مستندات دانشگاهی پروژه **آزمایشگاه ریزپردازنده**.

## 📥 دانلود مستقیم فایل‌ها

<p align="right">
  <a href="https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/releases/SmartDigitalSafe8086.apk">
    <img src="https://img.shields.io/badge/Download-APK%20(Android)-22C55E?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" />
  </a>
  <a href="https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/docs/Smart_Digital_Safe_Source.asm">
    <img src="https://img.shields.io/badge/Download-8086%20Assembly%20(.asm)-38BDF8?style=for-the-badge&logo=assemblyscript&logoColor=white" alt="Download ASM" />
  </a>
  <a href="https://github.com/Farhadaa11/smart-digital-safe-8086/releases/latest">
    <img src="https://img.shields.io/badge/GitHub-Releases-F59E0B?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases" />
  </a>
</p>

| فایل | توضیحات | لینک دانلود مستقیم |
|---|---|---|
| **اپلیکیشن اندروید (APK)** | فایل نصبی آماده (اندروید ۷ به بالا، ۲۱ مگابایت) | [⬇️ دانلود `SmartDigitalSafe8086.apk`](https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/releases/SmartDigitalSafe8086.apk) |
| **سورس کامل اسمبلی 8086** | سازگار با EMU8086 / MASM / TASM | [⬇️ دانلود `Smart_Digital_Safe_Source.asm`](https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/docs/Smart_Digital_Safe_Source.asm) |
| **انتشارها (Releases)** | آخرین نسخه‌های منتشرشده | [🏷️ صفحه Releases](https://github.com/Farhadaa11/smart-digital-safe-8086/releases/latest) |
| **بیلد خودکار (Actions)** | ساخت خودکار APK روی GitHub | [⚙️ صفحه Actions](https://github.com/Farhadaa11/smart-digital-safe-8086/actions) |

> **نکته:** برای نصب APK روی گوشی اندروید، پس از دانلود ممکن است نیاز باشد گزینه **Install unknown apps (نصب از منابع ناشناس)** را فعال کنید.

> **نکته مهم درباره نسخه‌های جدید:** فایل‌های `Smart_Digital_Safe_Report.txt` (گزارش ۱۲ فصلی)، `Smart_Digital_Safe_Test_Cases.csv` (جدول ۲۲ تست برای Excel)، متن ۱۵ اسلاید ارائه و `README.txt` را نیز می‌توانید مستقیماً از داخل تب **مستندات → خروجی‌ها** در خود اپلیکیشن استخراج و به اشتراک بگذارید.

---

## 👤 مشخصات رسمی پروژه

- **عنوان پروژه:** طراحی و پیاده‌سازی گاوصندوق هوشمند دیجیتال مبتنی بر ریزپردازنده Intel 8086
- **نام دانشجو:** فرهاد علیزهی
- **نام استاد:** جناب آقای دکتر مجید قاسمی
- **درس:** آزمایشگاه ریزپردازنده
- **سال تحصیلی:** ۱۴۰۵–۱۴۰۶
- **محیط شبیه‌سازی مدار:** Proteus (راهنمای گام‌به‌گام ۱۵ مرحله‌ای در اپلیکیشن)
- **محیط برنامه‌نویسی:** EMU8086 / Assembly 8086

---

## 🔑 راهنمای سریع شبیه‌ساز

- **رمز پیش‌فرض کاربر:** `1234`
- **کد بازیابی ادمین (در حالت قفل امنیتی):** `9999` (ابتدا `*` سپس `9999` و `#`)
- **کلیدها:**
  - `A` : ورود رمز برای باز کردن گاوصندوق
  - `B` : تغییر رمز عبور (تأیید رمز قبلی ← رمز جدید ← تأیید مجدد)
  - `C` : پاک کردن رقم‌های واردشده
  - `D` : قفل مجدد گاوصندوق
  - `#` : تأیید ورود رمز
  - `*` : ورود به حالت بازیابی ادمین هنگام `SYSTEM LOCKED`

---

## ⚙️ نگاشت پورت‌های Intel 8255A PPI

| پورت | آدرس | جهت | کاربرد |
|---|---|---|---|
| **Port A** | `80H` | Output | گذرگاه داده ۸ بیتی LCD (`D0..D7`) |
| **Port B** | `82H` | Output | `PB0:RS`, `PB1:RW`, `PB2:E`, `PB3:Red LED`, `PB4:Green LED`, `PB5:Buzzer`, `PB6:Solenoid`, `PB7:Alert` |
| **Port C (Low)** | `84H` | Output | سطرهای کی‌پد 4×4 (`PC0..PC3` فعال-صفر) |
| **Port C (High)** | `84H` | Input | ستون‌های کی‌پد 4×4 (`PC4..PC7` با Pull-Up `10kΩ`) |
| **Control Register** | `86H` | Output | کلمه کنترل `88H` (`1000_1000b` - Mode 0) |

---

## ✨ امکانات اپلیکیشن اندرویدی

1. **شبیه‌ساز زنده:** LCD 16×2 واقعی (LM016L)، صفحه‌کلید ماتریسی 4×4، LED قرمز و سبز، زبانه مکانیکی Solenoid، صدای Buzzer واقعی، قفل امنیتی سه‌ضرب و نمایشگر لحظه‌ای پورت‌های 8255 و ثبات‌های 8086.
2. **سخت‌افزار و Proteus:** دیاگرام بلوکی، جدول کامل قطعات و پایه‌ها، فرمول دیکودینگ آدرس زوج `80H..86H` و راهنمای عملی ۱۵ مرحله‌ای شبیه‌سازی در Proteus.
3. **کد کامل اسمبلی:** سورس کامل با هایلایت نحوی، دکمه کپی و خروجی `.asm`، مستندات ۱۵ زیرروال و ۳ فلوچارت استاندارد.
4. **۲۲ سناریوی آزمون:** تفکیک نتیجه مورد انتظار از نتیجه واقعی (`اجرا نشده` / `موفق` / `ناموفق`) همراه با خروجی Excel (`.csv`).
5. **مستندات دفاع:** گزارش دانشگاهی ۱۲ فصلی، ۱۵ اسلاید تعاملی و ۳۲ سؤال و پاسخ فنی دفاع با جست‌وجو و دسته‌بندی.

---

## 🛠️ ساخت مجدد (Build) از سورس

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

فایل APK خروجی در مسیر `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود. همچنین با زدن تگ جدید (مثلاً `v1.0.0`)، GitHub Actions به صورت خودکار فایل APK و سورس `.asm` را در بخش **Releases** منتشر می‌کند.

</div>

---

<div dir="ltr" align="left">

### Smart Digital Safe — Intel 8086 Microprocessor Lab (Android App)

Interactive Android simulator, complete Intel 8086 Assembly source (`80H/82H/84H/86H`, control word `88H`), hardware schematics/pin tables, Proteus 15-step guide, 22 test scenarios, Persian university report, 15-slide presentation deck, and 32 defense Q&As.

- **Student:** Farhad Alizehi
- **Professor:** Dr. Majid Ghasemi
- **Direct APK Download:** [`SmartDigitalSafe8086.apk`](https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/releases/SmartDigitalSafe8086.apk)
- **8086 Assembly Source:** [`Smart_Digital_Safe_Source.asm`](https://github.com/Farhadaa11/smart-digital-safe-8086/raw/main/docs/Smart_Digital_Safe_Source.asm)
- **Releases:** [Latest Release](https://github.com/Farhadaa11/smart-digital-safe-8086/releases/latest)
- **Default PIN:** `1234` | **Admin Recovery PIN:** `9999` (press `*` during lockout)

</div>
