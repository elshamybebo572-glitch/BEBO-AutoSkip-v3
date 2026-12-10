# BEBO AutoSkip — دليل التشغيل والبناء في Android Studio

هذا المشروع معدّ ومهيأ للفتح المباشر داخل **Android Studio** وبناء ملف الـ APK (`app-debug.apk` أو Release APK) محلياً أو عبر **GitHub Actions**.

## خطوات الفتح والبناء في Android Studio
1. فك الضغط عن الملف المضغوط بالكامل في مجلد جديد على جهازك.
2. افتح **Android Studio** واختر **Open** ثم حدد مجلد المشروع الرئيسي.
3. انتظر انتهاء مزامنة **Gradle Sync** (يستخدم Java 17 و Android Gradle Plugin 8.5.2 و compileSdk 34).
4. لبناء ملف APK:
   - من القائمة العلوية اختر **Build > Build Bundle(s) / APK(s) > Build APK(s)** ثم اضغط **locate** للوصول إلى `app/build/outputs/apk/debug/app-debug.apk`.
   - أو افتح نافذة **Terminal** داخل Android Studio ونفّذ:
     `./gradlew assembleDebug` (على Linux/macOS) أو `gradlew.bat assembleDebug` (على Windows).

## ملاحظة حول AI Studio
إذا كنت تقصد **Google AI Studio** (أداة النماذج والبرومبتات على الويب)، فهي لا تقوم مباشرة بتجميع مشاريع Android/Gradle إلى ملف APK، بينما **Android Studio** هو بيئة التطوير الرسمية لبناء وتصدير تطبيقات الأندرويد.
