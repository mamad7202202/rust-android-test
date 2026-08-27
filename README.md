# Rust + Android — تست تمیز با GitHub Actions

این ریپو یک نمونه‌ی **مینیمال و سالم** برای ساخت اپ اندروید با زبان **Rust** است. هیچ نیازی به نصب Rust روی سیستم لوکال نیست — همه‌چیز روی **GitHub Actions** بیلد می‌شود.

## چی داخلشه؟
- `Cargo.toml` + `src/lib.rs` — کتابخانه‌ی Rust با `cdylib` و `jni = "0.21"`
- تابع JNI نمونه: `Java_com_example_rustandroid_MainActivity_greeting`
- پروژه‌ی اندروید Gradle در `android/` (Kotlin, AGP 8.2.2, compileSdk 34)
- خروجی `cargo-ndk` به `android/app/src/main/jniLibs/<abi>/librust_android_test.so`
- ورک‌فلو GitHub Actions در `.github/workflows/build.yml` که:
  1. Rust stable + تارگت‌های اندروید (`aarch64`, `armv7`, `i686`, `x86_64`)
  2. `cargo-ndk`
  3. Android SDK + NDK 25.1.8937393
  4. `cargo ndk build --release` + `./gradlew assembleDebug`
  5. آپلود APK به عنوان Artifact

## بیلد روی گیت‌هاب
1. پوش کن به `main` → تب **Actions** → ورک‌فلو **Rust Android Build**
2. بعد از سبز شدن، از بخش **Artifacts** فایل `app-debug-apk` را دانلود کن و روی گوشی/امیولاتور نصب کن.

## اجرای لوکال (اختیاری)
```bash
# پیش‌نیاز: rustup + cargo-ndk + Android SDK/NDK
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
cargo install cargo-ndk
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -t x86 -o android/app/src/main/jniLibs build --release
cd android && ./gradlew assembleDebug
```

## ساختار
```
.
├── Cargo.toml
├── src/lib.rs
├── rust-toolchain.toml
└── android/
    ├── build.gradle
    ├── settings.gradle
    ├── gradle/wrapper/
    ├── gradlew
    └── app/
        ├── build.gradle
        ├── src/main/AndroidManifest.xml
        └── src/main/java/com/example/rustandroid/MainActivity.kt
```

> ساخته شده برای تست تمیز — همه‌چیز بدون نصب لوکال و فقط با GitHub Actions.
