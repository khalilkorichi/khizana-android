package com.khizana.app.presentation.avatar_editor

import com.khizana.app.domain.model.Gender
import com.khizana.app.presentation.avatar3d.AvatarCameraMode

/**
 * Ordered horizontal categories in [AvatarEditorScreen], matching the studio editing flow.
 */
enum class AvatarEditorCategory(
    val titleAr: String,
    val cameraMode: AvatarCameraMode,
    val suggestedYawDegrees: Float,
) {
    SELFIE("التوليد من سيلفي", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    SKIN_TONE("درجة لون البشرة", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    HAIRSTYLE("تسريحات الشعر", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    HAIR_COLOR("لون الشعر", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    FACIAL_HAIR("اللحية والشارب", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    FACE_JAW_CHIN("الوجه والفك والذقن", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    EYES("العيون ولون القزحية", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    EYEBROWS("الحواجب", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    NOSE("الأنف", AvatarCameraMode.HEAD_CLOSE_UP, 24f),
    MOUTH_LIPS("الفم والشفاه", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    EARS("الأذنين", AvatarCameraMode.HEAD_CLOSE_UP, 38f),
    GLASSES("النظارات", AvatarCameraMode.HEAD_CLOSE_UP, 0f),
    BODY_BUILD("بنية الجسم", AvatarCameraMode.FULL_BODY, 0f),
}

enum class FaceSculptSubTab(val labelAr: String) {
    FACE("شكل الوجه"),
    JAW("خط الفك"),
    CHIN("الذقن"),
}

data class AvatarFeatureOption(
    val id: String,
    val labelAr: String,
)

data class AvatarColorSwatch(
    val hex: String,
    val labelAr: String,
)

/**
 * Curated, inclusive library of natural tones, hairstyles, facial hair, anatomical face/body shapes,
 * and eyewear options powering the 5-col, 4-col, and 3-col adaptive grids in [AvatarEditorScreen].
 */
object AvatarEditorCatalog {

    // 25 inclusive natural skin tones (5 x 5 grid)
    val skinTones: List<AvatarColorSwatch> = listOf(
        AvatarColorSwatch("#FFF1E6", "فاتح عاجي"),
        AvatarColorSwatch("#FCE4D4", "فاتح دافئ"),
        AvatarColorSwatch("#F8D9C6", "فاتح وردي"),
        AvatarColorSwatch("#F5CFAF", "فاتح ذهبي"),
        AvatarColorSwatch("#F1C27D", "قمحي فاتح"),
        AvatarColorSwatch("#EBC09A", "بيج ناعم"),
        AvatarColorSwatch("#E6B58A", "بيج دافئ"),
        AvatarColorSwatch("#E0AC69", "قمحي متوسط"),
        AvatarColorSwatch("#D8A068", "حنطي فاتح"),
        AvatarColorSwatch("#CF955E", "حنطي ذهبي"),
        AvatarColorSwatch("#C68642", "حنطي دافئ"),
        AvatarColorSwatch("#BC7E4B", "برونزي ناعم"),
        AvatarColorSwatch("#B07040", "كراميل"),
        AvatarColorSwatch("#A6673A", "عسلي داكن"),
        AvatarColorSwatch("#9C5D33", "أسمر فاتح"),
        AvatarColorSwatch("#8D5524", "أسمر دافئ"),
        AvatarColorSwatch("#824C28", "أسمر نحاسي"),
        AvatarColorSwatch("#754223", "أسمر متوسط"),
        AvatarColorSwatch("#6A3B21", "برونزي عميق"),
        AvatarColorSwatch("#5C381F", "بني غني"),
        AvatarColorSwatch("#522E1A", "داكن دافئ"),
        AvatarColorSwatch("#472616", "إسبريسو"),
        AvatarColorSwatch("#3D2013", "داكن عميق"),
        AvatarColorSwatch("#331A10", "أبنوسي دافئ"),
        AvatarColorSwatch("#2A150D", "أبنوسي داكن"),
    )

    // 20 natural & contemporary hair / hijab colors (5 x 4 grid)
    val hairColors: List<AvatarColorSwatch> = listOf(
        AvatarColorSwatch("#141418", "أسود فاحم"),
        AvatarColorSwatch("#1C1C1C", "أسود طبيعي"),
        AvatarColorSwatch("#2C1E16", "بني داكن"),
        AvatarColorSwatch("#3B2416", "إسبريسو"),
        AvatarColorSwatch("#4E2E1D", "كستنائي داكن"),
        AvatarColorSwatch("#6B3F22", "بني دافئ"),
        AvatarColorSwatch("#85522C", "بندقي"),
        AvatarColorSwatch("#9E6B38", "كراميل ذهبي"),
        AvatarColorSwatch("#B88642", "أشقر عسلي"),
        AvatarColorSwatch("#D4AE6A", "أشقر رملي"),
        AvatarColorSwatch("#E4CFA1", "أشقر فاتح"),
        AvatarColorSwatch("#7A2B20", "نحاسي أحمر"),
        AvatarColorSwatch("#A44527", "أحمر زنجبيلي"),
        AvatarColorSwatch("#5B2336", "عنابي"),
        AvatarColorSwatch("#252943", "كحلي أنيق"),
        AvatarColorSwatch("#33536B", "أزرق حجري"),
        AvatarColorSwatch("#2E5245", "أخضر زمردي"),
        AvatarColorSwatch("#6D6F7A", "رمادي فحمي"),
        AvatarColorSwatch("#A9AEB8", "فضي"),
        AvatarColorSwatch("#DEE0ED", "بلاتيني"),
    )

    // 12 iris colors
    val eyeColors: List<AvatarColorSwatch> = listOf(
        AvatarColorSwatch("#221712", "أسود عميق"),
        AvatarColorSwatch("#3B2417", "بني داكن"),
        AvatarColorSwatch("#5C3A21", "بني دافئ"),
        AvatarColorSwatch("#7E552F", "عسلي"),
        AvatarColorSwatch("#9C7438", "كهرماني"),
        AvatarColorSwatch("#6E7342", "بندقي أخضر"),
        AvatarColorSwatch("#3E6B48", "أخضر زمردي"),
        AvatarColorSwatch("#5D8A78", "أخضر رمادي"),
        AvatarColorSwatch("#3D6B99", "أزرق بحري"),
        AvatarColorSwatch("#5E97C7", "أزرق سماوي"),
        AvatarColorSwatch("#6B7785", "رمادي فولاذي"),
        AvatarColorSwatch("#6A588F", "بنفسجي هادئ"),
    )

    // 10 natural lip shades
    val lipColors: List<AvatarColorSwatch> = listOf(
        AvatarColorSwatch("#D99B8C", "طبيعي فاتح"),
        AvatarColorSwatch("#C98276", "وردي طبيعي"),
        AvatarColorSwatch("#BD6F67", "خوخي دافئ"),
        AvatarColorSwatch("#AD5F5C", "وردي عميق"),
        AvatarColorSwatch("#9B524E", "توتي ناعم"),
        AvatarColorSwatch("#8B4646", "عنابي هادئ"),
        AvatarColorSwatch("#B86E58", "تيراكوتا"),
        AvatarColorSwatch("#965E4D", "كاكاو ناعم"),
        AvatarColorSwatch("#7D4B3E", "بني دافئ"),
        AvatarColorSwatch("#69373B", "برقوقي"),
    )

    // 12 Male Hairstyles (4 x 3 grid)
    val maleHairstyles: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("hair_bald", "أصلع"),
        AvatarFeatureOption("hair_buzz", "قصير جداً"),
        AvatarFeatureOption("hair_short_01", "قصير كلاسيكي"),
        AvatarFeatureOption("hair_fade_03", "تدرج جانبي"),
        AvatarFeatureOption("hair_side_part", "فرقة جانبية"),
        AvatarFeatureOption("hair_quiff", "مرفوع عصري"),
        AvatarFeatureOption("hair_curly_02", "مجعد متوسط"),
        AvatarFeatureOption("hair_textured_crop", "قصير متدرج"),
        AvatarFeatureOption("hair_medium_wavy", "متوسط مموج"),
        AvatarFeatureOption("hair_curtains", "فرقة وسطية"),
        AvatarFeatureOption("hair_long_straight", "طويل ناعم"),
        AvatarFeatureOption("hair_man_bun", "مرفوع خلفي"),
    )

    // 12 Female Hairstyles & Hijab styles (4 x 3 grid)
    val femaleHairstyles: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("hair_long_wavy_01", "طويل مموج"),
        AvatarFeatureOption("hair_long_straight", "طويل أملس"),
        AvatarFeatureOption("hair_bob_02", "بوب ناعم"),
        AvatarFeatureOption("hair_lob_layered", "متوسط مدرج"),
        AvatarFeatureOption("hair_pixie", "قصير عصري"),
        AvatarFeatureOption("hair_curly_vol", "مجعد كثيف"),
        AvatarFeatureOption("hair_ponytail", "ذيل حصان"),
        AvatarFeatureOption("hair_high_bun", "كعكة علوية"),
        AvatarFeatureOption("hair_braids", "ضفائر أنيقة"),
        AvatarFeatureOption("hair_hijab_03", "حجاب كلاسيكي"),
        AvatarFeatureOption("hair_hijab_modern", "حجاب عصري"),
        AvatarFeatureOption("hair_hijab_draped", "شيلة منسدلة"),
    )

    fun hairstylesForGender(gender: Gender): List<AvatarFeatureOption> =
        if (gender == Gender.MALE) maleHairstyles else femaleHairstyles

    // 8 Facial Hair options (4 x 2 grid)
    val facialHairOptions: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("none", "بدون لحية"),
        AvatarFeatureOption("beard_stubble", "لحية خفيفة"),
        AvatarFeatureOption("beard_trimmed_01", "لحية مهذبة"),
        AvatarFeatureOption("beard_boxed", "لحية محددة"),
        AvatarFeatureOption("beard_full_02", "لحية كثيفة"),
        AvatarFeatureOption("beard_goatee", "لحية ذقن"),
        AvatarFeatureOption("mustache_classic", "شارب كلاسيكي"),
        AvatarFeatureOption("mustache_light", "شارب خفيف"),
    )

    // 6 Face Shapes (3 x 2 grid)
    val faceShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("face_oval", "بيضاوي"),
        AvatarFeatureOption("face_round", "دائري"),
        AvatarFeatureOption("face_square", "مربع"),
        AvatarFeatureOption("face_oblong", "مستطيل"),
        AvatarFeatureOption("face_heart", "قلبي"),
        AvatarFeatureOption("face_diamond", "ماسي"),
    )

    // 6 Jaw Shapes (3 x 2 grid)
    val jawShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("jaw_soft", "فك ناعم"),
        AvatarFeatureOption("jaw_balanced", "فك متوازن"),
        AvatarFeatureOption("jaw_defined", "فك محدد"),
        AvatarFeatureOption("jaw_wide", "فك عريض"),
        AvatarFeatureOption("jaw_sharp", "فك حاد"),
        AvatarFeatureOption("jaw_angular", "فك زاوي"),
    )

    // 6 Chin Shapes (3 x 2 grid)
    val chinShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("chin_soft", "ذقن ناعم"),
        AvatarFeatureOption("chin_pointed", "ذقن مدبب"),
        AvatarFeatureOption("chin_balanced", "ذقن متوسط"),
        AvatarFeatureOption("chin_wide", "ذقن عريض"),
        AvatarFeatureOption("chin_prominent", "ذقن بارز"),
        AvatarFeatureOption("chin_cleft", "ذقن مشقوق"),
    )

    // 6 Eye Shapes (3 x 2 grid)
    val eyeShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("eye_almond", "لوزية"),
        AvatarFeatureOption("eye_wide", "واسعة"),
        AvatarFeatureOption("eye_narrow", "ضيقة"),
        AvatarFeatureOption("eye_hooded", "مبطنة"),
        AvatarFeatureOption("eye_upturned", "مسحوبة"),
        AvatarFeatureOption("eye_round", "دائرية"),
    )

    // 6 Eyebrow Shapes (3 x 2 grid)
    val eyebrowShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("brow_natural", "طبيعية"),
        AvatarFeatureOption("brow_thick", "سميكة"),
        AvatarFeatureOption("brow_thin", "رفيعة"),
        AvatarFeatureOption("brow_arched", "مقوسة"),
        AvatarFeatureOption("brow_straight", "مستقيمة"),
        AvatarFeatureOption("brow_bold", "كثيفة بارزة"),
    )

    // 6 Nose Shapes (3 x 2 grid)
    val noseShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("nose_straight", "مستقيم"),
        AvatarFeatureOption("nose_small", "صغير ناعم"),
        AvatarFeatureOption("nose_medium", "متوسط"),
        AvatarFeatureOption("nose_wide", "عريض"),
        AvatarFeatureOption("nose_upturned", "مرتفع"),
        AvatarFeatureOption("nose_aquiline", "مقوس قليلاً"),
    )

    // 8 Mouth & Lip Shapes (3-col grid matching reference screenshot #1)
    val mouthShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("mouth_thin", "شفاه رفيعة"),
        AvatarFeatureOption("mouth_medium", "متوسطة"),
        AvatarFeatureOption("mouth_full", "ممتلئة"),
        AvatarFeatureOption("mouth_soft_smile", "ابتسامة هادئة"),
        AvatarFeatureOption("mouth_wide", "عريضة"),
        AvatarFeatureOption("mouth_bow", "مقوسة محددة"),
        AvatarFeatureOption("mouth_lower_full", "سفلية ممتلئة"),
        AvatarFeatureOption("mouth_natural", "طبيعية متوازنة"),
    )

    // 6 Ear Shapes (3 x 2 grid)
    val earShapes: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("ear_small", "صغيرة"),
        AvatarFeatureOption("ear_medium", "متوسطة"),
        AvatarFeatureOption("ear_close", "ملتصقة"),
        AvatarFeatureOption("ear_prominent", "بارزة قليلاً"),
        AvatarFeatureOption("ear_wide", "عريضة"),
        AvatarFeatureOption("ear_tapered", "محددة"),
    )

    // 8 Glasses options (4 x 2 grid)
    val glassesOptions: List<AvatarFeatureOption> = listOf(
        AvatarFeatureOption("none", "بدون نظارة"),
        AvatarFeatureOption("glasses_rect_black", "طبية مستطيلة"),
        AvatarFeatureOption("glasses_round_thin", "طبية دائرية"),
        AvatarFeatureOption("glasses_wire_gold", "إطار رفيع"),
        AvatarFeatureOption("glasses_bold_square", "إطار سميك"),
        AvatarFeatureOption("sunglasses_classic", "شمسية كلاسيكية"),
        AvatarFeatureOption("sunglasses_lime", "شمسية عصرية"),
        AvatarFeatureOption("sunglasses_aviator", "أفياتور"),
    )

    fun categoriesForGender(gender: Gender, includeFacialHairForFemale: Boolean = false): List<AvatarEditorCategory> {
        return AvatarEditorCategory.entries.filter { cat ->
            if (cat == AvatarEditorCategory.FACIAL_HAIR && gender == Gender.FEMALE && !includeFacialHairForFemale) {
                false
            } else {
                true
            }
        }
    }
}
