# مخطط قاعدة البيانات السحابية (Cloud Firestore & Firebase Storage)

تم تصميم المخطط ليدعم **العمل بدون إنترنت (Offline Persistence)**، سرعة الاستعلام والفلترة، وعزل بيانات كل مستخدم بشكل كامل.

## 1. هيكلة مستندات Cloud Firestore

### أ. المستند الرئيسي للمستخدم: `users/{uid}`
```json
{
  "uid": "google_auth_uid_123",
  "displayName": "خليل قريشي",
  "email": "user@example.com",
  "photoUrl": "https://...",
  "gender": "MALE", // "MALE" | "FEMALE"
  "heightCm": 165.0,
  "weightKg": 62.0,
  "preferredFit": "REGULAR", // "SLIM" | "REGULAR" | "OVERSIZED"
  "avatarConfig": {
    "skinToneHex": "#E0AC69",
    "hairStyleId": "hair_short_04",
    "hairColorHex": "#1C1C1C",
    "facialHairId": "beard_trimmed_02",
    "glassesId": "glasses_rect_black",
    "bodyBuild": "ATHLETIC",
    "customAvatarOverlayUrl": "https://firebasestorage.../avatar_face.png"
  },
  "updatedAt": 1796482000000
}
```

### ب. القياسات الدقيقة للمستخدم: `users/{uid}/measurements/body_profile`
```json
{
  "standardTopSize": "M",
  "standardBottomSize": "30",
  "shoeSizeEu": 41.0,
  "measurementsCm": {
    "neckCm": 38.0,
    "shoulderWidthCm": 44.5,
    "chestCm": 94.0,
    "waistCm": 78.0,
    "hipsCm": 92.0,
    "sleeveLengthCm": 61.0,
    "torsoLengthCm": 68.0,
    "inseamCm": 76.0,
    "outseamCm": 98.0,
    "thighCm": 54.0,
    "footLengthCm": 26.0
  },
  "lastCalibratedAt": 1796482000000
}
```

### ج. قطع الملابس في الخزانة: `users/{uid}/wardrobe/{garmentId}`
```json
{
  "id": "garment_001",
  "name": "قميص أكسفورد أزرق فاتح",
  "genderCategory": "MALE", // "MALE" | "FEMALE" | "UNISEX"
  "category": "TOPS", // "TOPS" | "BOTTOMS" | "OUTERWEAR" | "DRESSES" | "SHOES" | "ACCESSORIES"
  "subCategory": "BUTTON_SHIRT",
  "brand": "Zara",
  "sizeLabel": "M",
  "garmentDimensionsCm": {
    "chestCm": 100.0,
    "shoulderCm": 45.0,
    "lengthCm": 71.0
  },
  "primaryColorHex": "#33A4FA",
  "colorFamily": "BLUE",
  "seasonTags": ["SPRING", "AUTUMN", "ALL_YEAR"],
  "occasionTags": ["CASUAL", "WORK", "SMART_CASUAL"],
  "imageUrl": "https://firebasestorage.../clean_garment.png",
  "imageSource": "GOOGLE_PRODUCT_MATCH", // "GOOGLE_PRODUCT_MATCH" | "MLKIT_ENHANCED_CAPTURE"
  "avatarOverlayAssetId": "overlay_shirt_blue_01",
  "careProfile": {
    "fabricComposition": "100% Cotton",
    "washTempCelsius": 30,
    "washCycle": "GENTLE",
    "allowBleach": false,
    "tumbleDry": false,
    "ironTemp": "MEDIUM",
    "dryCleanOnly": false,
    "maxWearsBeforeWash": 2,
    "estimatedMaxLifespanWears": 80
  },
  "lifecycleState": {
    "washStatus": "CLEAN", // "CLEAN" | "NEEDS_WASH" | "IN_LAUNDRY"
    "wearsSinceLastWash": 0,
    "totalWearsCount": 14,
    "totalWashCount": 7,
    "conditionScore": 88, // 0 to 100%
    "damageNotes": [] // e.g., ["بهتان طفيف في الياقة"]
  },
  "createdAt": 1796482000000
}
```

### د. الإطلالات المحفوظة: `users/{uid}/outfits/{outfitId}`
```json
{
  "id": "outfit_001",
  "name": "إطلالة العمل الصباحية",
  "garmentIds": ["garment_001", "garment_004", "garment_009"],
  "occasion": "WORK",
  "weatherRangeCelsius": { "min": 18, "max": 26 },
  "previewSnapshotUrl": "https://firebasestorage.../outfit_preview.png",
  "timesWorn": 3,
  "lastWornAt": 1796482000000
}
```

### هـ. حقائب السفر: `users/{uid}/travel_bags/{bagId}`
```json
{
  "id": "bag_001",
  "title": "رحلة عمل - الجزائر العاصمة",
  "destinationCity": "Algiers",
  "durationDays": 3,
  "tripType": "BUSINESS_CASUAL",
  "forecastSummary": "19°C - 23°C غائم جزئياً",
  "packedItems": [
    { "garmentId": "garment_001", "isPacked": true, "assignedDays": [1, 3] },
    { "garmentId": "garment_004", "isPacked": false, "assignedDays": [1, 2, 3] }
  ],
  "createdAt": 1796482000000
}
```

---

## 2. هيكلة التخزين في Firebase Storage
```text
users/{uid}/
├── avatar/
│   └── custom_avatar_head.png          # صورة الشخصية المولدة من السيلفي (512x512 PNG بخلفية شفافة)
├── wardrobe/
│   └── {garmentId}_clean.png           # صورة القطعة النظيفة (WebP/PNG مضغوطة بدقة 1024x1024)
└── outfits/
    └── {outfitId}_snap.png             # لقطة مصغرة للإطلالة الكاملة على الشخصية
```
