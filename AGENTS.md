# AGENTS.md — الدستور الهندسي والتوجيهي لتطوير تطبيق الخزانة والمقاسات الذكي

## 1. هوية المشروع والرؤية التقنية
- **نوع التطبيق**: تطبيق أندرويد أصيل (Native Android) موجه للإطلاق التجاري على **Google Play Store**.
- **الفئة المستهدفة**: الرجال والنساء (الواجهة، القياسات، وفئات الملابس تتكيف ديناميكياً حسب جنس المستخدم).
- **المكدس التقني الإلزامي (Tech Stack)**:
  - **اللغة**: Kotlin 2.1+ مع Coroutines و StateFlow.
  - **واجهة المستخدم**: Jetpack Compose + **Material 3 Expressive (`1.5.0-alpha+`)** + نظام **Neo Brutalism** المخصص.
  - **المعمارية**: Clean Architecture + MVVM / MVI (Unidirectional Data Flow: `UI -> Domain -> Data`) مع حقن التبعيات عبر **Hilt (Dagger)**.
  - **السحابة والمصادقة**: Firebase Authentication (Google Sign-In عبر Credential Manager)، Cloud Firestore (مع تفعيل Offline Persistence)، و Firebase Storage.
  - **الذكاء الاصطناعي والرؤية الحاسوبية**: Google Gemini API (Multimodal Vision + Structured JSON Output)، Google ML Kit (Subject Segmentation لإزالة الخلفية محلياً + Text Recognition)، و Google Custom Search / Cloud Vision للبحث البصري عن صور المنتجات.
  - **محرك الشخصية ثلاثية الأبعاد (3D Avatar Engine)**: **Google Filament** عبر **`SceneView`** (`io.github.sceneview:sceneview:4.0.0`) لعرض مجسمات `glTF 2.0 (.glb)` بخامات **Soft Matte PBR**، إضاءة استوديو ثلاثية + IBL، تدوير تفاعلي 360° بلمس سلس مع قصور ذاتي (Inertia)، وكاميرا مزدوجة (`Full-Body` ↔ `Head Close-Up`) بفيزياء `Material 3 Expressive`.
  - **الطقس**: Open-Meteo API / WeatherAPI لجلب حالة الطقس ودرجة الحرارة حسب الموقع الجغرافي.
  - **التحديث الذاتي**: GitHub REST API (`/repos/{owner}/{repo}/releases/latest`) لفحص الإصدارات وتحديث التطبيق.

---

## 2. القواعد الذهبية غير القابلة للكسر (Non-Negotiable Rules)
1. **هوية التصميم (Neo Brutalism + M3 Expressive)**:
   - يُمنع استخدام زوايا حادة `0.dp` للبطاقات؛ الزوايا القياسية هي `12.dp` للبطاقات، `16.dp` للحاويات السفلية، و `CircleShape` (`999.dp`) للأزرار العائمة والشارات.
   - كل عنصر تفاعلي أو بطاقة رئيسية يمتلك حدوداً صلبة `2.dp` بلون الأسود البارد `#0F111A` (في الوضع الفاتح) أو الأبيض البارد `#F7F9FC` (في الوضع الداكن).
   - الظلال صلبة بدون أي تمويه (`Blur = 0.dp`) بإزاحة `4.dp x 4.dp`، وتنضغط ميكانيكياً عند اللمس (`translate(4.dp, 4.dp)` واختفاء الظل) مع استخدام فيزياء النوابض من `MotionScheme.expressive()`.
   - الالتزام الصارم بلوحة الألوان المعتمدة في `.agent/skills/01-neobrutalism-md3e-ui/DESIGN_TOKENS.md`.
2. **تجربة الشاشة الرئيسية ومحرك الشخصية 3D (Snapchat Fashion Style)**:
   - الشاشة الرئيسية مقسمة رأسياً: النصف العلوي يعرض الشخصية ثلاثية الأبعاد الكاملة (`Avatar3DStage` عبر **Google Filament + SceneView**) مرتدية القطع المختارة مع تدوير 360° بلمس سلس وقصور ذاتي، انتقال كاميرا سلس بين وضع الجسم الكامل (`Full-Body`) وتقريب الرأس (`Head Close-Up`)، وزر علوي عائم لتعديل الشخصية؛ والنصف السفلي عبارة عن صندوق تفاعلي يحتوي على تبويبتين رئيسيتين فقط في الأسفل: **الخزانة (Closet)** و **المقاسات (Sizes)**، وداخل تبويبة الخزانة شريط أيقونات أفقي لفئات الملابس حسب الجنس.
   - **قاعدة جودة المجسمات 3D**: يُمنع منعاً باتاً رسم الشخصية بـ 2D Canvas مسطح أو تجميع أشكال هندسية بدائية (كرات/أسطوانات/مكعبات)؛ تُعتمد مجسمات **glTF 2.0 (`.glb`)** الاحترافية داخل `app/src/main/assets/models/` مع دعم ربط العقد (`Nodes`) وتلوين خامات PBR ديناميكياً وتكييف النسب حسب الطول والوزن.
3. **العمل بدون إنترنت أولاً (Offline-First)**:
   - يجب أن تبقى مقاسات المستخدم (`cm`) وخزانته متاحة بالكامل داخل المتاجر حتى بدون اتصال بالإنترنت عبر Firestore Cache، وتتم المزامنة تلقائياً عند توفر الشبكة.
4. **أمان المفاتيح والبيانات**:
   - تُحفظ مفاتيح APIs (مثل Gemini API Key) في `local.properties` / `BuildConfig` ولا تُرفع أبداً إلى مستودع GitHub العام.
   - تُعزل بيانات كل مستخدم في Firestore تحت المسار `/users/{uid}/...` مع قواعد أمان صارمة.
5. **قاعدة واجهة المستخدم النهائي فقط (Zero Developer Metadata in UI)**:
   - يُمنع منعاً باتاً كتابة أي نص تقني، اسم مكتبة برمجية (مثل Neo Brutalism أو M3 Expressive أو Firestore أو Firebase أو HotSwan)، رقم مرحلة (Phase)، كود لون (HEX)، أو تعليمات اختبار موجهة للمطور داخل شاشات التطبيق الفعلية في أي إصدار (Debug أو Release).
   - أي شاشة استعراض لاختبار المكونات البصرية يجب أن تُوضع حصراً داخل دوال `@Preview` في Android Studio ولا تُعرض أبداً داخل مسار تنقل التطبيق الحقيقي (`AppNavGraph`).
   - جميع النصوص الظاهرة للمستخدم يجب أن تكون نصوصاً طبيعية موجهة لصاحب الخزانة فقط.

---

## 3. خريطة المهارات المتاحة (Skill Routing Table)
قبل تنفيذ أي مهمة، يجب على الوكيل قراءة ملف `SKILL.md` الخاص بالمجال المطلوب:
- **تصميم الواجهة، الثيم، الألوان، الظلال، والانتقالات**: `.agent/skills/01-neobrutalism-md3e-ui/SKILL.md`
- **الشاشة الرئيسية المقسمة، نظام طبقات الشخصية، وتوليد الشخصية من سيلفي**: `.agent/skills/02-snapchat-closet-avatar-engine/SKILL.md`
- **ملف المقاسات (`cm`)، معادلات التقدير، ومقارنة التسوق السريعة بالكاميرا واليدوي**: `.agent/skills/03-smart-sizing-and-scanner/SKILL.md`
- **إضافة الملابس، البحث البصري عن صور المنتجات، ملصقات الغسيل، وأتمتة التلف**: `.agent/skills/04-wardrobe-vision-and-care/SKILL.md`
- **تنسيق الإطلالات اليومية حسب الطقس والمناسبة + حقيبة السفر**: `.agent/skills/05-ai-stylist-weather-travel/SKILL.md`
- **تسجيل الدخول بجوجل، مزامنة Firestore، والنسخ الاحتياطي**: `.agent/skills/06-firebase-google-auth-sync/SKILL.md`
- **صفحة الإعدادات وفحص تحديثات التطبيق من GitHub Releases**: `.agent/skills/07-github-inapp-updater/SKILL.md`

---

## 4. خطة التنفيذ المرحلية (Phased Implementation Roadmap)
- **المرحلة 1 (Foundation & Design System)**: إعداد المشروع، المكتبات، Hilt، ونظام `NeoBrutalism + M3 Expressive` بالكامل مع مكونات `NeoBrutalistCard` و `NeoBrutalistButton`.
- **المرحلة 2 (Auth & Onboarding)**: تسجيل الدخول بحساب جوجل، شاشة اختيار الجنس وإدخال الطول والوزن والمقاسات الأولية بالسنتيمتر، وبناء الشخصية الأولية.
- **المرحلة 3 (Main Split-Screen Closet & Avatar Studio)**: بناء الشاشة الرئيسية المقسمة (الشخصية + التبويبتان السفليتان Closet & Sizes + زر تعديل الشخصية العائم + Selfie-to-Avatar).
- **المرحلة 4 (Smart Ingestion & Care Automation)**: إضافة القطع عبر الكاميرا، البحث البصري عن صور المنتجات أو عزل الخلفية، قراءة ملصقات الغسيل، ومحرك تتبع الارتداء والغسيل والتلف (`WorkManager`).
- **المرحلة 5 (Shopping Size Matcher & AI Stylist)**: أداة مقارنة المقاسات السريعة (اليدوي + مسح جداول المقاسات)، منسق الإطلالات اليومي المرتبط بالطقس، ومخطط حقيبة السفر.
- **المرحلة 6 (Settings, Backup & GitHub Self-Updater)**: شاشة الإعدادات الشاملة، تصدير واستيراد النسخ الاحتياطية، ومحرك فحص وتثبيت التحديثات من GitHub.
