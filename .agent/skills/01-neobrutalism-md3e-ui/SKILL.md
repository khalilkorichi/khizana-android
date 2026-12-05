---
name: neobrutalism-md3e-ui
description: Enforce the hybrid Neo Brutalism + Material 3 Expressive (MD3E) design system for Android Jetpack Compose using the project's custom cool palette, hard zero-blur shadows, 2dp borders, rounded corners, and spring physics.
---

# مهارة التصميم: Neo Brutalism + Material 3 Expressive (Android Compose)

## 1. القواعد البصرية الأساسية (مستخلصة من ملفات المهارات المرجعية ومكيفة للأندرويد)
- **الزوايا الدائرية (Rounded Corners)**:
  - يُمنع منعاً باتاً استخدام `0.dp` للبطاقات أو الأزرار.
  - البطاقات القياسية: `RoundedCornerShape(12.dp)`
  - الحاويات والصناديق السفلية: `RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)` أو `16.dp`
  - الأزرار العائمة، الشارات (`Tags/Badges`)، وأيقونات الأدوات الدائرية: `CircleShape` (`999.dp`).
- **الحدود الصلبة (Thick Borders)**:
  - كل بطاقة، زر، حقل إدخال، أو شارة يجب أن تحتوي على حد صلب `BorderStroke(2.dp, borderColor)` (أو `3.dp` للحاويات الرئيسية مثل الصندوق السفلي للخزانة).
  - لون الحدود في الوضع الفاتح: الأسود البارد `#0F111A`.
  - لون الحدود في الوضع الداكن: الأبيض البارد `#F7F9FC`.
- **الظلال الصلبة بدون تمويه (Hard Offset Shadows — Zero Blur)**:
  - القاعدة الأهم: **لا تستخدم `Modifier.shadow()` الافتراضي لأنه ينشئ ظلاً مموهاً (Blurred)**.
  - استخدم دائماً دالة الرسم المخصصة `Modifier.neoBrutalistShadow(offsetX = 4.dp, offsetY = 4.dp)` الموجودة في `references/NeoBrutalistComposeKit.kt`.
  - **الانتقائية في الظلال**: البطاقات التفاعلية والأزرار الرئيسية تأخذ ظلاً `4.dp`، الشارات تأخذ `3.dp`، بينما البطاقات المعلوماتية الفرعية تكتفي بالحدود `2.dp` بدون ظل لخلق تباين بصري مريح.
- **التفاعل الميكانيكي + فيزياء Material 3 Expressive**:
  - عند الضغط على أي زر أو بطاقة: ينزاح العنصر بمقدار `(4.dp, 4.dp)` ويتقلص الظل إلى `0.dp` ليحاكي الضغط الفيزيائي الحقيقي، باستخدام `animateFloatAsState` مع مواصفات نابض `MotionScheme.expressive()` (`dampingRatio = 0.65f, stiffness = 500f`).
  - استخدام `SharedTransitionLayout` للانتقال السلس عند فتح تفاصيل قطعة ملابس أو الانتقال بين الخزانة وأداة المقاسات.
- **الطبقة الزخرفية (Decorative Layer)**:
  - إضافة 3 إلى 4 عناصر زخرفية بسيطة (نجوم رباعية بلون `#E3FF3B` أو `#33A4FA`) في خلفية منصة الشخصية والشاشات الترحيبية باستخدام `Canvas`، مع احترام إعدادات تقليل الحركة في النظام.
- **الخطوط (Typography)**:
  - الإنجليزية: `Plus Jakarta Sans` أو `DM Sans` بأوزان `Bold (700)` و `ExtraBold (800)` مع تفضيل الأحرف الصغيرة الأنيقة (`lowercase`) للعناوين الترحيبية.
  - العربية: `IBM Plex Sans Arabic` أو `Cairo` لضمان وضوح الأرقام والمقاسات (`cm`) وتناسقها مع الحروف اللاتينية.
