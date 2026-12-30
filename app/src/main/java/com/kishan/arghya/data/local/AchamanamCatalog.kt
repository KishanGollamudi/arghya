package com.kishan.arghya.data.local

import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.BodyTouchCue

data class AchamanamSequence(
    val type: AchamanamType,
    val titleDevanagari: String,
    val titleIast: String,
    val subtitle: String,
    val actionBadges: List<String>,
    val mantraDevanagari: String,
    val mantraIast: String,
    val instruction: String,
    val hasSwaraMarks: Boolean,
    val touchCues: List<BodyTouchCue>
)

/**
 * Complete offline Krishna Yajurveda Āchamanam catalog supporting all three
 * traditional sequences: Purāṇācamanam (24 Keśava names + optional 12-name
 * Acyuta/Ananta/Govinda variant), Smṛtyācamanam, and Swara-coded Śrautācamanam.
 */
object AchamanamCatalog {

    fun sequenceFor(
        type: AchamanamType,
        puranaTwelveNameVariant: Boolean = false
    ): AchamanamSequence = when (type) {
        AchamanamType.PURANA -> if (puranaTwelveNameVariant) purana12Sequence else purana24Sequence
        AchamanamType.SMRITI -> smritiSequence
        AchamanamType.SRAUTA -> srautaSequence
    }

    val purana24Sequence = AchamanamSequence(
        type = AchamanamType.PURANA,
        titleDevanagari = "पुराणाचमनम् (२४ केशव नामानि)",
        titleIast = "Purāṇācamanam (24 Keśava Names)",
        subtitle = "3 sips + 21 body-touch consecrations",
        actionBadges = listOf("Face East/North", "Gokarṇa Mudrā", "Sip 3×", "24 Names"),
        mantraDevanagari = "ॐ केशवाय स्वाहा ॥ ॐ नारायणाय स्वाहा ॥ ॐ माधवाय स्वाहा ॥\n" +
            "ॐ गोविन्दाय नमः । विष्णवे नमः । मधुसूदनाय नमः । त्रिविक्रमाय नमः । वामनाय नमः । श्रीधराय नमः ।\n" +
            "हृषीकेशाय नमः । पद्मनाभाय नमः । दामोदराय नमः । सङ्कर्षणाय नमः । वासुदेवाय नमः । प्रद्युम्नाय नमः ।\n" +
            "अनिरुद्धाय नमः । पुरुषोत्तमाय नमः । अधोक्षजाय नमः । नारसिंहाय नमः । अच्युताय नमः । जनार्दनाय नमः ।\n" +
            "उपेन्द्राय नमः । हरये नमः । श्रीकृष्णाय नमः ॥",
        mantraIast = "Oṃ Keśavāya svāhā | Oṃ Nārāyaṇāya svāhā | Oṃ Mādhavāya svāhā |\n" +
            "Oṃ Govindāya namaḥ | Viṣṇave namaḥ | Madhusūdanāya namaḥ | Trivikramāya namaḥ | Vāmanāya namaḥ | Śrīdharāya namaḥ |\n" +
            "Hṛṣīkeśāya namaḥ | Padmanābhāya namaḥ | Dāmodarāya namaḥ | Saṅkarṣaṇāya namaḥ | Vāsudevāya namaḥ | Pradyumnāya namaḥ |\n" +
            "Aniruddhāya namaḥ | Puruṣottamāya namaḥ | Adhokṣajāya namaḥ | Nārasiṃhāya namaḥ | Acyutāya namaḥ | Janārdanāya namaḥ |\n" +
            "Upendrāya namaḥ | Haraye namaḥ | Śrīkṛṣṇāya namaḥ ||",
        instruction = "Form a gentle cup (Gokarṇa mudrā) with the right palm, sip water three times with Keśava, Nārāyaṇa, and Mādhava, then touch each part sequentially with the remaining 21 names.",
        hasSwaraMarks = false,
        touchCues = listOf(
            BodyTouchCue("pa_1", "ॐ केशवाय स्वाहा", "Oṃ Keśavāya svāhā", "Sip 1 · Brahma-tīrtha (base of right thumb)"),
            BodyTouchCue("pa_2", "ॐ नारायणाय स्वाहा", "Oṃ Nārāyaṇāya svāhā", "Sip 2 · Brahma-tīrtha (base of right thumb)"),
            BodyTouchCue("pa_3", "ॐ माधवाय स्वाहा", "Oṃ Mādhavāya svāhā", "Sip 3 · Brahma-tīrtha (base of right thumb)"),
            BodyTouchCue("pa_4", "ॐ गोविन्दाय नमः", "Oṃ Govindāya namaḥ", "Wash/wipe right palm with left"),
            BodyTouchCue("pa_5", "ॐ विष्णवे नमः", "Oṃ Viṣṇave namaḥ", "Wash/wipe left palm with right"),
            BodyTouchCue("pa_6", "ॐ मधुसूदनाय नमः", "Oṃ Madhusūdanāya namaḥ", "Wipe upper lip (right to left, thumb base)"),
            BodyTouchCue("pa_7", "ॐ त्रिविक्रमाय नमः", "Oṃ Trivikramāya namaḥ", "Wipe lower lip (right to left, thumb base)"),
            BodyTouchCue("pa_8", "ॐ वामनाय नमः", "Oṃ Vāmanāya namaḥ", "Touch right cheek with fingertips"),
            BodyTouchCue("pa_9", "ॐ श्रीधराय नमः", "Oṃ Śrīdharāya namaḥ", "Touch left cheek with fingertips"),
            BodyTouchCue("pa_10", "ॐ हृषीकेशाय नमः", "Oṃ Hṛṣīkeśāya namaḥ", "Wash right hand (back & fingers)"),
            BodyTouchCue("pa_11", "ॐ पद्मनाभाय नमः", "Oṃ Padmanābhāya namaḥ", "Wash left hand (back & fingers)"),
            BodyTouchCue("pa_12", "ॐ दामोदराय नमः", "Oṃ Dāmodarāya namaḥ", "Sprinkle/touch both feet"),
            BodyTouchCue("pa_13", "ॐ सङ्कर्षणाय नमः", "Oṃ Saṅkarṣaṇāya namaḥ", "Touch lips/chin with joined fingers"),
            BodyTouchCue("pa_14", "ॐ वासुदेवाय नमः", "Oṃ Vāsudevāya namaḥ", "Touch right nostril (thumb & index)"),
            BodyTouchCue("pa_15", "ॐ प्रद्युम्नाय नमः", "Oṃ Pradyumnāya namaḥ", "Touch left nostril (thumb & index)"),
            BodyTouchCue("pa_16", "ॐ अनिरुद्धाय नमः", "Oṃ Aniruddhāya namaḥ", "Touch right eye (thumb & ring)"),
            BodyTouchCue("pa_17", "ॐ पुरुषोत्तमाय नमः", "Oṃ Puruṣottamāya namaḥ", "Touch left eye (thumb & ring)"),
            BodyTouchCue("pa_18", "ॐ अधोक्षजाय नमः", "Oṃ Adhokṣajāya namaḥ", "Touch right ear (thumb & little)"),
            BodyTouchCue("pa_19", "ॐ नारसिंहाय नमः", "Oṃ Nārasiṃhāya namaḥ", "Touch left ear (thumb & little)"),
            BodyTouchCue("pa_20", "ॐ अच्युताय नमः", "Oṃ Acyutāya namaḥ", "Touch navel (thumb & fingertips)"),
            BodyTouchCue("pa_21", "ॐ जनार्दनाय नमः", "Oṃ Janārdanāya namaḥ", "Touch heart with open right palm"),
            BodyTouchCue("pa_22", "ॐ उपेन्द्राय नमः", "Oṃ Upendrāya namaḥ", "Touch crown of head"),
            BodyTouchCue("pa_23", "ॐ हरये नमः", "Oṃ Haraye namaḥ", "Touch right shoulder/arm"),
            BodyTouchCue("pa_24", "ॐ श्रीकृष्णाय नमः", "Oṃ Śrīkṛṣṇāya namaḥ", "Touch left shoulder/arm & fold palms")
        )
    )

    val purana12Sequence = AchamanamSequence(
        type = AchamanamType.PURANA,
        titleDevanagari = "पुराणाचमनम् (अच्युत·अनन्त·गोविन्द — १२)",
        titleIast = "Purāṇācamanam (12-Name Regional)",
        subtitle = "3 sips (Acyuta, Ananta, Govinda) + 9 touches",
        actionBadges = listOf("Regional 12-Name", "Sip 3×", "Touch Sequence"),
        mantraDevanagari = "ॐ अच्युताय नमः ॥ ॐ अनन्ताय नमः ॥ ॐ गोविन्दाय नमः ॥\n" +
            "केशव नारायण । माधव गोविन्द । विष्णो मधुसूदन । त्रिविक्रम वामन । श्रीधर हृषीकेश । पद्मनाभ दामोदर ॥",
        mantraIast = "Oṃ Acyutāya namaḥ | Oṃ Anantāya namaḥ | Oṃ Govindāya namaḥ |\n" +
            "Keśava Nārāyaṇa | Mādhava Govinda | Viṣṇo Madhusūdana | Trivikrama Vāmana | Śrīdhara Hṛṣīkeśa | Padmanābha Dāmodara ||",
        instruction = "Compact 12-name regional variant commonly practiced in Smārta & South Indian households using Acyutāya, Anantāya, and Govindāya for the three sips.",
        hasSwaraMarks = false,
        touchCues = listOf(
            BodyTouchCue("p12_1", "ॐ अच्युताय नमः", "Oṃ Acyutāya namaḥ", "Sip 1 · Brahma-tīrtha"),
            BodyTouchCue("p12_2", "ॐ अनन्ताय नमः", "Oṃ Anantāya namaḥ", "Sip 2 · Brahma-tīrtha"),
            BodyTouchCue("p12_3", "ॐ गोविन्दाय नमः", "Oṃ Govindāya namaḥ", "Sip 3 · Brahma-tīrtha"),
            BodyTouchCue("p12_4", "केशव · नारायण", "Keśava · Nārāyaṇa", "Touch right & left cheeks (thumbs)"),
            BodyTouchCue("p12_5", "माधव · गोविन्द", "Mādhava · Govinda", "Touch right & left eyes (ring finger)"),
            BodyTouchCue("p12_6", "विष्णो · मधुसूदन", "Viṣṇo · Madhusūdana", "Touch right & left nostrils (index finger)"),
            BodyTouchCue("p12_7", "त्रिविक्रम · वामन", "Trivikrama · Vāmana", "Touch right & left ears (little finger)"),
            BodyTouchCue("p12_8", "श्रीधर · हृषीकेश", "Śrīdhara · Hṛṣīkeśa", "Touch right & left shoulders (middle finger)"),
            BodyTouchCue("p12_9", "पद्मनाभ · दामोदर", "Padmanābha · Dāmodara", "Touch navel & crown of head (palm)")
        )
    )

    val smritiSequence = AchamanamSequence(
        type = AchamanamType.SMRITI,
        titleDevanagari = "स्मृत्याचमनम् (आचम्य परिमार्जन विधिः)",
        titleIast = "Smṛtyācamanam",
        subtitle = "Classical Dharmaśāstra silent purification sequence",
        actionBadges = listOf("Silent Purification", "Wash Hands", "Sip 3×", "Wipe 2×"),
        mantraDevanagari = "हस्ताववनिज्य । त्रिराचामेत् । द्विः परिमृज्य । सकृदुपस्पृश्य ।\n" +
            "पादौ । शिरः । चक्षुषी । नासिके । श्रोत्रे । हृदयम् ॥",
        mantraIast = "Hastāvavanijya | Trirācāmet | Dviḥ parimṛjya | Sakṛdupaspr̥śya |\n" +
            "Pādau | Śiraḥ | Cakṣuṣī | Nāsike | Śrotre | Hṛdayam ||",
        instruction = "Perform silently with focused awareness (without loud chanting) as prescribed in the Smṛtis and Āpastamba Dharma Sūtra.",
        hasSwaraMarks = false,
        touchCues = listOf(
            BodyTouchCue("sm_1", "हस्ताववनिज्य", "Hastāvavanijya", "Wash both hands cleanly with water"),
            BodyTouchCue("sm_2", "त्रिराचामेत्", "Trirācāmet", "Sip water silently 3× from base of right thumb"),
            BodyTouchCue("sm_3", "द्विः परिमृज्य", "Dviḥ parimṛjya", "Wipe lips twice right-to-left with thumb base"),
            BodyTouchCue("sm_4", "सकृदुपस्पृश्य", "Sakṛdupaspr̥śya", "Touch lips once lightly with joined fingertips"),
            BodyTouchCue("sm_5", "पादौ", "Pādau", "Sprinkle a drop of water toward both feet"),
            BodyTouchCue("sm_6", "शिरः", "Śiraḥ", "Touch crown of head with damp fingertips"),
            BodyTouchCue("sm_7", "चक्षुषी", "Cakṣuṣī", "Touch right & left eyes (thumb + ring finger)"),
            BodyTouchCue("sm_8", "नासिके", "Nāsike", "Touch right & left nostrils (thumb + index finger)"),
            BodyTouchCue("sm_9", "श्रोत्रे", "Śrotre", "Touch right & left ears (thumb + little finger)"),
            BodyTouchCue("sm_10", "हृदयम्", "Hṛdayam", "Touch heart gently with open right palm")
        )
    )

    val srautaSequence = AchamanamSequence(
        type = AchamanamType.SRAUTA,
        titleDevanagari = "श्रौताचमनम् (गायत्री पाद एवं व्याहृतिः)",
        titleIast = "Śrautācamanam (Vedic)",
        subtitle = "3 Gayatri Pada sips + Āpo hi ṣṭhā + Vyāhṛti touches",
        actionBadges = listOf("Vedic Swara", "Gayatri Padas", "Āpo hi ṣṭhā", "Vyāhṛti"),
        mantraDevanagari = "ॐ तत्स॑वि॒तुर्वरे᳚ण्य॒म् स्वाहा᳚ ॥\n" +
            "ॐ भर्गो॑ दे॒वस्य॑ धीमहि॒ स्वाहा᳚ ॥\n" +
            "ॐ धियो॒ यो नः॑ प्रचो॒दया᳚त् स्वाहा᳚ ॥\n\n" +
            "आपो॒ हि ष्ठा म॑यो॒भुव॒स्ता न॑ ऊ॒र्जे द॑धातन ।\n" +
            "म॒हे रणा॑य॒ चक्ष॑से । यो वः॑ शि॒वत॑मो॒ रसः॑ ।\n" +
            "तस्य॑ भाजयते॒ह नः॑ । उ॒श॒तीरि॑व मा॒तरः॑ ॥\n\n" +
            "ॐ भूः । ॐ भुवः॑ । ओꣳ सुवः॑ । ॐ महः॑ । ॐ जनः॑ । ॐ तपः॑ । ओꣳ स॒त्यम् ॥",
        mantraIast = "Oṃ tatsavitur vareṇyaṃ svāhā |\n" +
            "Oṃ bhargo devasya dhīmahi svāhā |\n" +
            "Oṃ dhiyo yo naḥ pracodayāt svāhā ||\n\n" +
            "Āpo hi ṣṭhā mayo bhuvastā na ūrje dadhatana |\n" +
            "Mahe raṇāya cakṣase | Yo vaḥ śivatamo rasaḥ |\n" +
            "Tasya bhājayateha naḥ | Uśatīriva mātaraḥ ||\n\n" +
            "Oṃ bhūḥ | Oṃ bhuvaḥ | Oṃ suvaḥ | Oṃ mahaḥ | Oṃ janaḥ | Oṃ tapaḥ | Oṃ satyam ||",
        instruction = "Take three measured sips reciting each Gayatri Pada with Vedic svara intonation, wipe and sprinkle with Āpo hi ṣṭhā, then perform the seven Vyāhṛti touches.",
        hasSwaraMarks = true,
        touchCues = listOf(
            BodyTouchCue("sr_1", "ॐ तत्स॑वि॒तुर्वरे᳚ण्य॒म् स्वाहा᳚", "Oṃ tatsavitur vareṇyaṃ svāhā", "Sip 1 · Brahma-tīrtha (First Gayatri Pada)"),
            BodyTouchCue("sr_2", "ॐ भर्गो॑ दे॒वस्य॑ धीमहि॒ स्वाहा᳚", "Oṃ bhargo devasya dhīmahi svāhā", "Sip 2 · Brahma-tīrtha (Second Gayatri Pada)"),
            BodyTouchCue("sr_3", "ॐ धियो॒ यो नः॑ प्रचो॒दया᳚त् स्वाहा᳚", "Oṃ dhiyo yo naḥ pracodayāt svāhā", "Sip 3 · Brahma-tīrtha (Third Gayatri Pada)"),
            BodyTouchCue("sr_4", "आपो॒ हि ष्ठा म॑यो॒भुवः॑", "Āpo hi ṣṭhā mayo bhuvaḥ", "Wipe lips twice & wash hands softly"),
            BodyTouchCue("sr_5", "तस्य॑ भाजयते॒ह नः॑", "Tasya bhājayateha naḥ", "Sprinkle gently over feet & head"),
            BodyTouchCue("sr_6", "ॐ भूः — पादौ", "Oṃ bhūḥ · Feet", "Vyāhṛti touch · Both feet"),
            BodyTouchCue("sr_7", "ॐ भुवः॑ — जानुनी", "Oṃ bhuvaḥ · Knees", "Vyāhṛti touch · Knees"),
            BodyTouchCue("sr_8", "ओꣳ सुवः॑ — कटिः", "Oṃ suvaḥ · Waist", "Vyāhṛti touch · Waist / navel"),
            BodyTouchCue("sr_9", "ॐ महः॑ — हृदयम्", "Oṃ mahaḥ · Heart", "Vyāhṛti touch · Heart center"),
            BodyTouchCue("sr_10", "ॐ जनः॑ — कण्ठः / मुखम्", "Oṃ janaḥ · Throat / Face", "Vyāhṛti touch · Throat, eyes & nostrils"),
            BodyTouchCue("sr_11", "ॐ तपः॑ — ललाटम्", "Oṃ tapaḥ · Forehead", "Vyāhṛti touch · Brow center"),
            BodyTouchCue("sr_12", "ओꣳ स॒त्यम् — शिरः", "Oṃ satyam · Crown", "Vyāhṛti touch · Crown of head & palms joined")
        )
    )
}
