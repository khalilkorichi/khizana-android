---
name: firebase-google-auth-sync
description: Implement Google Sign-In via Android Credential Manager + Firebase Auth, offline-first Cloud Firestore synchronization, and full JSON backup/restore in Settings.
---

# مهارة المصادقة بحساب جوجل والمزامنة السحابية والنسخ الاحتياطي

## 1. تسجيل الدخول بحساب جوجل (Credential Manager + Firebase Auth)
- استخدم واجهة أندرويد الحديثة `androidx.credentials.CredentialManager` مع `GetGoogleIdOption` للحصول على `GoogleIdToken`، ثم تمريره إلى `FirebaseAuth.getInstance().signInWithCredential(...)`.
- عند أول تسجيل دخول، يتم إنشاء مستند `users/{uid}` تلقائياً وتوجيه المستخدم إلى شاشة إعداد المقاسات والشخصية (`ProfileSetupScreen`).

## 2. تفعيل العمل بدون إنترنت (Firestore Offline Persistence)
```kotlin
val settings = firestoreSettings {
    setLocalCacheSettings(persistentCacheSettings {
        setSizeBytes(100L * 1024 * 1024) // 100 MB كاش محلي للصور والبيانات
    })
}
FirebaseFirestore.getInstance().firestoreSettings = settings
```
- يضمن هذا الإعداد بقاء جميع مقاسات المستخدم (`cm`) وبيانات خزانته متاحة لحظياً داخل المتاجر أو أثناء السفر بدون إنترنت.

## 3. النسخ الاحتياطي والاستعادة (Backup & Restore)
- في شاشة الإعدادات (`SettingsScreen`)، يتوفر خياران:
  - **تصدير نسخة احتياطية كاملة (Export Backup)**: يجمع بيانات الملف الشخصي، المقاسات، الخزانة، والإطلالات في ملف JSON منظم ويسمح للمستخدم بحفظه على جهازه أو رفعه إلى Google Drive عبر `ActivityResultContracts.CreateDocument("application/json")`.
  - **استعادة نسخة احتياطية (Restore Backup)**: يقرأ ملف JSON ويتحقق من سلامة بنيته ثم يدمجه في Firestore عبر `WriteBatch`.
