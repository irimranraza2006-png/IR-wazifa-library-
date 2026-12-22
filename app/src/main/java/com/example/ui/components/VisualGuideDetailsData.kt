package com.example.ui.components

import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode

data class CorrectWrongPair(
    val title: String,
    val correct: String,
    val wrong: String
)

data class GuideReadingSection(
    val heading: String,
    val body: String
)

fun correctWrongPairsFor(
    topic: VisualGuideTopic,
    lang: AppLanguage,
    gender: UserGenderMode
): List<CorrectWrongPair> = when (topic) {
    VisualGuideTopic.NAMAZ_MALE -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair(
                title = "تکبیرِ تحریمہ",
                correct = "دونوں ہاتھ کانوں کی لو تک اٹھائیں اور ہتھیلیاں قبلہ رخ رکھیں۔",
                wrong = "ہاتھ صرف سینے تک اٹھانا یا ہتھیلیاں نیچے/آسمان کی طرف رکھنا سنت کے خلاف ہے۔"
            ),
            CorrectWrongPair(
                title = "قیام میں ہاتھ باندھنا",
                correct = "ناف کے نیچے دائیں ہاتھ کی ہتھیلی بائیں کی پشت پر رکھ کر چھنگلیا اور انگوٹھے سے کلائی کا حلقہ بنائیں۔",
                wrong = "ہاتھ چھوڑ کر کھڑے رہنا یا سینے پر باندھنا مردوں کے لیے حنفی سنت کے خلاف ہے۔"
            ),
            CorrectWrongPair(
                title = "رکوع کی حالت",
                correct = "سر اور کمر بالکل سیدھی ایک سطح پر رکھیں، انگلیاں کشادہ کر کے گھٹنوں کو مضبوطی سے پکڑیں۔",
                wrong = "کمر جھکا کر کبڑا بنانا، سر بہت نیچے لٹکانا یا گھٹنوں پر ہلکے سے ہاتھ رکھنا درست نہیں۔"
            ),
            CorrectWrongPair(
                title = "سجدہ کا درست انداز",
                correct = "پیشانی اور ناک دونوں کی ہڈی زمین پر جمائیں، بازو پہلو سے اور کہنیاں زمین سے اوپر رکھیں۔",
                wrong = "صرف پیشانی رکھ کر ناک اٹھائے رکھنا یا کلائیوں/کہنیوں کو زمین پر بچھا دینا۔"
            ),
            CorrectWrongPair(
                title = "سجدہ میں پاؤں",
                correct = "دونوں پاؤں کی انگلیاں قبلہ رخ موڑ کر زمین پر جمائے رکھیں اور ایڑیاں ملی ہوں۔",
                wrong = "دورانِ سجدہ دونوں پاؤں زمین سے اٹھا لینا — اگر تین تسبیح تک اٹھے رہیں تو نماز فاسد ہو جائے گی۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair(
                title = "Takbir-e-Tahrima",
                correct = "Raise both hands up to the earlobes with palms facing Qiblah.",
                wrong = "Lifting hands only halfway or pointing palms away from Qiblah."
            ),
            CorrectWrongPair(
                title = "Qiyam Hand Placement",
                correct = "Fasten hands below the navel, gripping the left wrist with right thumb and pinky.",
                wrong = "Leaving hands hanging loosely or placing them high on the chest (for men)."
            ),
            CorrectWrongPair(
                title = "Ruku Posture",
                correct = "Keep head and back flat and level, gripping knees firmly with fingers spread.",
                wrong = "Hunching the back, dropping the head low, or resting bent elbows on thighs."
            ),
            CorrectWrongPair(
                title = "Sajdah Elbows & Nose",
                correct = "Keep forehead and nose bone firmly grounded with elbows raised clear of the floor and sides.",
                wrong = "Resting elbows flat on the mat or lifting the nose while keeping only the forehead down."
            ),
            CorrectWrongPair(
                title = "Feet During Sajdah",
                correct = "Keep toes bent facing Qiblah and pressed firmly onto the ground throughout Sajdah.",
                wrong = "Lifting both feet off the floor during Sajdah (invalidates prayer if held for 3 SubhanAllah counts)."
            )
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair(
                title = "তাকবীরে তাহরীমা",
                correct = "দুই হাত কানের লতি পর্যন্ত তুলে হাতের তালু কিবলামুখী রাখা এবং দৃষ্টি সিজদার জায়গায় রাখা।",
                wrong = "হাত বুক পর্যন্ত তোলা বা তালু নিচের/উপরের দিকে রেখে তাকবীর বলা সুন্নাতের খেলাফ।"
            ),
            CorrectWrongPair(
                title = "কিয়ামে হাত বাঁধা",
                correct = "নাভির নিচে বাম হাতের পিঠে ডান হাতের তালু রেখে বৃদ্ধাঙ্গুলি ও কনিষ্ঠা দিয়ে বাম কব্জি হালকা আঁকড়ে ধরা।",
                wrong = "পুরুষের ক্ষেত্রে হাত ছেড়ে দাঁড়ানো বা বুকের ওপরে হাত বাঁধা হানাফী সুন্নাতসম্মত নয়।"
            ),
            CorrectWrongPair(
                title = "রুকুর সঠিক ভঙ্গি",
                correct = "মাথা ও পিঠ সম্পূর্ণ সমান (টেবিলের মতো) রাখা এবং আঙুল ফাঁক করে দুই হাঁটু দৃঢ়ভাবে ধরা।",
                wrong = "পিঠ কুঁজো করে রাখা, মাথা নিচু করে ফেলা বা হাঁটুর নিচে/উপর আলতোভাবে হাত রাখা।"
            ),
            CorrectWrongPair(
                title = "সিজদায় কপাল, নাক ও কনুই",
                correct = "কপাল ও নাকের শক্ত হাড় মাটিতে স্থির রাখা; দুই কনুই মাটি ও পাঁজর থেকে উঁচু ও ফাঁকা রাখা।",
                wrong = "নাক শূন্যে তুলে শুধু কপাল রাখা অথবা কনুই মাটিতে বিছিয়ে দেওয়া (মাকরূহে তাহরীমী)।"
            ),
            CorrectWrongPair(
                title = "সিজদায় দুই পায়ের অবস্থান",
                correct = "উভয় পায়ের আঙুল কিবলামুখী মুড়ে মাটিতে দৃঢ়ভাবে চেপে রাখা ও গোড়ালি মিলিয়ে রাখা।",
                wrong = "সিজদার সময় দুই পা মাটি থেকে তুলে রাখা (তিন তাসবিহ পরিমাণ উঠে থাকলে নামায ফাসিদ হয়)।"
            )
        )
    }

    VisualGuideTopic.NAMAZ_FEMALE -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair(
                title = "تکبیرِ تحریمہ",
                correct = "دوپٹے کے اندر ہاتھ رکھ کر صرف کندھوں تک اٹھائیں۔",
                wrong = "خواتین کا دوپٹے سے ہاتھ باہر نکال کر کانوں تک اٹھانا سنت کے خلاف ہے۔"
            ),
            CorrectWrongPair(
                title = "قیام میں ہاتھ رکھنا",
                correct = "سینے پر بائیں ہاتھ کی پشت پر دائیں ہتھیلی ہلکی سی رکھیں، حلقہ نہ بنائیں۔",
                wrong = "ناف کے نیچے مردوں کی طرح ہاتھ باندھنا خواتین کی سنت نہیں۔"
            ),
            CorrectWrongPair(
                title = "رکوع کا انداز",
                correct = "صرف اتنا جھکیں کہ ہاتھ گھٹنوں تک پہنچیں، کہنیاں پہلو سے ملائے رکھیں۔",
                wrong = "مردوں کی طرح پوری کمر کھینچ کر بچھانا اور بازو دور پھیلانا۔"
            ),
            CorrectWrongPair(
                title = "سجدہ میں سمٹنا",
                correct = "پیٹ رانوں سے، بازو پہلو سے اور کلائیاں زمین سے ملا کر خوب سمٹ کر سجدہ کریں۔",
                wrong = "بازو اور پیٹ اوپر اٹھا کر کھل کر سجدہ کرنا پردے کے خلاف ہے۔"
            ),
            CorrectWrongPair(
                title = "قعدہ (بیٹھنا)",
                correct = "بائیں سرین پر بیٹھ کر دونوں پاؤں دائیں طرف نکال کر رکھیں۔",
                wrong = "مردوں کی طرح دایاں پاؤں کھڑا کر کے بائیں پاؤں پر بیٹھنا۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair(
                title = "Takbir-e-Tahrima",
                correct = "Raise hands gently to the shoulders while keeping them covered inside the scarf.",
                wrong = "Exposing hands outside the veil or lifting them up to earlobes like men."
            ),
            CorrectWrongPair(
                title = "Qiyam Hand Placement",
                correct = "Place the right palm lightly on the back of the left hand over the chest without gripping the wrist.",
                wrong = "Fastening hands below the navel using a tight wrist circle."
            ),
            CorrectWrongPair(
                title = "Ruku Posture",
                correct = "Bow slightly so fingers rest over the knees (not wide apart) with elbows tucked in.",
                wrong = "Stretching the back flatly outward with elbows pushed away from the sides."
            ),
            CorrectWrongPair(
                title = "Compact Sajdah",
                correct = "Draw body compactly: abdomen close to thighs, arms tucked to sides, forearms flat on the ground.",
                wrong = "Spreading elbows widely or keeping torso lifted high off the thighs."
            ),
            CorrectWrongPair(
                title = "Sitting Posture (Qa'dah)",
                correct = "Sit on the left hip with both feet emerging naturally toward the right side.",
                wrong = "Sitting directly on the flattened left foot with right toes forced upright."
            )
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair(
                title = "তাকবীরে তাহরীমা",
                correct = "ওড়নার ভেতরে হাত রেখে কেবল কাঁধ পর্যন্ত তোলা।",
                wrong = "ওড়নার বাইরে হাত বের করে পুরুষের মতো কান পর্যন্ত তোলা।"
            ),
            CorrectWrongPair(
                title = "কিয়ামে হাত রাখা",
                correct = "বুকের ওপর বাম হাতের পিঠে ডান হাতের তালু আলতো করে বিছিয়ে রাখা (কব্জি আঁকড়ে ধরা নয়)।",
                wrong = "পুরুষের মতো নাভির নিচে কব্জি চেপে হাত বাঁধা।"
            ),
            CorrectWrongPair(
                title = "রুকুর সংক্ষিপ্ত ভঙ্গি",
                correct = "সামান্য ঝুঁকে কেবল হাঁটুতে আঙুল মিলিয়ে রাখা এবং কনুই পাঁজরের সাথে লাগিয়ে রাখা।",
                wrong = "পুরুষের মতো পিঠ পুরোপুরি সমতল করে ও কনুই দূরে ছড়িয়ে রুকু করা।"
            ),
            CorrectWrongPair(
                title = "সংকুচিত সিজদা",
                correct = "পর্দা রক্ষার্থে পেট উরুর সাথে, বাহু পাঁজরের সাথে ও কনুই মাটির সাথে মিলিয়ে সিজদা করা।",
                wrong = "পুরুষের মতো পেট-বাহু ফাঁকা ও কনুই শূন্যে উঁচু করে সিজদা করা।"
            ),
            CorrectWrongPair(
                title = "কা‘দায় বসার নিয়ম",
                correct = "বাম নিতম্বের ওপর বসে উভয় পা ডান দিকে বের করে দেওয়া।",
                wrong = "বাম পায়ের ওপর বসে ডান পায়ের আঙুল খাড়া রাখা।"
            )
        )
    }

    VisualGuideTopic.WUDU -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair(
                title = "کہنیاں اور ٹخنے",
                correct = "کہنیوں اور ٹخنوں سمیت پورا حصہ اچھی طرح پانی بہا کر مل کر دھوئیں۔",
                wrong = "صرف کلائی یا ٹخنوں سے نیچے پانی ڈال لینا اور خشک جگہ چھوڑ دینا — وضو نہیں ہوگا۔"
            ),
            CorrectWrongPair(
                title = "چہرے کی حد",
                correct = "پیشانی کے بالوں سے ٹھوڑی کے نیچے تک اور ایک کان کی لو سے دوسرے کان کی لو تک دھوئیں۔",
                wrong = "چہرے پر صرف چھینٹیں مارنا یا کانوں کے قریب اور جبڑے کے نیچے خشک چھوڑ دینا۔"
            ),
            CorrectWrongPair(
                title = "انگوٹھی، گھڑی و ناخن پالش",
                correct = "تنگ انگوٹھی/گھڑی ہلا کر نیچے پانی پہنچائیں؛ ناخن پالش جیسی تہہ اتار کر وضو کریں۔",
                wrong = "چپکنے والی ناخن پالش یا تنگ گھڑی کے نیچے خشک رہ جانے پر وضو مکمل نہیں ہوتا۔"
            ),
            CorrectWrongPair(
                title = "ایڑیاں اور انگلیوں کے درمیان",
                correct = "انگلیاں خلال کریں اور خشک ایڑیوں تک اچھی طرح پانی بہائیں۔",
                wrong = "سردی یا جلدی میں ایڑیاں سوکھی رہ جانا حدیث میں سخت وعید کا سبب ہے (ویل للاعقاب من النار)۔"
            ),
            CorrectWrongPair(
                title = "پانی کا استعمال",
                correct = "اعتدال سے پانی استعمال کریں، نل دھیمی رکھیں۔",
                wrong = "بے ضرورت نل کھلا چھوڑ کر پانی ضائع کرنا (اسراف) گناہ اور ناپسندیدہ ہے۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair(
                title = "Elbows & Ankles",
                correct = "Wash thoroughly including the full elbow joints and ankle bones with water flowing.",
                wrong = "Stopping just before elbows or ankles — leaving even a fingertip dry invalidates Wudu."
            ),
            CorrectWrongPair(
                title = "Face Boundaries",
                correct = "Wash hairline to beneath the chin, and earlobe to earlobe including under the jawline.",
                wrong = "Splashing only the center of the face and missing temples or chin edge."
            ),
            CorrectWrongPair(
                title = "Rings, Watch & Barriers",
                correct = "Move tight rings/watches so water reaches underneath; remove waterproof coatings like nail polish.",
                wrong = "Leaving water-blocking layers or tight jewelry untouched."
            ),
            CorrectWrongPair(
                title = "Heels & Between Toes",
                correct = "Interlace fingers between toes (Khilal) and inspect the heels for dry patches.",
                wrong = "Rushing and leaving heels dry — warned sharply in authentic Hadith."
            ),
            CorrectWrongPair(
                title = "Water Conservation",
                correct = "Use moderate flowing water and turn off the tap while rubbing limbs.",
                wrong = "Wasting water continuously (Israf), which is disliked even beside a flowing river."
            )
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair(
                title = "কনুই ও টাখনু ধোয়া",
                correct = "কনুই ও টাখনুসহ পুরো অংশে ভালোভাবে পানি প্রবাহিত করে ঘষে ধৌত করা।",
                wrong = "কনুইয়ের নিচ পর্যন্ত বা টাখনু বাদ দিয়ে ধোয়া — সামান্য শুকনো থাকলেও ওযু হবে না।"
            ),
            CorrectWrongPair(
                title = "মুখমণ্ডলের সীমানা",
                correct = "কপালের চুলের গোড়া থেকে থুতনির নিচ এবং এক কানের লতি থেকে অপর কানের লতি পর্যন্ত ধোয়া।",
                wrong = "মুখের মাঝখানে সামান্য পানি দিয়ে কান-সংলগ্ন জায়গা বা চোয়ালের নিচ শুকনো রেখে দেওয়া।"
            ),
            CorrectWrongPair(
                title = "আংটি, ঘড়ি ও নেইলপলিশ",
                correct = "আঁটসাঁট আংটি/ঘড়ি নাড়িয়ে নিচে পানি পৌঁছানো; নেইলপলিশ বা আঠার আস্তরণ তুলে ফেলা।",
                wrong = "পানি পৌঁছাতে বাধা দেয় এমন আস্তরণ বা টাইট গহনা রেখে ওযু করা।"
            ),
            CorrectWrongPair(
                title = "পায়ের গোড়ালি ও আঙুলের ফাঁক",
                correct = "আঙুল খিলাল করা এবং পায়ের গোড়ালি ও তলায় পানি পৌঁছানো নিশ্চিত করা।",
                wrong = "তাড়াহুড়ায় গোড়ালি শুকনো রাখা — হাদিস শরীফে এর ওপর কঠোর সতর্কবাণী রয়েছে।"
            ),
            CorrectWrongPair(
                title = "পানির অপচয় রোধ",
                correct = "পরিমিত পানি ব্যবহার করা এবং অঙ্গ ঘষার সময় কল বন্ধ রাখা।",
                wrong = "অপ্রয়োজনে কল ছেড়ে পানি অপচয় করা (ইসরাফ) নাজায়েয ও গুনাহ।"
            )
        )
    }

    VisualGuideTopic.GHUSL -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair(
                title = "کلی اور ناک میں پانی",
                correct = "پورے منہ کے کونوں اور دانتوں تک اچھی طرح کلی کریں (بغیر روزہ غرغرہ) اور ناک کی نرم ہڈی تک پانی پہنچائیں۔",
                wrong = "صرف ہونٹ بھگو دینا یا ناک میں انگلی سے صرف تری لگا لینا غسل کے لیے کافی نہیں۔"
            ),
            CorrectWrongPair(
                title = "بالوں کی جڑیں (مرد و خواتین)",
                correct = if (gender == UserGenderMode.FEMALE)
                    "گندھی ہوئی چوٹی کھولنا لازم نہیں، مگر جڑوں اور کھال تک پانی پہنچنا فرض ہے؛ کھلے بال ہوں تو پورے دھونا فرض ہے۔"
                else
                    "سر کے بالوں، داڑھی، مونچھ اور بھنووں کی جڑوں اور نیچے کی کھال تک پانی بہانا فرض ہے۔",
                wrong = "بالوں کے صرف اوپری حصے پر پانی گرا کر کھال کو خشک رہنے دینا۔"
            ),
            CorrectWrongPair(
                title = "ناف، کان اور چھپی ہوئی جگہیں",
                correct = "ناف کے گڑھے، کان کے سوراخوں کے ظاہری حصے، بغلوں اور جلد کی سلوٹوں میں انگلی پھیر کر پانی پہنچائیں۔",
                wrong = "ناف یا کانوں اور جسم کی تہوں کا خیال نہ رکھنا جہاں پانی خودکار نہیں پہنچتا۔"
            ),
            CorrectWrongPair(
                title = "استنجاء و شرمگاہ کی صفائی",
                correct = "غسل سے پہلے ہاتھ دھو کر استنجاء کے حصے اور ظاہری نجاست اچھی طرح صاف کر لینا سنت ہے۔",
                wrong = "نجاست دور کیے بغیر سیدھا پورے جسم پر پانی بہا کر باہر نکل جانا۔"
            ),
            CorrectWrongPair(
                title = "پاؤں اور انگلیوں کے درمیان",
                correct = "آخری مرحلے میں صاف جگہ ہٹ کر دونوں پاؤں اور انگلیوں کے درمیانی حصے اچھی طرح دھوئیں۔",
                wrong = "غسل خانے کے گندے پانی کے پاس بغیر تسلی کے پاؤں جلدی دھو لینا۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair(
                title = "Mouth & Nostrils",
                correct = "Rinse every corner of the mouth thoroughly (gargle when not fasting) and draw water to the soft bone of the nostrils.",
                wrong = "Lightly wetting the lips or touching only the tip of the nostrils with a wet finger."
            ),
            CorrectWrongPair(
                title = "Hair Roots",
                correct = if (gender == UserGenderMode.FEMALE)
                    "Braided hair need not be undone if water reliably reaches every root and the scalp; loose hair must be fully wetted."
                else
                    "Water must thoroughly reach the scalp, beard roots, mustache, and eyebrow skin.",
                wrong = "Pouring water over the top layer while leaving the scalp or roots dry."
            ),
            CorrectWrongPair(
                title = "Navel, Ears & Hidden Folds",
                correct = "Clean inside the navel crease, outer ear folds, underarms, behind knees, and skin folds with wet fingers.",
                wrong = "Assuming shower water alone reaches recessed folds without gently wiping them."
            ),
            CorrectWrongPair(
                title = "Istinja & Private Cleanliness",
                correct = "Follow Sunnah: wash hands first, cleanly wash private parts (Istinja), and remove any visible impurity before pouring water over the whole body.",
                wrong = "Skipping cleanliness checks before beginning the full-body pour."
            ),
            CorrectWrongPair(
                title = "Feet & Between Toes",
                correct = "Finish by thoroughly washing both feet and between all toes on clean flooring.",
                wrong = "Leaving dry spots between toes or near the heels after stepping out."
            )
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair(
                title = "কুলি করা ও নাকে পানি দেওয়া",
                correct = "মুখের ভেতরে দাঁতের ফাঁক ও গলার কাছ পর্যন্ত কুলি করা (রোজা না থাকলে গড়গড়া) এবং নাকের নরম হাড় পর্যন্ত পানি পৌঁছানো।",
                wrong = "শুধু ঠোঁট ভিজিয়ে ফেলা বা আঙুলে পানি নিয়ে নাকের ডগায় লাগানো — এতে ফরয গোসল আদায় হবে না।"
            ),
            CorrectWrongPair(
                title = "চুলের গোড়ায় পানি পৌঁছানো",
                correct = if (gender == UserGenderMode.FEMALE)
                    "মহিলাদের গুঁথা বেণী খোলা জরুরি নয়, তবে প্রতিটি চুলের গোড়া ও মাথার ত্বকে পানি পৌঁছানো ফরয; খোলা চুল সম্পূর্ণ ভিজাতে হবে।"
                else
                    "মাথার চুল, দাঁড়ি, গোঁফ ও ভ্রূর প্রতিটি গোড়া ও নিচের চামড়া পর্যন্ত পানি পৌঁছানো ফরয।",
                wrong = "চুলের ওপর দিয়ে পানি ঢেলে গোড়া ও মাথার ত্বক শুকনো রেখে দেওয়া।"
            ),
            CorrectWrongPair(
                title = "নাভি, কান ও শরীরের ভাঁজ",
                correct = "নাভির গর্ত, কানের ভাঁজ ও ছিদ্রের বহির্ভাগ, বগল, হাঁটুর পেছন ও শরীরের সব ভাঁজে আঙুল দিয়ে পানি পৌঁছানো।",
                wrong = "ঝরনার নিচে দাঁড়িয়ে দ্রুত চলে আসা এবং নাভি বা লুকানো ভাঁজ শুকনো থেকে যাওয়া।"
            ),
            CorrectWrongPair(
                title = "ইস্তিনজা ও গোপনাঙ্গের পবিত্রতা",
                correct = "সুন্নাত অনুযায়ী আগে দুই হাত ধুয়ে ইস্তিনজা করে শরীর ও গোপনাঙ্গ থেকে দৃশ্যমান অপবিত্রতা ভালোভাবে পরিষ্কার করা।",
                wrong = "দৃশ্যমান নাপাকি ভালোভাবে পরিষ্কার না করে সরাসরি মাথায় পানি ঢেলে ফেলা।"
            ),
            CorrectWrongPair(
                title = "পায়ের আঙুলের ফাঁক ও গোড়ালি",
                correct = "গোসল শেষে পরিষ্কার স্থানে সরে উভয় পা ও আঙুলের ফাঁক ভালোভাবে ধোয়া নিশ্চিত করা।",
                wrong = "তাড়াহুড়ায় পায়ের তলা, গোড়ালি বা আঙুলের ফাঁক শুকনো রেখে বের হয়ে আসা।"
            )
        )
    }

    VisualGuideTopic.TAYAMMUM -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair("نیت", "دل سے طہارت کی نیت کرنا فرض ہے۔", "بغیر نیت کے مٹی چھونا تیمم نہیں ہوتا۔"),
            CorrectWrongPair("پاک مٹی کی جنس", "مٹی، پتھر، ریت یا چونے جیسی زمین کی جنس پر ہاتھ ماریں۔", "پلاسٹک، لکڑی، لوہے یا پینٹ کی ہوئی دیوار پر تیمم درست نہیں۔"),
            CorrectWrongPair("پورا مسح", "چہرے اور دونوں ہاتھوں پر کہنیوں سمیت کوئی حصہ خالی نہ چھوڑیں۔", "جلدی میں کلائی یا ٹھوڑی کا کنارہ چھوڑ دینا۔")
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair("Intention (Niyyah)", "Form clear intention in the heart for ritual purity.", "Wiping dust without intention is invalid."),
            CorrectWrongPair("Valid Surface", "Use natural earth material: dust, stone, sand, clay, or unpainted brick.", "Plastic, metal, glass, wood, or painted glossy surfaces are invalid."),
            CorrectWrongPair("Complete Wiping", "Cover the entire face and both arms up to and including elbows.", "Skipping the elbows or chin edge.")
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair("নিয়ত করা", "ওযু বা গোসলের পবিত্রতার জন্য অন্তরে স্পষ্ট নিয়ত করা ফরয।", "নিয়ত ছাড়া মাটি মুখে-হাতে লাগালে তায়াম্মুম হবে না।"),
            CorrectWrongPair("পাক মাটির জাতীয় বস্তু", "মাটি, পাথর, বালি, চুন বা রঙবিহীন ইটের দেয়ালে হাত মারা।", "প্লাস্টিক, লোহা, কাঠ, কাঁচ বা তেল-রঙ করা দেয়ালে তায়াম্মুম সহীহ হয় না।"),
            CorrectWrongPair("সম্পূর্ণ মাসাহ", "মুখমণ্ডল এবং কনুইসহ দুই হাত কোনো অংশ বাদ না দিয়ে মাসাহ করা।", "কনুই বা চিবুকের পাশ বাদ রেখে তাড়াহুড়ায় শেষ করা।")
        )
    }

    VisualGuideTopic.MASAH -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair("مسح کی جگہ", "چمڑے کے موزے (خفین) کی صرف اوپری سطح پر تین انگلیوں کی مقدار تر ہاتھ پھیریں۔", "موزے کے تلوے یا ایڑی کے نیچے مسح کرنا سنت نہیں۔"),
            CorrectWrongPair("مدت کا حساب", "مقیم ۲۴ گھنٹے اور مسافر ۷۲ گھنٹے (موزہ پہننے کے بعد پہلی بار وضو ٹوٹنے سے)۔", "بلا وضو موزہ پہن کر اس پر مسح شروع کر دینا۔"),
            CorrectWrongPair("عام جرابیں", "صرف چمڑے یا شریعت کے مطابق موٹے ناقابلِ نفوذ موزوں پر مسح درست ہے۔", "عام باریک سوتی یا نائلون جرابوں پر مسح جائز نہیں۔")
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair("Surface to Wipe", "Draw three wet fingers upward on the TOP front surface of each leather sock.", "Wiping only the sole or heel does not fulfill Masah."),
            CorrectWrongPair("Validity Timer", "24h resident / 72h traveler, counted from the FIRST Wudu break after putting them on in full Wudu.", "Putting socks on without Wudu and wiping later."),
            CorrectWrongPair("Sock Material", "Valid on leather socks (Khuffayn) or juristically qualifying thick non-porous socks.", "Ordinary thin cotton or nylon socks are not valid for Hanafi Masah.")
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair("মাসাহর সঠিক স্থান", "চামড়ার মোজার কেবল ওপরের পিঠে কমপক্ষে ৩ আঙুল পরিমাণ ভেজা হাত নিচ থেকে ওপরে টানা।", "মোজার তলায় বা গোড়ালির নিচে মাসাহ করা সুন্নাতসম্মত নয়।"),
            CorrectWrongPair("সময়ের হিসাব", "পূর্ণ ওযুতে মোজা পরার পর প্রথম ওযু ভাঙা থেকে মুকীম ২৪ ঘণ্টা ও মুসাফির ৭২ ঘণ্টা।", "ওযু ছাড়া মোজা পরে তার ওপর মাসাহ শুরু করা।"),
            CorrectWrongPair("সাধারণ মোজা বনাম খুফফাইন", "কেবল চামড়ার মোজা বা শরীয়তসম্মত মোটা মজবুত ও পানিনিরোধক মোজায় মাসাহ চলে।", "সাধারণ পাতলা সুতি বা নাইলন মোজায় হানাফী মতে মাসাহ হয় না।")
        )
    }

    VisualGuideTopic.SAJDAH_SAHW_WITR -> when (lang) {
        AppLanguage.URDU -> listOf(
            CorrectWrongPair("سجدہ سہو کا سلام", "آخری قعدہ میں صرف التحیات پڑھ کر دائیں جانب ایک سلام پھیریں پھر دو سجدے کریں۔", "دونوں طرف سلام پھیر لینے کے بعد سجدہ سہو کرنا درست نہیں۔"),
            CorrectWrongPair("سجدہ سہو کے بعد", "دوبارہ بیٹھ کر التحیات، درود شریف اور دعا پڑھ کر دونوں طرف سلام پھیریں۔", "دو سجدے کر کے التحیات پڑھے بغیر سلام پھیر دینا۔"),
            CorrectWrongPair("وتر قنوت", "تیسری رکعت میں قراءت کے بعد تکبیر کہہ کر ہاتھ باندھیں پھر دعائے قنوت پڑھیں۔", "رکوع سے پہلے تکبیر کہے بغیر قنوت پڑھنا یا ہاتھ اٹھا کر دعا کی طرح مانگنا۔")
        )
        AppLanguage.ENGLISH -> listOf(
            CorrectWrongPair("Salam Before Sahw", "Recite Tashahhud only, give ONE Salam to the right, then do two Sajdahs.", "Turning to both sides with Salam before realizing the mistake ends the prayer."),
            CorrectWrongPair("After the Two Sajdahs", "Sit back up and recite Tashahhud, Durood, and Dua before closing Salam to both sides.", "Giving Salam right after the two Sajdahs without sitting for Tashahhud."),
            CorrectWrongPair("Witr Takbir Qunoot", "After Qira'at in the 3rd rakat, raise hands, say Takbir, refold hands, and recite Dua Qunoot.", "Holding palms open in Dua style before Ruku instead of keeping hands folded.")
        )
        AppLanguage.BANGLA -> listOf(
            CorrectWrongPair("সাহু সিজদার সালাম", "শেষ বৈঠকে কেবল তাশাহ্‌হুদ (আত্তাহিয়্যাতু) পড়ে ডান দিকে মাত্র এক সালাম ফিরিয়ে ২টি সিজদা করা।", "উভয় দিকে সালাম ফিরিয়ে ফেলার পর সিজদায়ে সাহু করার নিয়ম নয়।"),
            CorrectWrongPair("দুই সিজদার পরবর্তী নিয়ম", "সিজদা শেষে আবার বসে তাশাহ্‌হুদ, দরূদ শরীফ ও দোয়ায়ে মাসূরা পড়ে উভয় দিকে সালাম ফেরানো।", "দুই সিজদা করে তাশাহ্‌হুদ না পড়েই সালাম ফিরিয়ে দেওয়া।"),
            CorrectWrongPair("বিতরের তাকবীরে কুনুত", "৩য় রাকাতে কিরাত শেষে তাকবীর বলে হাত তুলে আবার হাত বেঁধে দোয়ায়ে কুনুত পড়া।", "হাত না বেঁধে মোনাজাতের মতো হাত তুলে দোয়ায়ে কুনুত পড়া।")
        )
    }
}

fun detailedReadingSectionsFor(
    topic: VisualGuideTopic,
    lang: AppLanguage,
    gender: UserGenderMode
): List<GuideReadingSection> = when (topic) {
    VisualGuideTopic.WUDU -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection(
                "وضو کے ۴ فرائض",
                "۱۔ پورا چہرہ دھونا (پیشانی کے بالوں کی جگہ سے ٹھوڑی کے نیچے تک اور ایک کان کی لو سے دوسرے کان کی لو تک)۔\n۲۔ دونوں ہاتھ کہنیوں سمیت دھونا۔\n۳۔ چوتھائی سر کا مسح کرنا۔\n۴۔ دونوں پاؤں ٹخنوں سمیت دھونا۔ ان میں سے بال برابر بھی جگہ خشک رہ جائے تو وضو درست نہ ہوگا۔"
            ),
            GuideReadingSection(
                "مکمل سنت ترتیب",
                "بسم اللہ اور نیت کر کے پہلے دونوں ہاتھ گٹوں تک تین بار دھوئیں۔ پھر تین بار مسواک کے ساتھ کلی کریں اور تین بار ناک میں پانی ڈال کر بائیں ہاتھ کی چھوٹی انگلی سے صاف کریں۔ اس کے بعد چہرہ، پھر کہنیوں سمیت دایاں اور بایاں ہاتھ تین تین بار دھوئیں۔ اس کے بعد پورے سر، کانوں اور گردن کا مسح کریں اور آخر میں ٹخنوں سمیت دونوں پاؤں دھو کر انگلیوں کا خلال کریں۔"
            ),
            GuideReadingSection(
                "خشک رہ جانے والے حساس مقامات",
                "کہنیوں کی جھریوں، کان کی لو اور جبڑے کے درمیان جگہ، انگوٹھی یا گھڑی کے نیچے، گھنی داڑھی کی جڑوں (خلال)، ناخنوں کے کونوں اور پاؤں کی ایڑیوں پر خاص توجہ دیں۔ واٹر پروف ناخن پالش، پینٹ یا گوند کی تہہ ہٹانا ضروری ہے۔"
            ),
            GuideReadingSection(
                "وضو توڑنے والی چیزیں",
                "پاخانہ، پیشاب یا ریح کا خارج ہونا؛ جسم سے خون یا پیپ بہہ جانا؛ منہ بھر قے آنا؛ ٹیک لگا کر یا لیٹ کر سو جانا؛ بے ہوشی یا پاگل پن؛ نماز میں بالغ شخص کا قہقہہ مار کر ہنسنا۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection(
                "The 4 Fard (Obligatory) Acts",
                "1. Wash the entire face (from hairline to below the chin, earlobe to earlobe).\n2. Wash both arms thoroughly including the elbows.\n3. Wipe (Masah) at least one-fourth of the head with wet hands.\n4. Wash both feet thoroughly including the ankles.\nMissing even a hair-breadth spot renders Wudu invalid."
            ),
            GuideReadingSection(
                "Complete Sunnah Sequence",
                "Begin with intention and Bismillah. Wash both hands to the wrists 3 times, rinse the mouth 3 times (using Miswak if available), and draw water into the nostrils 3 times clearing with the left pinky. Wash the face 3 times, right arm then left arm (with elbows) 3 times, perform full-head, ear, and nape Masah once, and wash right then left foot (with ankles) 3 times while interlacing fingers and toes."
            ),
            GuideReadingSection(
                "Common Dry-Spot Checks",
                "Always inspect under tight rings, watches, and bangles; the crease behind the ears and under the jaw; inner edges of elbows; cracked heels; and beneath nails. Any water-impermeable layer (such as nail polish, paint, or dried glue) must be removed first."
            ),
            GuideReadingSection(
                "Acts That Nullify Wudu",
                "Any discharge from the front or back passages; flowing blood or pus exiting a wound; a mouthful of vomit; sleeping while lying down or leaning on something that supports the body; fainting or loss of consciousness; and audible laughter during Salah by an adult."
            )
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection(
                "ওযুর ৪টি ফরয (হানাফী মাযহাব)",
                "১. সম্পূর্ণ মুখমণ্ডল ধৌত করা — কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কানের লতি থেকে অপর কানের লতি পর্যন্ত।\n২. দুই হাত কনুইসহ ভালোভাবে ধৌত করা।\n৩. মাথার অন্তত এক-চতুর্থাংশ মাসাহ করা।\n৪. দুই পা টাখনুসহ ভালোভাবে ধৌত করা।\nএই স্থানগুলোর মধ্যে চুলের আগা পরিমাণও শুকনো থাকলে ওযু আদায় হবে না।"
            ),
            GuideReadingSection(
                "ওযুর পূর্ণাঙ্গ সুন্নাত ধারাবাহিকতা",
                "নিয়ত ও 'বিসমিল্লাহ' বলে প্রথমে কব্জি পর্যন্ত দুই হাত ৩ বার ধৌত করুন। এরপর মিসওয়াকসহ ৩ বার কুলি করুন এবং ৩ বার নাকে পানি দিয়ে বাম হাতের কনিষ্ঠা আঙুল দিয়ে নাক পরিষ্কার করুন। তারপর মুখমণ্ডল ৩ বার, ডান হাত ও বাম হাত কনুইসহ ৩ বার করে ধৌত করুন। এরপর ভেজা হাতে সম্পূর্ণ মাথা, উভয় কান ও ঘাড় একবার মাসাহ করুন এবং শেষে ডান পা ও বাম পা টাখনুসহ ৩ বার ধৌত করে আঙুল খিলাল করুন।"
            ),
            GuideReadingSection(
                "সতর্কতা: যেসব জায়গা প্রায়ই শুকনো থাকে",
                "আঁটসাঁট আংটি, চুড়ি ও ঘড়ির নিচ; কানের লতি ও চোয়ালের মধ্যবর্তী অংশ; ঘন দাঁড়ির ভেতর (খিলাল করা); কনুইয়ের ভাঁজ এবং পায়ের গোড়ালি ও তলার ফাঁটল ভালোভাবে ঘষে ধুতে হবে। নেইলপলিশ, রঙ বা আঠার মতো পানিনিরোধক আস্তরণ অবশ্যই তুলে ফেলতে হবে।"
            ),
            GuideReadingSection(
                "যেসব কারণে ওযু ভেঙে যায়",
                "পেশাব, পায়খানা বা বায়ু নির্গত হওয়া; শরীরের কোনো অংশ থেকে রক্ত বা পুঁজ বের হয়ে গড়িয়ে পড়া; মুখ ভরে বমি হওয়া; হেলান দিয়ে বা শুয়ে ঘুমানো; অজ্ঞান হওয়া এবং প্রাপ্তবয়স্ক ব্যক্তির নামাযের ভেতরে উচ্চস্বরে (পাশের লোক শুনতে পায় এমনভাবে) হাসা।"
            )
        )
    }

    VisualGuideTopic.GHUSL -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection(
                "غسل کے ۳ فرائض",
                "۱۔ مضمضہ (کلی کرنا): منہ کے ہر حصے، دانتوں کے درمیان اور حلق کے کنارے تک پانی پہنچانا؛ روزہ نہ ہو تو غرغرہ سنت ہے۔\n۲۔ استنشاق (ناک میں پانی): ناک کی نرم ہڈی تک پانی پہنچانا کہ خشک بال برابر بھی جگہ باقی نہ رہے۔\n۳۔ تمام ظاہر جسم پر پانی بہانا: سر کے بالوں کی جڑوں سے پاؤں کے تلووں تک اس طرح دھونا کہ کوئی مقام خشک نہ رہے۔"
            ),
            GuideReadingSection(
                "استنجاء اور شرمگاہ کی طہارت کا ادب",
                "غسل کا سنت طریقہ یہ ہے کہ پہلے دونوں ہاتھ گٹوں تک تین بار دھوئیں۔ پھر بائیں ہاتھ سے استنجاء کریں یعنی شرمگاہ اور اردگرد لگی ہوئی ہر ظاہری نجاست پانی سے اچھی طرح صاف کر لیں۔ اگر کپڑوں یا بدن کے کسی اور حصے پر نجاست ہو تو اسے بھی پہلے دھو کر دور کر لیں، اس کے بعد ہاتھ دوبارہ صاف پانی/صابن سے دھو لیں۔"
            ),
            GuideReadingSection(
                if (gender == UserGenderMode.FEMALE) "خواتین کے بال، چوٹی اور پوشیدہ اعضاء" else "مردوں کے بال، داڑھی اور پوشیدہ اعضاء",
                if (gender == UserGenderMode.FEMALE)
                    "خواتین کی گندھی ہوئی چوٹی کھولنا لازم نہیں، مگر یہ یقینی بنانا فرض ہے کہ چوٹی کی جڑوں اور پورے سر کی کھال تک پانی پہنچ جائے۔ کھلے بال ہوں تو جڑوں سمیت تمام بالوں کا تر ہونا فرض ہے۔ کانوں کے سوراخ، ناف، بغلوں، رانوں کے جوڑ اور جلد کی تمام تہوں میں انگلی پھیر کر پانی پہنچائیں۔"
                else
                    "مردوں کے لیے سر کے تمام بالوں کی جڑوں، داڑھی اور مونچھوں کے نیچے کی کھال تک پانی بہانا فرض ہے؛ اگر بال گندھے ہوں تو بھی کھول کر دھونا فرض ہے۔ ناف کے گڑھے، بغلوں، کانوں کے ظاہری سوراخوں، رانوں کے جوڑ اور شرمگاہ کے اردگرد کی سلوٹوں میں احتیاط سے پانی پہنچائیں۔"
            ),
            GuideReadingSection(
                "مکمل سنت ترتیب",
                "۱۔ نیت اور بسم اللہ کے بعد ہاتھ دھوئیں۔ ۲۔ استنجاء اور نجاست صاف کریں۔ ۳۔ نماز والا مکمل وضو کریں (پانی جمع ہونے کی جگہ ہو تو پاؤں آخر میں دھوئیں)۔ ۴۔ پہلے سر پر تین بار، پھر دائیں کندھے پر تین بار اور پھر بائیں کندھے پر تین بار پانی بہا کر پورے جسم کو مل لیں۔ ۵۔ آخر میں صاف جگہ ہٹ کر دونوں پاؤں اور انگلیوں کے درمیان دھو لیں۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection(
                "The 3 Fard (Obligatory) Acts of Ghusl",
                "1. Mazmazah (Mouth): Rinse every corner of the mouth and between teeth thoroughly (gargle deeply when not fasting).\n2. Istinshaq (Nose): Draw water up to the soft bone of the nostrils so no dry speck remains.\n3. Whole Body: Pour water over the entire outer body from head hair roots down to the soles of the feet, leaving not even a hair-breadth dry."
            ),
            GuideReadingSection(
                "Dignified Istinja & Private Cleanliness",
                "Follow the Sunnah sequence before pouring water over your head: first wash both hands up to the wrists three times. Next, perform Istinja cleanly using the left hand — thoroughly wash the private parts and remove any visible impurity from the surrounding skin or body. Wash your hands thoroughly again before performing Wudu."
            ),
            GuideReadingSection(
                if (gender == UserGenderMode.FEMALE) "Hair Roots, Braids & Hidden Folds (Women)" else "Hair Roots, Beard & Hidden Folds (Men)",
                if (gender == UserGenderMode.FEMALE)
                    "Per Hanafi jurisprudence, a woman need not undo tightly braided hair for Ghusl as long as she ensures water thoroughly reaches every hair root and the entire scalp underneath. Loose hair must be fully wetted from root to tip. Gently wipe water into the navel, ear creases, piercing openings (if open), underarms, groin creases, and between toes."
                else
                    "Men must ensure water reaches the entire scalp, hair roots, beard roots, mustache, and eyebrow skin (long tied hair must be undone). Gently wash inside the navel, outer ear folds, underarms, thigh/groin creases, knees, ankles, and between every toe so no dry spot stays concealed."
            ),
            GuideReadingSection(
                "Complete Sunnah Ghusl Flow",
                "1. Make intention and recite Bismillah.\n2. Wash hands 3x to wrists.\n3. Perform Istinja and remove any physical impurity.\n4. Perform a full Wudu (if standing where water pools, defer washing feet until the end).\n5. Pour water 3x over the head, 3x over the right shoulder, and 3x over the left shoulder, rubbing the entire body carefully.\n6. Step slightly aside onto clean flooring and wash both feet including ankles and between toes."
            )
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection(
                "গোসলের ৩টি ফরয (হানাফী মাযহাব)",
                "১. কুলি করা (মাযমাযাহ): মুখের ভেতরের প্রতিটি অংশ, দাঁতের ফাঁক ও গলার কাছ পর্যন্ত পানি পৌঁছানো। রোজা না থাকলে গড়গড়াসহ কুলি করা সুন্নাত।\n২. নাকে পানি দেওয়া (ইস্তিনশাক): নাকের নরম হাড় পর্যন্ত পানি পৌঁছানো, যেন কোনো অংশ শুকনো না থাকে।\n৩. সমস্ত শরীর ধৌত করা: মাথার চুলের গোড়া থেকে পায়ের তলা পর্যন্ত সম্পূর্ণ বাহ্যিক শরীরে এমনভাবে পানি প্রবাহিত করা যেন চুল পরিমাণও শুকনো না থাকে।"
            ),
            GuideReadingSection(
                "ইস্তিনজা ও গোপনাঙ্গের পবিত্রতার শালীন নিয়ম",
                "গোসলের সুন্নাত পদ্ধতি অনুযায়ী সারা গায়ে পানি ঢালার আগেই প্রথমে দুই হাত কব্জি পর্যন্ত ৩ বার ধুয়ে নিন। এরপর বাম হাত দিয়ে ইস্তিনজা করুন — অর্থাৎ গোপনাঙ্গ ও তার চারপাশে লেগে থাকা যেকোনো দৃশ্যমান অপবিত্রতা পানি দিয়ে ভালোভাবে পরিষ্কার করুন। শরীরের অন্য কোথাও নাপাকি লেগে থাকলেও তা আগেই ধুয়ে ফেলুন। এরপর আবার হাত ভালোভাবে ধুয়ে নিন।"
            ),
            GuideReadingSection(
                if (gender == UserGenderMode.FEMALE) "মহিলাদের চুলের গোড়া, বেণী ও শরীরের ভাঁজ" else "পুরুষদের চুলের গোড়া, দাঁড়ি ও শরীরের ভাঁজ",
                if (gender == UserGenderMode.FEMALE)
                    "হানাফী ফিকহ অনুযায়ী মহিলাদের চুল শক্ত করে বেণী বাঁধা থাকলে গোসলের সময় তা খোলা জরুরি নয়; তবে মাথার প্রতিটি চুলের গোড়া ও ত্বকে পানি পৌঁছানো ফরয। চুল খোলা থাকলে আগা থেকে গোড়া পর্যন্ত সম্পূর্ণ ভেজাতে হবে। পাশাপাশি নাভির গর্ত, কানের ভাঁজ ও দুলের ছিদ্রের বহির্ভাগ, বগল, হাঁটুর পেছন, উরুর সংযোগস্থল ও পায়ের আঙুলের ফাঁকে আঙুল দিয়ে পানি পৌঁছানো আবশ্যক।"
                else
                    "পুরুষদের মাথার চুলের গোড়া, দাঁড়ি, গোঁফ ও ভ্রূর নিচের ত্বকে পানি পৌঁছানো ফরয (বড় চুল বাঁধা থাকলেও খুলে ধুতে হবে)। নাভির গর্ত, কানের ভাঁজ ও ছিদ্রের বহির্ভাগ, বগল, উরুর সংযোগস্থল, হাঁটুর পেছন, গোড়ালি এবং পায়ের আঙুলের ফাঁকে ভালোভাবে পানি ঘষে পৌঁছানো জরুরি যেন কোনো লুকানো জায়গা শুকনো না থাকে।"
            ),
            GuideReadingSection(
                "সুন্নাত অনুযায়ী পূর্ণাঙ্গ গোসলের ধাপসমূহ",
                "১. অন্তরে পবিত্রতার নিয়ত ও 'বিসমিল্লাহ' পাঠ করুন।\n২. দুই হাত কব্জি পর্যন্ত ৩ বার ধৌত করুন।\n৩. ইস্তিনজা করে শরীর ও গোপনাঙ্গের অপবিত্রতা পরিষ্কার করুন।\n৪. নামাযের মতো পূর্ণাঙ্গ ওযু করুন (পানি জমে থাকলে পা একেবারে শেষে ধুবেন)।\n৫. প্রথমে মাথায় ৩ বার, এরপর ডান কাঁধে ৩ বার ও বাম কাঁধে ৩ বার পানি ঢেলে সমস্ত শরীর ভালোভাবে ঘষে ধৌত করুন।\n৬. শেষে পরিষ্কার স্থানে সরে উভয় পা টাখনুসহ ও আঙুলের ফাঁকসহ ভালোভাবে ধৌত করুন।"
            )
        )
    }

    VisualGuideTopic.NAMAZ_MALE -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection(
                "نماز کے شرائط اور نیت",
                "پاک بدن، پاک کپڑے، پاک جگہ، ستر چھپانا (ناف سے گھٹنوں سمیت)، وقت کا داخل ہونا، قبلہ رخ ہونا اور دل سے نماز کی نیت کرنا شرط ہے۔"
            ),
            GuideReadingSection(
                "تکبیر، قیام اور قراءت",
                "سیدھے کھڑے ہو کر قدموں میں تقریباً چار انگلی کا فاصلہ رکھیں۔ کانوں کی لو تک ہاتھ اٹھا کر 'اللّٰهُ أَكْبَرُ' کہتے ہوئے ناف کے نیچے دائیں ہاتھ سے بائیں کلائی پکڑ کر باندھ لیں۔ ثناء، تعوذ، تسمیہ، سورہ فاتحہ اور کوئی سورت تلاوت کریں۔"
            ),
            GuideReadingSection(
                "رکوع، قومہ، سجدہ اور قعدہ",
                "رکوع میں کمر سیدھی رکھ کر تین بار 'سُبْحَانَ رَبِّيَ الْعَظِيمِ' کہیں۔ قومہ میں سیدھے کھڑے ہو کر 'رَبَّنَا لَكَ الْحَمْدُ' کہیں۔ سجدے میں پیشانی، ناک کی ہڈی، ہتھیلیاں، گھٹنے اور پاؤں کی انگلیاں زمین پر رکھ کر تین بار 'سُبْحَانَ رَبِّيَ الْأَعْلَى' کہیں۔ جلسہ اور قعدہ میں بایاں پاؤں بچھا کر اس پر بیٹھیں اور دایاں پاؤں کھڑا رکھیں۔"
            ),
            GuideReadingSection(
                "اختتام اور سلام",
                "آخری قعدہ میں التحیات، درودِ ابراہیم اور دعائے ماثورہ پڑھ کر پہلے دائیں اور پھر بائیں جانب سلام پھیریں۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection(
                "Prerequisites & Standing (Qiyam)",
                "Ensure clean body, clothes, and place; cover Awrah (navel through knees); pray inside the valid time facing Qiblah; make firm heart intention. Stand with feet roughly 4 fingers apart, raise hands to earlobes saying 'Allahu Akbar', and fold right hand over left wrist below the navel. Recite Sana, Ta'awwuz, Tasmiyah, Surah Fatihah, and another Surah."
            ),
            GuideReadingSection(
                "Ruku & Standing Back Up (Qaumah)",
                "Bow saying 'Allahu Akbar' with head and back level, hands gripping knees firmly with fingers spread, and recite 'Subhana Rabbiyal Azeem' at least 3 times. Rise fully upright saying 'Sami Allahu liman Hamidah', pause calmly, and say 'Rabbana lakal Hamd'."
            ),
            GuideReadingSection(
                "Sajdah & Sitting (Jalsah / Qa'dah)",
                "Descend placing knees first, then palms, then nose bone and forehead. Keep elbows elevated away from ribs and ground, with toes bent toward Qiblah. Recite 'Subhana Rabbiyal A'la' 3 times. Between prostrations and in Qa'dah, flatten the left foot underneath you and keep the right foot upright with toes facing Qiblah."
            ),
            GuideReadingSection(
                "Closing Tashahhud & Salam",
                "In final Qa'dah recite Tashahhud (At-Tahiyyat), Durood Ibrahim, and a prophetic Dua (e.g., Allahumma inni zalamtu nafsi...). Complete the prayer turning face to the right then left saying 'Assalamu alaikum wa Rahmatullah'."
            )
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection(
                "নামাযের পূর্বশর্ত ও তাকবীরে তাহরীমা",
                "শরীর, কাপড় ও জায়গা পাক থাকা; সতর ঢাকা (পুরুষের জন্য নাভি থেকে হাঁটুসহ); ওয়াক্ত হওয়া; কিবলামুখী হওয়া এবং অন্তরে নিয়ত করা। দুই পায়ের মাঝে আনুমানিক চার আঙুল ফাঁক রেখে কিবলামুখী দাঁড়িয়ে কান পর্যন্ত হাত তুলে 'আল্লাহু আকবার' বলে নাভির নিচে ডান হাতের তালু বাম হাতের পিঠে রেখে কব্জি হালকা ধরে বাঁধুন।"
            ),
            GuideReadingSection(
                "কিয়াম, কিরাত ও রুকু",
                "সানা, আ‘উযুবিল্লাহ, বিসমিল্লাহ, সূরা ফাতিহা ও অন্য একটি সূরা/কমপক্ষে ৩ ছোট আয়াত পড়ুন। এরপর 'আল্লাহু আকবার' বলে রুকুতে যান — পিঠ ও মাথা সমান রেখে আঙুল ফাঁক করে দুই হাঁটু দৃঢ়ভাবে ধরে কমপক্ষে ৩ বার 'সুবহানা রব্বিয়াল আযীম' পড়ুন। এরপর 'সামি‘আল্লাহু লিমান হামিদাহ' বলে সোজা দাঁড়িয়ে 'রব্বানা লাকাল হামদ' বলুন।"
            ),
            GuideReadingSection(
                "সিজদা, জলসা ও কা‘দা",
                "সিজদায় যাওয়ার সময় আগে হাঁটু, এরপর দুই হাতের তালু, এরপর নাক ও কপাল মাটিতে রাখুন। কনুই পাঁজর ও মাটি থেকে দূরে ও ওপরে রাখুন এবং উভয় পায়ের আঙুল কিবলামুখী রাখুন। কমপক্ষে ৩ বার 'সুবহানা রব্বিয়াল আ‘লা' পড়ুন। জলসা ও কা‘দায় বাম পা বিছিয়ে তার ওপর বসুন এবং ডান পা খাড়া রেখে আঙুল কিবলামুখী রাখুন।"
            ),
            GuideReadingSection(
                "শেষ বৈঠক ও সালাম",
                "শেষ বৈঠকে তাশাহ্‌হুদ (আত্তাহিয়্যাতু), দরূদে ইবরাহীম ও দোয়ায়ে মাসূরা পড়ে প্রথমে ডান দিকে এবং পরে বাম দিকে 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ' বলে নামায শেষ করুন।"
            )
        )
    }

    VisualGuideTopic.NAMAZ_FEMALE -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection(
                "خواتین کے لیے ستر اور پردہ",
                "نماز میں چہرہ، ہتھیلیاں اور پاؤں کے تلووں/ٹخنوں کے علاوہ پورا بدن، بال اور بازو چھپانا فرض ہے۔ باریک دوپٹہ یا چست لباس جس سے بال یا جلد جھلکے، درست نہیں۔"
            ),
            GuideReadingSection(
                "تکبیر اور قیام",
                "پاؤں ملا کر کھڑی ہوں۔ دوپٹے کے اندر ہاتھ رکھ کر صرف کندھوں تک اٹھائیں۔ پھر سینے پر بائیں ہاتھ کی پشت پر دایاں ہاتھ ہلکا سا رکھیں۔"
            ),
            GuideReadingSection(
                "رکوع اور سجدہ (سمٹ کر)",
                "رکوع میں صرف اتنا جھکیں کہ ہاتھ گھٹنوں تک پہنچ جائیں، انگلیاں ملا کر گھٹنوں پر رکھیں اور کہنیاں پہلو سے لگی رہیں۔ سجدے میں پیٹ رانوں سے، بازو پہلو سے اور کلائیاں زمین سے ملا کر خوب سمٹ کر سجدہ کریں۔"
            ),
            GuideReadingSection(
                "قعدہ اور سلام",
                "قعدہ میں بائیں سرین پر بیٹھ کر دونوں پاؤں دائیں طرف نکال کر رکھیں (تورّک)۔ التحیات، درود شریف اور دعا پڑھ کر دائیں اور بائیں سلام پھیریں۔"
            )
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection(
                "Concealment (Satr) for Women",
                "During Salah, the entire body including hair, neck, arms, and upper feet must be covered in loose non-sheer clothing; only the face, palms, and lower feet (per Hanafi ruling) may remain visible."
            ),
            GuideReadingSection(
                "Takbir & Qiyam",
                "Stand with feet close together. Raise hands gently only up to the shoulders inside your scarf saying 'Allahu Akbar'. Rest the right palm softly over the back of the left hand over the chest without tightly gripping the wrist."
            ),
            GuideReadingSection(
                "Ruku & Compact Sajdah",
                "In Ruku, bow modestly just enough for fingers (kept together) to touch the knees with elbows tucked against your sides. In Sajdah, prostrate compactly: bring abdomen close to thighs, arms against sides, and forearms flat on the mat."
            ),
            GuideReadingSection(
                "Qa'dah (Tawarruk) & Salam",
                "Sit calmly on the left hip with both feet extended gently toward the right side. Recite Tashahhud, Durood, and Dua, then turn right and left with Salam."
            )
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection(
                "মহিলাদের সতর ও পর্দার বিধান",
                "নামাযে মুখমণ্ডল, হাতের কব্জি পর্যন্ত তালু এবং টাখনুর নিচে পায়ের পাতা ব্যতীত মাথা, চুল, ঘাড়, কান ও সম্পূর্ণ শরীর ঢিলেঢালা ও পুরু কাপড়ে ঢেকে রাখা ফরয।"
            ),
            GuideReadingSection(
                "তাকবীর ও কিয়াম",
                "উভয় পা কাছাকাছি মিলিয়ে দাঁড়ান। ওড়নার ভেতরে হাত রেখে কেবল কাঁধ পর্যন্ত তুলে 'আল্লাহু আকবার' বলুন এবং বুকের ওপর বাম হাতের পিঠে ডান হাতের তালু আলতোভাবে রাখুন (কব্জি আঁকড়ে ধরার প্রয়োজন নেই)।"
            ),
            GuideReadingSection(
                "রুকু ও সংকুচিত সিজদা",
                "রুকুতে সামান্য ঝুঁকে আঙুল মিলিয়ে কেবল হাঁটু স্পর্শ করুন এবং কনুই পাঁজরের সাথে মিলিয়ে রাখুন। সিজদায় সম্পূর্ণ পর্দা রক্ষার্থে পেট উরুর সাথে, বাহু পাঁজরের সাথে এবং কনুই মাটির সাথে মিলিয়ে সংকুচিতভাবে সিজদা করুন।"
            ),
            GuideReadingSection(
                "কা‘দা ও সালাম",
                "জলসা ও কা‘দায় বাম নিতম্বের ওপর বসে উভয় পা ডান দিকে বের করে দিন। তাশাহ্‌হুদ, দরূদ ও দোয়া পড়ে উভয় দিকে সালাম ফেরান।"
            )
        )
    }

    VisualGuideTopic.TAYAMMUM -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection("کب جائز ہے؟", "پانی ایک میل کے فاصلے پر بھی نہ ملے، یا بیماری بڑھنے کا شرعی اندیشہ ہو، یا سخت سردی میں گرم کرنے کا انتظام نہ ہو اور جان یا شدید مرض کا خطرہ ہو۔"),
            GuideReadingSection("۳ فرائض", "۱۔ نیت کرنا۔ ۲۔ پاک مٹی یا پتھر پر ہاتھ مار کر جھاڑیں اور پورے چہرے کا مسح کریں۔ ۳۔ دوبارہ ہاتھ مار کر جھاڑیں اور کہنیوں سمیت دونوں ہاتھوں کا مسح کریں۔"),
            GuideReadingSection("تیمم کن چیزوں سے ٹوٹتا ہے؟", "ہر وہ چیز جو وضو (یا غسل) توڑتی ہے اور پانی پر قدرت مل جانا۔")
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection("When Permitted", "When water is unavailable within ~1 mile (or safe reach), or using water would genuinely worsen illness or cause severe harm."),
            GuideReadingSection("3 Fard Steps", "1. Clear heart intention (Niyyah). 2. Strike clean earth once, shake excess dust, wipe the whole face. 3. Strike clean earth a second time, shake excess dust, wipe both arms including elbows."),
            GuideReadingSection("What Breaks Tayammum", "Everything that breaks Wudu/Ghusl, plus gaining safe access to sufficient water.")
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection("কখন তায়াম্মুম বৈধ?", "প্রায় ১ মাইলের মধ্যে পানি না পাওয়া গেলে, অথবা অসুস্থতার কারণে পানি ব্যবহার ক্ষতিকর হলে কিংবা পানি পেতে জীবন/সম্পদের আশঙ্কা থাকলে।"),
            GuideReadingSection("৩টি ফরয ধাপ", "১. পবিত্রতার নিয়ত করা। ২. পাক মাটি বা পাথরে প্রথমবার হাত মেরে ঝেড়ে সম্পূর্ণ মুখমণ্ডল মাসাহ করা। ৩. দ্বিতীয়বার হাত মেরে ঝেড়ে কনুইসহ দুই হাত মাসাহ করা।"),
            GuideReadingSection("যে কারণে তায়াম্মুম ভাঙে", "ওযু ও গোসল ভঙ্গের সব কারণ এবং নিরাপদভাবে পর্যাপ্ত পানি পাওয়া গেলে।")
        )
    }

    VisualGuideTopic.MASAH -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection("خفین (چمڑے کے موزوں) پر مسح کی شرائط", "کامل وضو کی حالت میں پہنا ہو، ٹخنوں سمیت پاؤں چھپائے، پانی فوراً اندر نہ پہنچے اور ایک میل مسلسل چلنے پر نہ پھٹے۔"),
            GuideReadingSection("طریقہ اور مدت", "موزے کی اوپری سطح پر ہاتھ کی تین چھوٹی انگلیوں کے برابر تر ہاتھ انگلیوں سے پنڈلی کی طرف کھینچیں۔ مقیم ۲۴ گھنٹے اور مسافر ۷۲ گھنٹے تک مسح کر سکتا ہے (پہننے کے بعد پہلی بار وضو ٹوٹنے سے)۔"),
            GuideReadingSection("پٹی یا پلاسٹر پر مسح", "زخم دھونا نقصان دہ ہو تو پٹی کے بیشتر حصے پر ایک بار تر ہاتھ پھیر لینا غسل و وضو دونوں میں دھونے کے قائم مقام ہے۔")
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection("Conditions for Khuffayn", "Put on in complete Wudu; cover up to and including the ankles; durable enough for walking ~3 miles; resist instant water penetration; stay secured on the feet without tying."),
            GuideReadingSection("Method & Duration", "Draw three wet fingers upward along the top surface from toes toward the shin. Valid 24 hours for residents and 72 hours for travelers from the first Wudu break after wearing."),
            GuideReadingSection("Bandages & Casts", "If washing harms a wound, gently wiping once over the majority of the bandage surface with wet fingers counts in place of washing.")
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection("চামড়ার মোজায় মাসাহর শর্তাবলী", "পূর্ণ ওযু অবস্থায় পরা, টাখনুসহ পা ঢাকা, সাধারণভাবে প্রায় ৩ মাইল হাঁটা যায় এমন মজবুত হওয়া ও তাৎক্ষণিক পানি প্রবেশ না করা।"),
            GuideReadingSection("পদ্ধতি ও মেয়াদ", "মোজার ওপরের পিঠে কমপক্ষে ৩ আঙুল পরিমাণ ভেজা হাত নিচ থেকে ওপরের দিকে টানুন। প্রথম ওযু ভাঙা থেকে মুকীম ২৪ ঘণ্টা ও মুসাফির ৭২ ঘণ্টা মাসাহ করতে পারবেন।"),
            GuideReadingSection("ব্যান্ডেজ ও প্লাস্টারে মাসাহ", "ক্ষতস্থানে পানি লাগানো ক্ষতিকর হলে ব্যান্ডেজের ওপরের অধিকাংশ স্থানে একবার ভেজা হাত বুলিয়ে নেওয়া ধোয়ার সমতুল্য।")
        )
    }

    VisualGuideTopic.SAJDAH_SAHW_WITR -> when (lang) {
        AppLanguage.URDU -> listOf(
            GuideReadingSection("سجدہ سہو کب واجب ہوتا ہے؟", "نماز میں بھول کر کسی واجب کا چھوٹ جانا یا آگے پیچھے ہو جانا، جیسے سورہ فاتحہ بھولنا، قعدہ اولیٰ میں نہ بیٹھنا یا پہلی دو رکعت میں سورت ملانا بھول جانا۔ فرض چھوٹ جائے تو نماز لوٹانی ہوگی۔"),
            GuideReadingSection("سجدہ سہو کا کامل طریقہ", "آخری قعدہ میں صرف التحیات پڑھ کر دائیں جانب ایک سلام پھیریں، پھر 'اللّٰهُ أَكْبَرُ' کہتے ہوئے دو سجدے کریں، پھر دوبارہ بیٹھ کر التحیات، درود شریف اور دعا پڑھ کر دونوں جانب سلام پھیریں۔"),
            GuideReadingSection("وتر کی تیسری رکعت اور دعائے قنوت", "تیسری رکعت میں سورہ فاتحہ اور سورت کے بعد رکوع سے پہلے تکبیر کہہ کر ہاتھ اٹھائیں اور پھر ہاتھ باندھ کر دعائے قنوت آہستہ پڑھیں؛ اس کے بعد رکوع کریں۔")
        )
        AppLanguage.ENGLISH -> listOf(
            GuideReadingSection("When Sajdah Sahw Is Wajib", "Whenever a Wajib act is unintentionally missed, delayed, or repeated — e.g., omitting Surah Fatihah, skipping the first Qa'dah, or missing the additional Surah in the first two rakats. Missing a Fard requires repeating the Salah."),
            GuideReadingSection("Step-by-Step Correction", "In final Qa'dah recite Tashahhud only, turn once to the right saying 'Assalamu alaikum wa Rahmatullah', perform two calm Sajdahs, sit back up to recite Tashahhud, Durood, and Dua, then conclude with Salam to both sides."),
            GuideReadingSection("Witr 3rd Rakat & Qunoot", "After Surah Fatihah and a Surah in the 3rd rakat, say 'Allahu Akbar' raising hands (earlobes for men, shoulders under scarf for women), refold hands, silently recite Dua Qunoot, then proceed to Ruku.")
        )
        AppLanguage.BANGLA -> listOf(
            GuideReadingSection("কখন সিজদায়ে সাহু ওয়াজিব হয়?", "নামাযে ভুলে কোনো ওয়াজিব বাদ পড়লে, আগে-পিছে হলে বা পুনরাবৃত্তি ঘটলে — যেমন সূরা ফাতিহা বাদ পড়া, প্রথম বৈঠকে না বসে দাঁড়িয়ে যাওয়া বা প্রথম দুই রাকাতে সূরা না মেলানো। তবে ফরয ছুটে গেলে নামায পুনরায় পড়তে হবে।"),
            GuideReadingSection("সিজদায়ে সাহুর পূর্ণাঙ্গ নিয়ম", "শেষ বৈঠকে শুধু তাশাহ্‌হুদ (আত্তাহিয়্যাতু) পড়ে ডান দিকে মাত্র এক সালাম ফেরান। এরপর পরপর ২টি সিজদা করে আবার বসুন এবং তাশাহ্‌হুদ, দরূদে ইবরাহীম ও দোয়ায়ে মাসূরা পড়ে ডানে-বামে উভয় দিকে সালাম ফেরান।"),
            GuideReadingSection("বিতরের ৩য় রাকাত ও দোয়ায়ে কুনুত", "৩য় রাকাতে সূরা ফাতিহা ও অন্য সূরা মিলানোর পর রুকুতে যাওয়ার আগে 'আল্লাহু আকবার' বলে হাত তুলে (পুরুষ কান পর্যন্ত, মহিলা ওড়নার ভেতরে কাঁধ পর্যন্ত) আবার হাত বেঁধে নীরবে দোয়ায়ে কুনুত পড়ুন এবং এরপর রুকু করুন।")
        )
    }
}
