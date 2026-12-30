# آموزش دانلود و نصب X LAUNCHER 🎮🟢

![لوگوی X LAUNCHER](../assets/logo.svg)

راهنمای قدم‌به‌قدم دانلود، نصب و اجرای اول ایکس لانچر روی ویندوز ۱۰ و ۱۱.
مخزن پروژه: https://github.com/amirhazbavi14/x-launcher

---

## راه صفر: نصب با یک دستور (سریع‌ترین) ⚡
PowerShell رو باز کن و این یک خط رو بزن؛ خودش دانلود می‌کنه، کامل توی `%USERPROFILE%\X-Launcher` ذخیره می‌کنه، جاوا ۲۱ رو اگه نباشه نصب می‌کنه، میانبر X LAUNCHER روی دسکتاپ و استارت می‌ذاره و برنامه رو باز می‌کنه:

```powershell
irm https://raw.githubusercontent.com/amirhazbavi14/x-launcher/main/install-online.ps1 | iex
```

---

## قدم ۱: دانلود برنامه

دو راه داری:

### راه الف: دانلود مستقیم با یک کلیک (پیشنهادی)
**[⬇ دانلود X LAUNCHER 1.0.0](https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip)**

لینک مستقیم: https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip

> این لینک تا **۱ ژانویه ۲۰۲۷** معتبر است و هر کسی داشته باشد می‌تواند دانلود کند. بعد از انقضا از راه ب (گیت‌هاب) استفاده کن.

1. روی لینک دانلود بزن تا `X-Launcher-1.0.0.zip` دانلود شود.
2. روش راست‌کلیک کن و **Extract All** رو بزن تا از حالت فشرده دربیاد.
3. وارد پوشه‌ی استخراج‌شده شو؛ داخلش `X-Launcher.jar` و `install.ps1` هست.

### راه ب: از گیت‌هاب
1. برو به https://github.com/amirhazbavi14/x-launcher
2. دکمه‌ی سبز **Code** رو بزن و **Download ZIP** رو انتخاب کن.
3. ZIP رو Extract کن.
4. توجه: نسخه‌ی گیت‌هاب سورس‌کد است؛ فایل آماده‌ی اجرا (`X-Launcher.jar`) داخل ZIP آماده‌ی راه الف هست، یا با Maven خودت بسازش (پایین صفحه).

## قدم ۲: نصب جاوا ۲۱

X LAUNCHER با **Java 21** اجرا می‌شه.

- اگه `install.ps1` رو اجرا کنی (قدم بعد)، خودش جاوا رو چک می‌کنه و اگه نبود با winget نصبش می‌کنه؛ لازم نیست دستی نصب کنی.
- نصب دستی: PowerShell رو باز کن و بزن:
  ```powershell
  winget install --id EclipseAdoptium.Temurin.21.JDK --scope user
  ```
- چک کردن نسخه:
  ```powershell
  java -version
  ```
  باید نسخه‌ی 21 نشون بده.

## قدم ۳: نصب با install.ps1 (میانبر دسکتاپ)

1. مطمئن شو `X-Launcher.jar` و `install.ps1` کنار هم توی یه پوشه‌ان.
2. روی `install.ps1` راست‌کلیک کن و **Run with PowerShell** رو بزن.
3. اگه ویندوز پیام امنیتی داد، **Run anyway** / **Open** رو انتخاب کن.
4. نصب‌کننده این کارها رو می‌کنه:
   - جاوا ۲۱ رو چک و در صورت نیاز نصب می‌کنه.
   - برنامه رو توی `%LOCALAPPDATA%\X-Launcher` کپی می‌کنه.
   - میانبر **X LAUNCHER** رو روی دسکتاپ و منوی استارت می‌سازه.
   - برنامه رو همون لحظه باز می‌کنه.

> اجرای مستقیم بدون نصب هم می‌شه:
> ```powershell
> java -jar X-Launcher.jar
> ```

## قدم ۴: اجرای اول

1. روی میانبر **X LAUNCHER** دسکتاپ دوبار کلیک کن.
2. داشبورد مشکی/سبز با عکس ماینکرفت باز می‌شه. زبان پیش‌فرض فارسی راست‌چین است؛ از تنظیمات می‌تونی انگلیسی کنی.
3. یه حساب بساز:
   - **آفلاین:** فقط یه نام کاربری انتخاب کن.
   - **مایکروسافت:** نیاز به Client ID خودت در تنظیمات و حساب صاحب Minecraft Java داره؛ ورود با کد دستگاه انجام می‌شه و دور زده نمی‌شه.

## قدم ۵: نصب ماینکرفت 1.21.1

1. توی داشبورد نسخه‌ی **1.21.1** رو انتخاب کن (نسخه‌ی اصلی برنامه).
2. لودر رو انتخاب کن: **Vanilla** یا **Fabric** (فورج/نئوفورج با نصب‌کننده‌ی رسمی خودشون و راهنمای داخل برنامه).
3. دکمه‌ی نصب/بازی رو بزن؛ برنامه از سرور رسمی موجنگ دانلود می‌کنه:
   - فایل بازی، کتابخانه‌ها و صداها/بافت‌ها (assets)
   - بررسی سالم بودن فایل‌ها با SHA1
   - اگه دانلود قطع شد، دوباره بزن تا ادامه بده؛ فایل خراب هم تعمیر می‌شه.
4. نوار پیشرفت و لاگ نصب رو همون‌جا می‌بینی. اولین دانلود بسته به سرعت اینترنتت چند دقیقه طول می‌کشه.

## قدم ۶: بازی کن ▶️

1. نسخه و لودر نصب‌شده رو انتخاب کن.
2. دکمه‌ی سبز **«بازی کن»** رو بزن؛ ماینکرفت واقعی اجرا می‌شه.
3. زمان بازی و جلسه‌هات خودکار ثبت می‌شه و توی پروفایل می‌بینیش.

## قدم ۷: نصب ماد از فروشگاه ماد

1. برو به بخش **فروشگاه ماد**؛ لیست **۲۰۰ ماد** از گیت‌هاب خونده می‌شه و هر روز به‌روز می‌شه.
2. ماد موردنظرت رو پیدا کن و **نصب** رو بزن؛ سازگاری با نسخه و لودر انتخابی چک می‌شه.
3. مادهای پرفورمنس **Sodium** و **Lithium** و **FerriteCore** و **ImmediatelyFast** نصب یک‌کلیکی دارن؛ برای سیستم ضعیف پیشنهاد می‌شن.
4. توی مدیریت ماد می‌تونی ماد رو فعال/غیرفعال یا حذف کنی.

> نکته: ماد فابریک روی لودر فابریک کار می‌کنه؛ قبل از نصب ماد، لودر درست رو انتخاب کن.

---

## رفع اشکال

| مشکل | راه‌حل |
|---|---|
| برنامه باز نمی‌شه / هیچ اتفاقی نمی‌افته | `java -version` رو چک کن؛ باید 21 باشه. بعد توی PowerShell بزن `java -jar X-Launcher.jar` تا خطا رو ببینی. |
| `java` شناخته نمی‌شه | جاوا ۲۱ رو با دستور winget بالا نصب کن و PowerShell رو ببند و دوباره باز کن. |
| `install.ps1` اجرا نمی‌شه | روش راست‌کلیک و Run with PowerShell؛ اگه باز هم نشد، PowerShell رو باز کن و بزن: `powershell -ExecutionPolicy Bypass -File .\install.ps1` |
| پیام «X-Launcher.jar not found» | `install.ps1` و `X-Launcher.jar` باید کنار هم توی یه پوشه باشن. |
| دانلود ماینکرفت وسطش قطع شد | دوباره دکمه‌ی نصب رو بزن؛ ادامه می‌ده و فایل‌های خراب تعمیر می‌شن. اینترنت و فایروال رو هم چک کن. |
| بازی کرش می‌کنه | RAM اختصاصی رو توی تنظیمات کمتر/بیشتر کن، مادهای ناسازگار رو غیرفعال کن، یا پیش‌تنظیم **Potato PC** رو برای سیستم ضعیف انتخاب کن. |
| فروشگاه ماد لود نمی‌شه | اینترنت رو چک کن؛ بدون اینترنت، کاتالوگ داخلی برنامه (۲۰۰ ماد) استفاده می‌شه. |
| ورود مایکروسافت کار نمی‌کنه | Client ID خودت رو توی تنظیمات وارد کن و مطمئن شو حسابت Minecraft Java رو خریده. |
| ضبط بازی کار نمی‌کنه | FFmpeg نصب کن: `winget install Gyan.FFmpeg` |

## حذف برنامه

`uninstall.ps1` رو اجرا کن. داده‌های بازی توی `%APPDATA%\.x-launcher` نگه داشته می‌شن تا دنیاها و تنظیماتت پاک نشن.

## ساخت از سورس (اختیاری)

JDK 21 و Maven لازم است:

```bash
mvn -DskipTests package
java -jar target/X-Launcher.jar
```

---

# Download & Install Guide (English)

![X LAUNCHER logo](../assets/logo.svg)

1. **Download**: get `X-Launcher-1.0.0.zip` and extract it, or clone/download the source from https://github.com/amirhazbavi14/x-launcher (Code → Download ZIP).
2. **Java 21**: `install.ps1` checks and installs it via winget, or run `winget install --id EclipseAdoptium.Temurin.21.JDK --scope user`. Verify with `java -version`.
3. **Install**: right-click `install.ps1` → Run with PowerShell. It copies the launcher to `%LOCALAPPDATA%\X-Launcher`, creates Desktop + Start Menu shortcuts and launches it. Or run directly: `java -jar X-Launcher.jar`.
4. **First launch**: create an offline profile, or sign in with Microsoft using your own Azure Client ID in Settings (device-code flow, ownership checked).
5. **Install Minecraft**: pick **1.21.1** and Vanilla/Fabric, press install/play; files download from official Mojang servers with SHA1 verification and resume support.
6. **Play**: press the green PLAY button; playtime and sessions are tracked automatically.
7. **Mod Store**: browse the 200-mod catalog (refreshed daily on GitHub) and install mods from inside the launcher; Sodium, Lithium, FerriteCore and ImmediatelyFast have one-click install.

Troubleshooting: check `java -version` is 21; keep `install.ps1` next to `X-Launcher.jar`; if PowerShell blocks the script run `powershell -ExecutionPolicy Bypass -File .\install.ps1`; interrupted downloads resume on retry; use the Potato PC preset on low-end hardware; install FFmpeg with `winget install Gyan.FFmpeg` for recording.
