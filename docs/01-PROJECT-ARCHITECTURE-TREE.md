# الشجرة المعمارية الكاملة لمشروع الأندرويد وعلاقة الملفات ببعضها

يعتمد المشروع على معمارية **Clean Architecture** مقسمة إلى ثلاث طبقات رئيسية (`Presentation` / `Domain` / `Data`) مع حزمة `core` مشتركة لنظام التصميم والاتصال الشبكي.

```text
app/src/main/java/com/wardrobefit/app/
├── WardrobeFitApplication.kt               # نقطة تهيئة التطبيق، Hilt، و جدولة WorkManager للغسيل والتلف
├── MainActivity.kt                         # الحاوية الرئيسية لـ Jetpack Compose و Navigation و SharedTransitionLayout
│
├── core/                                   # الطبقة المشتركة عبر كل التطبيق
│   ├── designsystem/                       # نظام التصميم الهجين (Neo Brutalism + Material 3 Expressive)
│   │   ├── Color.kt                        # تعريف لوحة الألوان (التدرج الأزرق، الليموني، الكحلي، الرمادي البارد، الأسود والأبيض البارد)
│   │   ├── Theme.kt                        # ثيم التطبيق الرئيسي (Light / Dark) وربطه بـ MotionScheme.expressive()
│   │   ├── Type.kt                         # خطوط Plus Jakarta Sans و IBM Plex Sans Arabic للأوزان والتدرجات
│   │   ├── Shape.kt                        # تعريف الأشكال والزوايا الدائرية (12dp, 16dp, Pill) وأشكال M3 Expressive
│   │   ├── Modifiers.kt                    # معدلات مخصصة: neoBrutalistShadow() بدون تمويه + tactilePress() للضغط الميكانيكي
│   │   └── components/
│   │       ├── NeoBrutalistCard.kt         # بطاقة قياسية بحدود 2dp وظل صلب 4dp اختياري
│   │       ├── NeoBrutalistButton.kt       # زر تفاعلي ينضغط ميكانيكياً عند النقر مع فيزياء نابضية
│   │       ├── NeoBrutalistTag.kt          # شارات الحالة والمقاسات الدائرية (Pill Badges)
│   │       ├── NeoBrutalistTextField.kt    # حقول إدخال المقاسات مع تغيير لون الظل عند التركيز
│   │       └── DecorativeStarsLayer.kt     # طبقة النجوم الهندسية والزخارف المبعثرة في الخلفية
│   ├── network/                            # إعدادات الاتصال بالإنترنت
│   │   ├── NetworkModule.kt                # حقن Retrofit, OkHttp, Moshi/Kotlinx Serialization
│   │   ├── GeminiApiService.kt             # واجهة الاتصال بـ Gemini API (تحليل الصور، جداول المقاسات، التنسيق)
│   │   ├── VisualSearchApiService.kt       # واجهة البحث البصري في صور جوجل لاستخراج صور المنتجات النظيفة
│   │   ├── WeatherApiService.kt            # واجهة جلب حالة الطقس ودرجة الحرارة حسب الموقع
│   │   └── GitHubReleaseApiService.kt      # واجهة فحص أحدث إصدار للتطبيق على مستودع GitHub
│   └── database/                           # التخزين المحلي والتشفير
│       ├── PreferencesDataStore.kt         # حفظ إعدادات التطبيق، الجنس، التحديثات، وتفضيلات الثيم
│       └── ImageFileHelper.kt              # ضغط الصور، قصها، وحفظها مؤقتاً قبل الرفع أو المعالجة
│
├── domain/                                 # طبقة منطق الأعمال النقي (مستقلة عن أندرويد)
│   ├── model/                              # نماذج البيانات الأساسية
│   │   ├── UserProfile.kt                  # بيانات المستخدم (الاسم، الجنس، الطول، الوزن، بيانات الشخصية)
│   │   ├── BodyMeasurements.kt             # جميع قياسات الجسم بالسنتيمتر (أكتاف، صدر، خصر، أرداف، ساق، قدم)
│   │   ├── ClothingItem.kt                 # نموذج قطعة الملابس (الفئة، اللون، المقاس، صورة المنتج، حالة الغسيل، نسبة التلف)
│   │   ├── CareInstructions.kt             # تعليمات الغسيل المستخرجة من الملصق (الحرارة، الكي، التبييض، أقصى عدد لبسات)
│   │   ├── Outfit.kt                       # نموذج الإطلالة المنسقة (مجموعة قطع + المناسبة + الطقس المناسب)
│   │   ├── SizeComparisonResult.kt         # نتيجة مقارنة قطعة ملابس بقياسات المستخدم (نسبة التطابق + ملاحظات كل منطقة)
│   │   ├── TravelPackingList.kt            # قائمة تجهيز حقيبة السفر (الوجهة، المدة، القطع المختارة، قائمة التحقق)
│   │   └── AppReleaseInfo.kt               # معلومات التحديث القادم من GitHub (رقم الإصدار، رابط APK، سجل التغييرات)
│   ├── repository/                         # واجهات المستودعات (Interfaces)
│   │   ├── AuthRepository.kt
│   │   ├── WardrobeRepository.kt
│   │   ├── SizingRepository.kt
│   │   ├── StylistRepository.kt
│   │   └── AppUpdateRepository.kt
│   └── usecase/                            # حالات الاستخدام (Business Logic Units)
│       ├── EstimateBodyMeasurementsUseCase.kt  # تقدير المقاسات بالسنتيمتر تلقائياً من الطول والوزن والجنس
│       ├── CompareGarmentSizeUseCase.kt        # مقارنة أرقام القطعة (يدوي أو مصور) مع قياسات المستخدم
│       ├── ProcessClothingImageUseCase.kt      # البحث عن صورة منتج مطابقة في جوجل أو إزالة الخلفية محلياً
│       ├── ParseCareLabelUseCase.kt            # تحليل صورة ملصق الغسيل وتحويلها لقواعد عناية تلقائية
│       ├── LogOutfitWearUseCase.kt             # تسجيل ارتداء الإطلالة، تحديث عداد الغسيل، وحساب التلف
│       ├── GenerateDailyOutfitUseCase.kt       # اقتراح الإطلالة اليومية بناءً على الطقس والمناسبة وتناسق الألوان
│       ├── GenerateTravelBagUseCase.kt         # بناء حقيبة السفر الذكية حسب الوجهة وعدد الأيام
│       └── CheckGitHubUpdateUseCase.kt         # مقارنة إصدار التطبيق الحالي مع أحدث إصدار على GitHub
│
├── data/                                   # طبقة تنفيذ البيانات والخدمات الخارجية
│   ├── repository/                         # تطبيق واجهات Domain
│   │   ├── FirebaseAuthRepositoryImpl.kt   # تسجيل الدخول بجوجل وإدارة الجلسة
│   │   ├── FirestoreWardrobeRepoImpl.kt    # إدارة الخزانة والملابس في Firestore + Firebase Storage
│   │   ├── FirestoreSizingRepoImpl.kt      # حفظ ومزامنة قياسات الجسم وسجل المقارنات
│   │   ├── AiStylistRepositoryImpl.kt      # ربط Gemini API + Weather API لتوليد التنسيقات وحقائب السفر
│   │   └── GitHubUpdateRepoImpl.kt         # جلب الإصدارات من GitHub وإدارة التحميل
│   └── worker/                             # المهام الخلفية المؤتمتة
│       ├── LaundryReminderWorker.kt        # فحص القطع المتسخة وإرسال تنبيهات تجميع الغسيل
│       └── GitHubUpdateCheckWorker.kt      # فحص دوري صامت للتحديثات في الخلفية
│
└── presentation/                           # طبقة الواجهات وتجربة المستخدم (Jetpack Compose)
    ├── navigation/
    │   └── AppNavGraph.kt                  # خريطة التنقل بين الشاشات مع انتقالات Material 3 Expressive
    ├── onboarding/                         # شاشات البداية وإعداد الملف الشخصي
    │   ├── LoginScreen.kt                  # تسجيل الدخول بحساب جوجل بأسلوب Neo Brutalism
    │   └── ProfileSetupScreen.kt           # إدخال الجنس، الطول، الوزن، والمقاسات الأولية بالسنتيمتر
    ├── home_closet/                        # الشاشة الرئيسية المقسمة (Snapchat Fashion Layout)
    │   ├── HomeClosetScreen.kt             # الشاشة الأم: الشخصية في الأعلى + الصندوق السفلي بتبويبتين (Closet / Sizes)
    │   ├── HomeClosetViewModel.kt          # إدارة حالة الملابس المعروضة، الشخصية، التراجع/الإعادة، وحفظ الإطلالة
    │   └── components/
    │       ├── InteractiveAvatarStage.kt   # منصة عرض الشخصية التفاعلية الكاملة مع أزرار التراجع والطقس والزر العائم
    │       ├── BottomClosetSheet.kt        # الصندوق السفلي المقسم لتبويبتي (الخزانة) و (المقاسات)
    │       ├── GenderCategoryStrip.kt      # شريط فئات الملابس الأفقي المتغير حسب جنس المستخدم
    │       ├── GarmentGridCard.kt          # بطاقة القطعة في الشبكة (صورة نظيفة، شارة الغسيل، شريط الحالة)
    │       └── InlineSizesTabContent.kt    # محتوى تبويبة المقاسات داخل الصندوق السفلي للتحكم السريع
    ├── avatar_studio/                      # شاشة تعديل الشخصية (تُفتح من الزر العائم العلوي)
    │   ├── AvatarEditorScreen.kt           # تخصيص ملامح الشخصية أو رفع صورة سيلفي لتوليد شخصية مطابقة
    │   └── AvatarEditorViewModel.kt
    ├── add_garment/                        # شاشة إضافة قطعة ملابس جديدة
    │   ├── AddGarmentScreen.kt             # تصوير القطعة + اختيار صورة جوجل المطابقة + تصوير ملصق الغسيل
    │   └── AddGarmentViewModel.kt
    ├── garment_detail/                     # شاشة تفاصيل القطعة وتتبع العناية والتلف
    │   ├── GarmentDetailScreen.kt          # عرض تعليمات الغسيل، عداد اللبسات، نسبة التلف، وزر "تم الغسيل"
    │   └── GarmentDetailViewModel.kt
    ├── size_matcher/                       # أداة المقارنة السريعة أثناء التسوق
    │   ├── QuickSizeMatcherScreen.kt       # الوضع الافتراضي (إدخال أرقام القطعة) + وضع الكاميرا (تصوير جدول المقاسات)
    │   └── QuickSizeMatcherViewModel.kt
    ├── stylist_travel/                     # المنسق الذكي وحقيبة السفر
    │   ├── DailyStylistScreen.kt           # اقتراح إطلالة اليوم حسب الطقس والمناسبة مع زر "ارتديتها اليوم"
    │   └── TravelPackingScreen.kt          # مخطط حقيبة السفر السريعة أو الطويلة وقائمة التحقق التفاعلية
    └── settings/                           # شاشة الإعدادات الشاملة والتحديثات
        ├── SettingsScreen.kt               # إدارة حساب جوجل، النسخ الاحتياطي، المظهر، وقسم التحديثات من GitHub
        └── SettingsViewModel.kt
```

---

## كيف تتفاعل الطبقات والملفات مع بعضها؟
1. **تدفق البيانات الأحادي (UDF)**:
   - تقوم الشاشات في `presentation/` بإرسال الأحداث (Events) إلى `ViewModel`، والذي يستدعي حالات الاستخدام في `domain/usecase/`.
   - تستدعي `UseCases` واجهات المستودعات في `domain/repository/` دون معرفة مصدر البيانات (سواء كان Firestore المحلي، السحابة، أو Gemini API).
2. **التزامن بين الشخصية والخزانة (`HomeClosetScreen`)**:
   - عند النقر على أي قطعة في `GarmentGridCard` داخل تبويبة `Closet`، يُحدّث `HomeClosetViewModel` قائمة الطبقات النشطة (`activeLayers`)، فيقوم `InteractiveAvatarStage` فوراً بإلباس القطعة على الشخصية مع انتقال سلس من `Material 3 Expressive` وحفظ الحالة السابقة في مكدس التراجع (`Undo Stack`).
3. **الترابط بين المقاسات والتسوق (`InlineSizesTabContent` $\leftrightarrow$ `QuickSizeMatcherScreen`)**:
   - أي تعديل يجريه المستخدم على قياساته بالسنتيمتر في التبويبة السفلية `Sizes` يُحفظ فوراً في `FirestoreSizingRepoImpl`، ويُستخدم تلقائياً كمرجع في أداة المقارنة السريعة أثناء التسوق (سواء بالإدخال اليدوي للأرقام أو بتصوير جدول مقاسات المتجر).
