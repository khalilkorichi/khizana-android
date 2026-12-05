# تقرير فحص دليل المهارات (https://www.skills.sh/) والمهارات المستخرجة للمشروع

تم فحص دليل مهارات وكلاء الذكاء الاصطناعي `skills.sh` واستخراج أفضل المهارات الرسمية والمجتمعية المتوافقة تماماً مع مكدس مشروعك التقني (Kotlin, Jetpack Compose, Material 3 Expressive, Firebase, Gemini API):

| # | اسم المهارة في `skills.sh` | المستودع المصدر | الهدف والفائدة المباشرة في مشروعنا | أمر التثبيت المباشر |
|---|---|---|---|---|
| 1 | `md3e` | `mfskys/md3e-skill` | توفر المواصفات الكاملة لنظام **Material Design 3 Expressive (`1.5.0-alpha+`)**، وأنظمة الحركة النابضية `MotionScheme.expressive()`، والأشكال التعبيرية في Jetpack Compose. | `npx skills add https://github.com/mfskys/md3e-skill --skill md3e` |
| 2 | `jetpack-compose-performance` | `android/skills` | مهارة رسمية من فريق Android لتشخيص وتحسين أداء واجهات Compose ومنع إعادة الرسم غير الضرورية (`Recomposition`) في شبكة الخزانة وطبقات الشخصية. | `npx skills add https://github.com/android/skills --skill jetpack-compose-performance` |
| 3 | `firebase-basics` & `firebase-auth-basics` | `firebase/agent-skills` | مهارات رسمية من Firebase لإعداد المصادقة عبر حساب جوجل وإدارة الجلسات وقواعد الأمان. | `npx skills add https://github.com/firebase/agent-skills --skill firebase-auth-basics` |
| 4 | `firebase-firestore-enterprise-native-mode` | `firebase/agent-skills` | مهارة رسمية من Firebase لهيكلة قواعد بيانات Firestore، الفهارس المركبة (Composite Indexes)، والمزامنة بدون إنترنت. | `npx skills add https://github.com/firebase/agent-skills --skill firebase-firestore-enterprise-native-mode` |
| 5 | `gemini-api-dev` | `google-gemini/gemini-skills` | مهارة رسمية من Google Gemini لبناء طلبات الرؤية الحاسوبية (تحليل جداول المقاسات وملصقات الغسيل) والمخرجات المهيكلة `Structured JSON`. | `npx skills add https://github.com/google-gemini/gemini-skills --skill gemini-api-dev` |
| 6 | `kotlin-android` | `ericrisco/rsc-harness` | تضبط معمارية الكود وفق نمط **UDF (Unidirectional Data Flow)** وفصل طبقات `UI -> Domain -> Data` في مشاريع أندرويد الإنتاجية. | `npx skills add https://github.com/ericrisco/rsc-harness --skill kotlin-android` |
| 7 | `setting-up-compose-hotswan` | `skydoves/compose-performance-skills` | تفعيل التحديث اللحظي الفائق أثناء تطوير واجهات Jetpack Compose على الجهاز أو المحاكي. | `npx skills add https://github.com/skydoves/compose-performance-skills --skill setting-up-compose-hotswan` |

> **ملاحظة**: تم تضمين جميع أوامر التثبيت أعلاه في الملف الجاهز `install-external-skills.sh` داخل هذه الحقيبة لتشغيلها دفعة واحدة داخل مجلد مشروعك.
