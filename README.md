# ثبت هزینه — Rust + Android

یک ثبت‌کننده‌ی ساده و آفلاین هزینه‌ها برای اندروید. هزینه‌ها روی دستگاه ذخیره می‌شوند؛ می‌توانی عنوان و مبلغ را ثبت یا حذف کنی و مجموع را همان لحظه ببینی. محاسبه‌ی مجموع از طریق Rust و JNI انجام می‌شود.

## ساخت با GitHub Actions

با push به `main` یا ساخت PR، ورک‌فلو پروژه کتابخانه‌ی Rust را برای چهار معماری اندروید می‌سازد، APK دیباگ را بسته‌بندی می‌کند و به‌عنوان Artifact نگه می‌دارد. برای نصب، از تب **Actions** فایل `app-debug-apk` را دانلود کن.

## ساخت محلی (اختیاری)

پیش‌نیازها: Rust، cargo-ndk، Android SDK و NDK.

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
cargo install cargo-ndk
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 -t x86 -o android/app/src/main/jniLibs build --release
cd android && ./gradlew assembleDebug
```

برای اجرای آزمون‌های منطق Rust: `cargo test --lib`.
