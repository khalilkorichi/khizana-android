---
name: github-inapp-updater
description: Implement real-time in-app update checking against a GitHub repository's Releases API, semantic version comparison, APK download via DownloadManager, and FileProvider installation.
---

# مهارة نظام التحديث الآني من مستودع GitHub

## 1. آلية العمل داخل صفحة الإعدادات (`SettingsScreen`)
- يحتوي قسم **تحديثات التطبيق (App Updates)** في شاشة الإعدادات على:
  1. عرض الإصدار المثبت حالياً (`BuildConfig.VERSION_NAME` و `BuildConfig.VERSION_CODE`).
  2. فحص تلقائي صامت عند فتح التطبيق (مرة كل 24 ساعة عبر `WorkManager`) وفحص فوري يدوي عند الضغط على زر **"التحقق من وجود تحديثات"**.
  3. الاستعلام من واجهة GitHub الرسمية:
     `GET https://api.github.com/repos/{GITHUB_OWNER}/{GITHUB_REPO}/releases/latest`
  4. مقارنة `tag_name` (مثلاً `v1.2.0` -> `10200`) مع الإصدار الحالي للمستخدم.
  5. في حال وجود إصدار أحدث (`latestVersionCode > currentVersionCode`):
     - يظهر تنبيه بارز (Badge) على أيقونة الإعدادات في الشاشة الرئيسية.
     - تُعرض بطاقة Neo-Brutalist بلون `#E3FF3B` تعرض رقم الإصدار الجديد، تاريخ النشر، وملاحظات التحديث (`body` / Changelog) مع زر **"تحميل وتثبيت التحديث الآن"**.

## 2. متطلبات أندرويد للتثبيت الآمن داخل التطبيق
- إضافة الإذن في `AndroidManifest.xml`:
  `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />`
- تعريف `FileProvider` في `AndroidManifest.xml` لمشاركة ملف الـ `.apk` المحمّل من مجلد `Environment.DIRECTORY_DOWNLOADS` مع مثبت حزم النظام بأمان على أندرويد 8 إلى أندرويد 16+.
