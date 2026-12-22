package com.example.util

import com.example.data.model.AppLanguage
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationArea(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String = nameEn
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class LocationThana(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String = nameEn,
    val areas: List<LocationArea>,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class LocationDistrict(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String = nameEn,
    val latitude: Double,
    val longitude: Double,
    val thanas: List<LocationThana>
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class LocationDivision(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String = nameEn,
    val districts: List<LocationDistrict>
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class LocationCountry(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameUr: String,
    val divisions: List<LocationDivision>
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> nameBn
        AppLanguage.URDU -> nameUr
        AppLanguage.ENGLISH -> nameEn
    }
}

data class SelectedLocationHierarchy(
    val country: LocationCountry,
    val division: LocationDivision,
    val district: LocationDistrict,
    val thana: LocationThana,
    val area: LocationArea
) {
    fun formattedAddress(lang: AppLanguage): String {
        val parts = listOf(
            area.label(lang),
            thana.label(lang),
            district.label(lang)
        ).distinct()
        return parts.joinToString(", ")
    }

    fun fullBreadcrumb(lang: AppLanguage): String {
        return listOf(
            area.label(lang),
            thana.label(lang),
            district.label(lang),
            division.label(lang),
            country.label(lang)
        ).distinct().joinToString(", ")
    }
}

/**
 * 5-Level Cascading Administrative Location Registry:
 * Country -> Division/State -> District -> Thana/Upazila -> Area/Locality
 * Covers all 8 Divisions and all 64 Districts of Bangladesh plus India, Pakistan, Haramain & World.
 */
object LocationHierarchy {

    private fun defaultBdAreas(thanaId: String, thanaBn: String, thanaEn: String): List<LocationArea> = listOf(
        LocationArea("${thanaId}_sadar", "$thanaBn সদর / মূল বাজার", "$thanaEn Sadar / Main Bazar", "$thanaEn صدر"),
        LocationArea("${thanaId}_poura", "$thanaBn পৌরসভা এলাকা", "$thanaEn Pourashava Area", "$thanaEn میونسپل ایریا"),
        LocationArea("${thanaId}_markaz", "$thanaBn কেন্দ্রীয় মসজিদ এলাকা", "$thanaEn Central Mosque Area", "$thanaEn مرکزی مسجد ایریا"),
        LocationArea("${thanaId}_station", "$thanaBn বাসস্ট্যান্ড / স্টেশন", "$thanaEn Bus Stand / Station", "$thanaEn اسٹیشن ایریا"),
        LocationArea("${thanaId}_north", "উত্তর $thanaBn ইউনিয়ন", "North $thanaEn Union", "شمالی $thanaEn"),
        LocationArea("${thanaId}_south", "দক্ষিণ $thanaBn ইউনিয়ন", "South $thanaEn Union", "جنوبی $thanaEn")
    )

    private fun defaultWorldAreas(thanaId: String, thanaBn: String, thanaEn: String): List<LocationArea> = listOf(
        LocationArea("${thanaId}_central", "$thanaBn সেন্ট্রাল", "$thanaEn Central", "$thanaEn سینٹرل"),
        LocationArea("${thanaId}_north", "উত্তর $thanaBn", "North $thanaEn", "شمالی $thanaEn"),
        LocationArea("${thanaId}_south", "দক্ষিণ $thanaBn", "South $thanaEn", "جنوبی $thanaEn"),
        LocationArea("${thanaId}_east", "পূর্ব $thanaBn", "East $thanaEn", "مشرقی $thanaEn"),
        LocationArea("${thanaId}_west", "পশ্চিম $thanaBn", "West $thanaEn", "مغربی $thanaEn")
    )

    private fun bdThana(
        id: String,
        bn: String,
        en: String,
        customAreas: List<Triple<String, String, String>>? = null
    ): LocationThana {
        val areas = customAreas?.mapIndexed { idx, (aBn, aEn, aUr) ->
            LocationArea("${id}_a$idx", aBn, aEn, aUr)
        } ?: defaultBdAreas(id, bn, en)
        return LocationThana(id = id, nameBn = bn, nameEn = en, nameUr = en, areas = areas)
    }

    private fun simpleBdThanas(prefix: String, pairs: List<Pair<String, String>>): List<LocationThana> =
        pairs.mapIndexed { idx, (bn, en) ->
            bdThana("${prefix}_t$idx", bn, en)
        }

    private fun worldThana(
        id: String,
        bn: String,
        en: String,
        ur: String = en,
        customAreas: List<Triple<String, String, String>>? = null
    ): LocationThana {
        val areas = customAreas?.mapIndexed { idx, (aBn, aEn, aUr) ->
            LocationArea("${id}_a$idx", aBn, aEn, aUr)
        } ?: defaultWorldAreas(id, bn, en)
        return LocationThana(id = id, nameBn = bn, nameEn = en, nameUr = ur, areas = areas)
    }

    val COUNTRIES: List<LocationCountry> by lazy {
        listOf(
            enrichBangladeshThanaCoords(buildBangladesh()),
            buildIndia(),
            buildPakistan(),
            buildSaudiArabia(),
            buildUae(),
            buildQatar(),
            buildUk(),
            buildUsa()
        )
    }

    private fun enrichBangladeshThanaCoords(country: LocationCountry): LocationCountry {
        return country.copy(
            divisions = country.divisions.map { division ->
                division.copy(
                    districts = division.districts.map { district ->
                        district.copy(
                            thanas = district.thanas.map { thana ->
                                val coords = BdUpazilaCoords.find(district.id, thana.nameEn)
                                if (coords != null) {
                                    thana.copy(latitude = coords.first, longitude = coords.second)
                                } else {
                                    thana
                                }
                            }
                        )
                    }
                )
            }
        )
    }

    private fun buildBangladesh(): LocationCountry = LocationCountry(
        id = "bd",
        nameBn = "বাংলাদেশ",
        nameEn = "Bangladesh",
        nameUr = "بنگلہ دیش",
        divisions = listOf(
            // 1. ঢাকা বিভাগ (13 districts)
            LocationDivision(
                id = "bd_dhaka",
                nameBn = "ঢাকা বিভাগ",
                nameEn = "Dhaka Division",
                nameUr = "ڈھاکہ ڈویژن",
                districts = listOf(
                    LocationDistrict(
                        id = "dhaka", nameBn = "ঢাকা", nameEn = "Dhaka", nameUr = "ڈھاکہ",
                        latitude = 23.8103, longitude = 90.4125,
                        thanas = listOf(
                            bdThana("dhk_dhanmondi", "ধানমন্ডি", "Dhanmondi", listOf(
                                Triple("ধানমন্ডি ১৫ / সাতমসজিদ রোড", "Dhanmondi 15 / Satmasjid Rd", "دھانمنڈی ۱۵"),
                                Triple("ধানমন্ডি ৩২", "Dhanmondi 32", "دھانمنڈی ۳۲"),
                                Triple("ঝিগাতলা", "Jigatola", "جھگاتلہ"),
                                Triple("কলাবাগান", "Kalabagan", "کلا باگان"),
                                Triple("শুক্রাবাদ", "Shukrabad", "شکرآباد"),
                                Triple("শংকর", "Shankar", "شنکر")
                            )),
                            bdThana("dhk_mirpur", "মিরপুর", "Mirpur", listOf(
                                Triple("মিরপুর ১০", "Mirpur 10", "میرپور ۱۰"),
                                Triple("মিরপুর ১", "Mirpur 1", "میرپور ۱"),
                                Triple("মিরপুর ২", "Mirpur 2", "میرپور ۲"),
                                Triple("মিরপুর ১১", "Mirpur 11", "میرپور ۱۱"),
                                Triple("মিরপুর ১২ / পল্লবী", "Mirpur 12 / Pallabi", "میرپور ۱۲"),
                                Triple("কাজীপাড়া", "Kazipara", "قاضی پاڑہ"),
                                Triple("শেওড়াপাড়া", "Shewrapara", "شیوڑاپاڑہ")
                            )),
                            bdThana("dhk_uttara", "উত্তরা", "Uttara", listOf(
                                Triple("উত্তরা সেক্টর ৩ / জসিমউদ্দিন", "Uttara Sector 3", "اترا سیکٹر ۳"),
                                Triple("উত্তরা সেক্টর ৭", "Uttara Sector 7", "اترا سیکٹر ۷"),
                                Triple("উত্তরা সেক্টর ১০", "Uttara Sector 10", "اترا سیکٹر ۱۰"),
                                Triple("উত্তরা সেক্টর ১১", "Uttara Sector 11", "اترا سیکٹر ۱۱"),
                                Triple("আজমপুর", "Azampur", "عظم پور"),
                                Triple("দিয়াবাড়ী", "Diabari", "دیاباڑی")
                            )),
                            bdThana("dhk_gulshan", "গুলশান ও বনানী", "Gulshan & Banani", listOf(
                                Triple("গুলশান ১", "Gulshan 1", "گلشن ۱"),
                                Triple("গুলশান ২", "Gulshan 2", "گلشن ۲"),
                                Triple("বনানী", "Banani", "بنانی"),
                                Triple("বারিধারা", "Baridhara", "باری دھارہ"),
                                Triple("নিকেতন", "Niketan", "نکیتن")
                            )),
                            bdThana("dhk_mohammadpur", "মোহাম্মদপুর", "Mohammadpur", listOf(
                                Triple("তাজমহল রোড", "Tajmahal Road", "تاج محل روڈ"),
                                Triple("মোহাম্মদীয়া হাউজিং", "Mohammadiya Housing", "محمدیہ ہاؤسنگ"),
                                Triple("বসিলা", "Bosila", "بسیلہ"),
                                Triple("লালমাটিয়া", "Lalmatia", "لال مٹیا"),
                                Triple("আদাবর", "Adabor", "ادابور")
                            )),
                            bdThana("dhk_motijheel", "মতিঝিল ও পল্টন", "Motijheel & Paltan", listOf(
                                Triple("বায়তুল মোকাররম / পুরানা পল্টন", "Baitul Mukarram / Paltan", "بیت المکرم / پلٹن"),
                                Triple("মতিঝিল বাণিজ্যিক এলাকা", "Motijheel C/A", "موتی جھیل"),
                                Triple("কমলাপুর", "Kamalapur", "کملہ پور"),
                                Triple("কাকরাইল", "Kakrail", "کاکرائیل"),
                                Triple("ফকিরাপুল", "Fakirapool", "فقیرہ پل")
                            )),
                            bdThana("dhk_jatrabari", "যাত্রাবাড়ী ও ডেমরা", "Jatrabari & Demra", listOf(
                                Triple("যাত্রাবাড়ী চৌরাস্তা", "Jatrabari Chourasta", "جاتراباڑی"),
                                Triple("শনির আখড়া", "Shonir Akhra", "شنیر اکھڑہ"),
                                Triple("সায়েদাবাদ", "Sayedabad", "سیدآباد"),
                                Triple("কাজলা", "Kajla", "کاجلہ"),
                                Triple("ডেমরা স্টাফ কোয়ার্টার", "Demra Staff Quarter", "ڈیمرا")
                            )),
                            bdThana("dhk_lalbagh", "লালবাগ ও পুরান ঢাকা", "Lalbagh & Old Dhaka", listOf(
                                Triple("লালবাগ কেল্লা মোড়", "Lalbagh Fort", "لال باغ"),
                                Triple("চকবাজার", "Chawkbazar", "چوک بازار"),
                                Triple("আজিমপুর", "Azimpur", "عظیم پور"),
                                Triple("সদরঘাট / ইসলামপুর", "Sadarghat / Islampur", "صدر گھاٹ"),
                                Triple("ওয়ারী", "Wari", "واری")
                            )),
                            bdThana("dhk_badda", "বাড্ডা ও রামপুরা", "Badda & Rampura", listOf(
                                Triple("মধ্য বাড্ডা", "Middle Badda", "مڈل بڈہ"),
                                Triple("উত্তর বাড্ডা", "North Badda", "نارتھ بڈہ"),
                                Triple("রামপুরা", "Rampura", "رامپورہ"),
                                Triple("বনশ্রী", "Banasree", "بناسری"),
                                Triple("আফতাবনগর", "Aftabnagar", "آفتاب نگر")
                            )),
                            bdThana("dhk_khilgaon", "খিলগাঁও ও বাসাবো", "Khilgaon & Basabo", listOf(
                                Triple("খিলগাঁও তালতলা", "Khilgaon Taltola", "کھلگاؤں"),
                                Triple("গোড়ান", "Goran", "گوران"),
                                Triple("বাসাবো", "Basabo", "بسابو"),
                                Triple("মুগদা", "Mugda", "مگدا")
                            )),
                            bdThana("dhk_savar", "সাভার", "Savar", listOf(
                                Triple("সাভার বাজার বাসস্ট্যান্ড", "Savar Bazar", "ساور بازار"),
                                Triple("আশুলিয়া", "Ashulia", "آشولیہ"),
                                Triple("হেমায়েতপুর", "Hemayetpur", "حمایت پور"),
                                Triple("জাহাঙ্গীরনগর এলাকা", "Jahangirnagar Area", "جہانگیرنگر"),
                                Triple("ইপিজেড / বাইপাইল", "DEPZ / Baipail", "بائی پائل")
                            )),
                            bdThana("dhk_keraniganj", "কেরানীগঞ্জ", "Keraniganj", listOf(
                                Triple("জিনজিরা", "Jinjira", "جنجیرہ"),
                                Triple("আগানগর", "Aganagar", "آگانگر"),
                                Triple("কদমতলী", "Kadamtoli", "کدمتلی"),
                                Triple("আটিবাজার", "Atibazar", "آٹی بازار")
                            )),
                            bdThana("dhk_dhamrai", "ধামরাই", "Dhamrai"),
                            bdThana("dhk_dohar", "দোহার", "Dohar"),
                            bdThana("dhk_nawabganj", "নবাবগঞ্জ", "Nawabganj")
                        )
                    ),
                    LocationDistrict("gazipur", "গাজীপুর", "Gazipur", "غازی پور", 23.9999, 90.4203,
                        simpleBdThanas("gzp", listOf(
                            "গাজীপুর সদর / জয়দেবপুর" to "Gazipur Sadar",
                            "টঙ্গী" to "Tongi",
                            "কালিয়াকৈর" to "Kaliakair",
                            "শ্রীপুর" to "Sreepur",
                            "কাপাসিয়া" to "Kapasia",
                            "কালীগঞ্জ" to "Kaliganj"
                        ))),
                    LocationDistrict("narayanganj", "নারায়ণগঞ্জ", "Narayanganj", "نارائن گنج", 23.6238, 90.5000,
                        simpleBdThanas("nyg", listOf(
                            "নারায়ণগঞ্জ সদর / চাষাড়া" to "Narayanganj Sadar",
                            "ফতুল্লা" to "Fatullah",
                            "সিদ্ধিরগঞ্জ" to "Siddhirganj",
                            "বন্দর" to "Bandar",
                            "রূপগঞ্জ" to "Rupganj",
                            "সোনারগাঁও" to "Sonargaon",
                            "আড়াইহাজার" to "Araihazar"
                        ))),
                    LocationDistrict("narsingdi", "নরসিংদী", "Narsingdi", "نرسنگدی", 23.9322, 90.7151,
                        simpleBdThanas("nsd", listOf(
                            "নরসিংদী সদর" to "Narsingdi Sadar",
                            "পলাশ" to "Palash",
                            "শিবপুর" to "Shibpur",
                            "রায়পুরা" to "Raipura",
                            "মনোহরদী" to "Monohardi",
                            "বেলাবো" to "Belabo"
                        ))),
                    LocationDistrict("munshiganj", "মুন্সীগঞ্জ", "Munshiganj", "منشی گنج", 23.5422, 90.5305,
                        simpleBdThanas("mns", listOf(
                            "মুন্সীগঞ্জ সদর" to "Munshiganj Sadar",
                            "শ্রীনগর" to "Sreenagar",
                            "সিরাজদিখান" to "Sirajdikhan",
                            "লৌহজং" to "Lohajang",
                            "টঙ্গীবাড়ী" to "Tongibari",
                            "গজারিয়া" to "Gazaria"
                        ))),
                    LocationDistrict("manikganj", "মানিকগঞ্জ", "Manikganj", "مانک گنج", 23.8617, 90.0003,
                        simpleBdThanas("mnk", listOf(
                            "মানিকগঞ্জ সদর" to "Manikganj Sadar",
                            "সিঙ্গাইর" to "Singair",
                            "শিবালয়" to "Shivalaya",
                            "সাটুরিয়া" to "Saturia",
                            "ঘিওর" to "Ghior",
                            "হরিরামপুর" to "Harirampur",
                            "দৌলতপুর" to "Daulatpur"
                        ))),
                    LocationDistrict("tangail", "টাঙ্গাইল", "Tangail", "ٹانگائل", 24.2513, 89.9167,
                        simpleBdThanas("tgl", listOf(
                            "টাঙ্গাইল সদর" to "Tangail Sadar",
                            "মির্জাপুর" to "Mirzapur",
                            "কালিহাতী" to "Kalihati",
                            "মধুপুর" to "Madhupur",
                            "সখীপুর" to "Sakhipur",
                            "ঘাটাইল" to "Ghatail",
                            "নাগরপুর" to "Nagarpur",
                            "ভূঞাপুর" to "Bhuapur",
                            "গোপালপুর" to "Gopalpur",
                            "দেলদুয়ার" to "Delduar",
                            "বাসাইল" to "Basail",
                            "ধনবাড়ী" to "Dhanbari"
                        ))),
                    LocationDistrict("kishoreganj", "কিশোরগঞ্জ", "Kishoreganj", "کشور گنج", 24.4449, 90.7766,
                        simpleBdThanas("ksg", listOf(
                            "কিশোরগঞ্জ সদর" to "Kishoreganj Sadar",
                            "ভৈরব" to "Bhairab",
                            "বাজিতপুর" to "Bajitpur",
                            "কটিয়াদী" to "Katiadi",
                            "কুলিয়ারচর" to "Kuliarchar",
                            "পাকুন্দিয়া" to "Pakundia",
                            "হোসেনপুর" to "Hossainpur",
                            "করিমগঞ্জ" to "Karimganj",
                            "তাড়াইল" to "Tarail",
                            "ইটনা" to "Itna",
                            "মিঠামইন" to "Mithamain",
                            "অষ্টগ্রাম" to "Austagram",
                            "নিকলী" to "Nikli"
                        ))),
                    LocationDistrict("faridpur", "ফরিদপুর", "Faridpur", "فرید پور", 23.6071, 89.8429,
                        simpleBdThanas("frd", listOf(
                            "ফরিদপুর সদর" to "Faridpur Sadar",
                            "ভাঙ্গা" to "Bhanga",
                            "বোয়ালমারী" to "Boalmari",
                            "নগরকান্দা" to "Nagarkanda",
                            "সদরপুর" to "Sadarpur",
                            "মধুখালী" to "Madhukhali",
                            "আলফাডাঙ্গা" to "Alfadanga",
                            "সালথা" to "Saltha",
                            "চরভদ্রাসন" to "Charbhadrasan"
                        ))),
                    LocationDistrict("gopalganj", "গোপালগঞ্জ", "Gopalganj", "گوپال گنج", 23.0051, 89.8266,
                        simpleBdThanas("gpg", listOf(
                            "গোপালগঞ্জ সদর" to "Gopalganj Sadar",
                            "টুঙ্গিপাড়া" to "Tungipara",
                            "কোটালীপাড়া" to "Kotalipara",
                            "কাশিয়ানী" to "Kashiani",
                            "মুকসুদপুর" to "Muksudpur"
                        ))),
                    LocationDistrict("madaripur", "মাদারীপুর", "Madaripur", "مداری پور", 23.1641, 90.1897,
                        simpleBdThanas("mdp", listOf(
                            "মাদারীপুর সদর" to "Madaripur Sadar",
                            "শিবচর" to "Shibchar",
                            "কালকিনি" to "Kalkini",
                            "রাজৈর" to "Rajoir",
                            "ডাসার" to "Dasar"
                        ))),
                    LocationDistrict("rajbari", "রাজবাড়ী", "Rajbari", "راج باڑی", 23.7574, 89.6445,
                        simpleBdThanas("rjb", listOf(
                            "রাজবাড়ী সদর" to "Rajbari Sadar",
                            "পাংশা" to "Pangsha",
                            "গোয়ালন্দ" to "Goalanda",
                            "বালিয়াকান্দি" to "Baliakandi",
                            "কালুখালী" to "Kalukhali"
                        ))),
                    LocationDistrict("shariatpur", "শরীয়তপুর", "Shariatpur", "شریعت پور", 23.2423, 90.4348,
                        simpleBdThanas("srp", listOf(
                            "শরীয়তপুর সদর" to "Shariatpur Sadar",
                            "জাজিরা" to "Zajira",
                            "নড়িয়া" to "Naria",
                            "ভেদরগঞ্জ" to "Bhedarganj",
                            "ডামুড্যা" to "Damudya",
                            "গোসাইরহাট" to "Gosairhat"
                        )))
                )
            ),

            // 2. চট্টগ্রাম বিভাগ (11 districts)
            LocationDivision(
                id = "bd_chattogram",
                nameBn = "চট্টগ্রাম বিভাগ",
                nameEn = "Chattogram Division",
                nameUr = "چٹاگانگ ڈویژن",
                districts = listOf(
                    LocationDistrict(
                        id = "chattogram", nameBn = "চট্টগ্রাম", nameEn = "Chattogram", nameUr = "چٹاگانگ",
                        latitude = 22.3569, longitude = 91.7832,
                        thanas = listOf(
                            bdThana("ctg_kotwali", "কোতোয়ালী", "Kotwali", listOf(
                                Triple("আন্দরকিল্লা", "Andarkilla", "اندرقلعہ"),
                                Triple("নিউ মার্কেট", "New Market", "نیو مارکیٹ"),
                                Triple("চকবাজার", "Chawkbazar", "چوک بازار"),
                                Triple("কাজীর দেউরী", "Kazir Dewri", "قاضی دیوری"),
                                Triple("জামালখান", "Jamal Khan", "جمال خان")
                            )),
                            bdThana("ctg_panchlaish", "পাঁচলাইশ", "Panchlaish", listOf(
                                Triple("জিইসি মোড়", "GEC Circle", "جی ای سی"),
                                Triple("মুরাদপুর", "Muradpur", "مراد پور"),
                                Triple("নাসিরাবাদ", "Nasirabad", "نصیرآباد"),
                                Triple("ষোলশহর", "Sholoshahar", "سولہ شہر")
                            )),
                            bdThana("ctg_agrabad", "ডবলমুরিং / আগ্রাবাদ", "Agrabad / Double Mooring", listOf(
                                Triple("আগ্রাবাদ বাণিজ্যিক এলাকা", "Agrabad C/A", "آگرآباد"),
                                Triple("দেওয়ানহাট", "Dewanhat", "دیوان ہاٹ"),
                                Triple("চৌমুহনী", "Choumuhani", "چوموہنی")
                            )),
                            bdThana("ctg_halishahar", "হালিশহর", "Halishahar"),
                            bdThana("ctg_pahartali", "পাহাড়তলী", "Pahartali"),
                            bdThana("ctg_hathazari", "হাটহাজারী", "Hathazari"),
                            bdThana("ctg_patiya", "পটিয়া", "Patiya"),
                            bdThana("ctg_sitakunda", "সীতাকুণ্ড", "Sitakunda"),
                            bdThana("ctg_raozan", "রাউজান", "Raozan"),
                            bdThana("ctg_fatikchhari", "ফটিকছড়ি", "Fatikchhari"),
                            bdThana("ctg_mirsharai", "মিরসরাই", "Mirsharai"),
                            bdThana("ctg_anwara", "আনোয়ারা", "Anwara"),
                            bdThana("ctg_satkania", "সাতকানিয়া", "Satkania"),
                            bdThana("ctg_boalkhali", "বোয়ালখালী", "Boalkhali"),
                            bdThana("ctg_sandwip", "সন্দ্বীপ", "Sandwip")
                        )
                    ),
                    LocationDistrict("coxs_bazar", "কক্সবাজার", "Cox's Bazar", "کاکس بازار", 21.4272, 92.0058,
                        simpleBdThanas("cxb", listOf(
                            "কক্সবাজার সদর" to "Cox's Bazar Sadar",
                            "চকরিয়া" to "Chakaria",
                            "টেকনাফ" to "Teknaf",
                            "উখিয়া" to "Ukhia",
                            "রামু" to "Ramu",
                            "মহেশখালী" to "Maheshkhali",
                            "পেকুয়া" to "Pekua",
                            "কুতুবদিয়া" to "Kutubdia"
                        ))),
                    LocationDistrict("cumilla", "কুমিল্লা", "Cumilla", "کمیلہ", 23.4607, 91.1809,
                        simpleBdThanas("cml", listOf(
                            "কুমিল্লা আদর্শ সদর" to "Cumilla Sadar",
                            "দাউদকান্দি" to "Daudkandi",
                            "চৌদ্দগ্রাম" to "Chauddagram",
                            "লাকসাম" to "Laksam",
                            "বুড়িচং" to "Burichang",
                            "দেবিদ্বার" to "Debidwar",
                            "মুরাদনগর" to "Muradnagar",
                            "চান্দিনা" to "Chandina",
                            "হোমনা" to "Homna",
                            "বরুড়া" to "Barura",
                            "নাঙ্গলকোট" to "Nangalkot",
                            "ব্রাহ্মণপাড়া" to "Brahmanpara"
                        ))),
                    LocationDistrict("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "Brahmanbaria", "برہمن باڑیہ", 23.9571, 91.1119,
                        simpleBdThanas("bbr", listOf(
                            "ব্রাহ্মণবাড়িয়া সদর" to "Brahmanbaria Sadar",
                            "আশুগঞ্জ" to "Ashuganj",
                            "কসবা" to "Kasba",
                            "নবীনগর" to "Nabinagar",
                            "বাঞ্ছারামপুর" to "Bancharampur",
                            "সরাইল" to "Sarail",
                            "নাসিরনগর" to "Nasirnagar",
                            "আখাউড়া" to "Akhaura",
                            "বিজয়নগর" to "Bijoynagar"
                        ))),
                    LocationDistrict("chandpur", "চাঁদপুর", "Chandpur", "چاندپور", 23.2333, 90.6713,
                        simpleBdThanas("cdp", listOf(
                            "চাঁদপুর সদর" to "Chandpur Sadar",
                            "হাজীগঞ্জ" to "Hajiganj",
                            "মতলব উত্তর" to "Matlab North",
                            "মতলব দক্ষিণ" to "Matlab South",
                            "ফরিদগঞ্জ" to "Faridganj",
                            "কচুয়া" to "Kachua",
                            "শাহরাস্তি" to "Shahrasti",
                            "হাইমচর" to "Haimchar"
                        ))),
                    LocationDistrict("noakhali", "নোয়াখালী", "Noakhali", "نواکھالی", 22.8696, 91.0994,
                        simpleBdThanas("nkl", listOf(
                            "নোয়াখালী সদর / মাইজদী" to "Noakhali Sadar",
                            "বেগমগঞ্জ / চৌমুহনী" to "Begumganj",
                            "চাটখিল" to "Chatkhil",
                            "কোম্পানীগঞ্জ" to "Companiganj",
                            "সেনবাগ" to "Senbagh",
                            "সোনাইমুড়ী" to "Sonaimuri",
                            "সুবর্ণচর" to "Subarnachar",
                            "কবিরহাট" to "Kabirhat",
                            "হাতিয়া" to "Hatiya"
                        ))),
                    LocationDistrict("feni", "ফেনী", "Feni", "فینی", 23.0159, 91.3976,
                        simpleBdThanas("fni", listOf(
                            "ফেনী সদর" to "Feni Sadar",
                            "ছাগলনাইয়া" to "Chhagalnaiya",
                            "দাগনভূঞা" to "Daganbhuiyan",
                            "সোনাগাজী" to "Sonagazi",
                            "পরশুরাম" to "Parshuram",
                            "ফুলগাজী" to "Fulgazi"
                        ))),
                    LocationDistrict("lakshmipur", "লক্ষ্মীপুর", "Lakshmipur", "لکشمی پور", 22.9447, 90.8282,
                        simpleBdThanas("lkp", listOf(
                            "লক্ষ্মীপুর সদর" to "Lakshmipur Sadar",
                            "রায়পুর" to "Raipur",
                            "রামগঞ্জ" to "Ramganj",
                            "রামগতি" to "Ramgati",
                            "কমলনগর" to "Kamalnagar"
                        ))),
                    LocationDistrict("rangamati", "রাঙ্গামাটি", "Rangamati", "رانگاماتی", 22.7324, 92.2985,
                        simpleBdThanas("rgm", listOf(
                            "রাঙ্গামাটি সদর" to "Rangamati Sadar",
                            "কাপ্তাই" to "Kaptai",
                            "বাঘাইছড়ি" to "Baghaichhari",
                            "লংগদু" to "Langadu",
                            "কাউখালী" to "Kawkhali"
                        ))),
                    LocationDistrict("bandarban", "বান্দরবান", "Bandarban", "بندربان", 22.1953, 92.2184,
                        simpleBdThanas("bdb", listOf(
                            "বান্দরবান সদর" to "Bandarban Sadar",
                            "লামা" to "Lama",
                            "আলীকদম" to "Alikadam",
                            "নাইক্ষ্যংছড়ি" to "Naikhongchhari",
                            "রুমা" to "Ruma",
                            "থানচি" to "Thanchi"
                        ))),
                    LocationDistrict("khagrachhari", "খাগড়াছড়ি", "Khagrachhari", "کھاگڑاچڑی", 23.1193, 91.9847,
                        simpleBdThanas("kgr", listOf(
                            "খাগড়াছড়ি সদর" to "Khagrachhari Sadar",
                            "দীঘিনালা" to "Dighinala",
                            "মাটিরাঙ্গা" to "Matiranga",
                            "রামগড়" to "Ramgarh",
                            "পানছড়ি" to "Panchhari",
                            "মানিকছড়ি" to "Manikchhari"
                        )))
                )
            ),

            // 3. সিলেট বিভাগ (4 districts)
            LocationDivision(
                id = "bd_sylhet",
                nameBn = "সিলেট বিভাগ",
                nameEn = "Sylhet Division",
                nameUr = "سلہٹ ڈویژن",
                districts = listOf(
                    LocationDistrict("sylhet", "সিলেট", "Sylhet", "سلہٹ", 24.8949, 91.8687,
                        listOf(
                            bdThana("syl_kotwali", "কোতোয়ালী / সিলেট সদর", "Sylhet Sadar / Kotwali", listOf(
                                Triple("দরগাহ গেইট / হযরত শাহজালাল رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ", "Dargah Gate", "درگاہ گیٹ"),
                                Triple("জিন্দাবাজার", "Zindabazar", "زندہ بازار"),
                                Triple("আম্বরখানা", "Ambarkhana", "امبرخانہ"),
                                Triple("বন্দরবাজার", "Bandarbazar", "بندر بازار"),
                                Triple("উপশহর", "Uposhohor", "اپو شہر"),
                                Triple("শিবগঞ্জ", "Shibganj", "شب گنج")
                            )),
                            bdThana("syl_jalalabad", "জালালাবাদ", "Jalalabad"),
                            bdThana("syl_south_surma", "দক্ষিণ সুরমা", "Dakshin Surma"),
                            bdThana("syl_beanibazar", "বিয়ানীবাজার", "Beanibazar"),
                            bdThana("syl_golapganj", "গোলাপগঞ্জ", "Golapganj"),
                            bdThana("syl_bishwanath", "বিশ্বনাথ", "Bishwanath"),
                            bdThana("syl_zakiganj", "জকিগঞ্জ", "Zakiganj"),
                            bdThana("syl_kanaighat", "কানাইঘাট", "Kanaighat"),
                            bdThana("syl_gowainghat", "গোয়াইনঘাট", "Gowainghat"),
                            bdThana("syl_jaintiapur", "জৈন্তাপুর", "Jaintiapur"),
                            bdThana("syl_fenchuganj", "ফেঞ্চুগঞ্জ", "Fenchuganj"),
                            bdThana("syl_balaganj", "বালাগঞ্জ", "Balaganj"),
                            bdThana("syl_osmaninagar", "ওসমানীনগর", "Osmani Nagar")
                        )),
                    LocationDistrict("moulvibazar", "মৌলভীবাজার", "Moulvibazar", "مولوی بازار", 24.4829, 91.7774,
                        simpleBdThanas("mvb", listOf(
                            "মৌলভীবাজার সদর" to "Moulvibazar Sadar",
                            "শ্রীমঙ্গল" to "Sreemangal",
                            "কুলাউড়া" to "Kulaura",
                            "বড়লেখা" to "Barlekha",
                            "কমলগঞ্জ" to "Kamalganj",
                            "রাজনগর" to "Rajnagar",
                            "জুড়ী" to "Juri"
                        ))),
                    LocationDistrict("habiganj", "হবিগঞ্জ", "Habiganj", "حبیب گنج", 24.3749, 91.4155,
                        simpleBdThanas("hbg", listOf(
                            "হবিগঞ্জ সদর" to "Habiganj Sadar",
                            "নবীগঞ্জ" to "Nabiganj",
                            "বাহুবল" to "Bahubal",
                            "চুনারুঘাট" to "Chunarughat",
                            "মাধবপুর" to "Madhabpur",
                            "বানিয়াচং" to "Baniachong",
                            "লাখাই" to "Lakhai",
                            "আজমিরীগঞ্জ" to "Ajmiriganj",
                            "শায়েস্তাগঞ্জ" to "Shayestaganj"
                        ))),
                    LocationDistrict("sunamganj", "সুনামগঞ্জ", "Sunamganj", "سنام گنج", 25.0658, 91.3950,
                        simpleBdThanas("snm", listOf(
                            "সুনামগঞ্জ সদর" to "Sunamganj Sadar",
                            "ছাতক" to "Chhatak",
                            "জগন্নাথপুর" to "Jagannathpur",
                            "দিরাই" to "Derai",
                            "তাহিরপুর" to "Tahirpur",
                            "দোয়ারাবাজার" to "Dowarabazar",
                            "জামালগঞ্জ" to "Jamalganj",
                            "ধর্মপাশা" to "Dharmapasha",
                            "শাল্লা" to "Shalla",
                            "বিশ্বম্ভরপুর" to "Bishwamvarpur"
                        )))
                )
            ),

            // 4. রাজশাহী বিভাগ (8 districts)
            LocationDivision(
                id = "bd_rajshahi",
                nameBn = "রাজশাহী বিভাগ",
                nameEn = "Rajshahi Division",
                nameUr = "راجشاہی ڈویژن",
                districts = listOf(
                    LocationDistrict("rajshahi", "রাজশাহী", "Rajshahi", "راجشاہی", 24.3745, 88.6042,
                        listOf(
                            bdThana("raj_boalia", "বোয়ালিয়া / রাজশাহী সদর", "Boalia / Sadar", listOf(
                                Triple("সাহেব বাজার", "Shaheb Bazar", "صاحب بازار"),
                                Triple("লক্ষ্মীপুর", "Laxmipur", "لکشمی پور"),
                                Triple("উপশহর", "Uposhohor", "اپو شہر"),
                                Triple("তালাইমারী", "Talaimari", "تالائی ماری")
                            )),
                            bdThana("raj_motihar", "মতিহার", "Motihar"),
                            bdThana("raj_shahmakhdum", "শাহ মখদুম", "Shah Makhdum"),
                            bdThana("raj_paba", "পবা", "Paba"),
                            bdThana("raj_godagari", "গোদাগাড়ী", "Godagari"),
                            bdThana("raj_bagmara", "বাগমারা", "Bagmara"),
                            bdThana("raj_puthia", "পুঠিয়া", "Puthia"),
                            bdThana("raj_charghat", "চারঘাট", "Charghat"),
                            bdThana("raj_bagha", "বাঘা", "Bagha"),
                            bdThana("raj_tanore", "তানোর", "Tanore"),
                            bdThana("raj_durgapur", "দুর্গাপুর", "Durgapur"),
                            bdThana("raj_mohanpur", "মোহনপুর", "Mohanpur")
                        )),
                    LocationDistrict("bogura", "বগুড়া", "Bogura", "بوگورہ", 24.8465, 89.3773,
                        simpleBdThanas("bgr", listOf(
                            "বগুড়া সদর / সাতমাথা" to "Bogura Sadar",
                            "শেরপুর" to "Sherpur",
                            "শাজাহানপুর" to "Shajahanpur",
                            "শিবগঞ্জ" to "Shibganj",
                            "কাহালু" to "Kahaloo",
                            "ধুনট" to "Dhunat",
                            "গাবতলী" to "Gabtali",
                            "আদমদীঘি" to "Adamdighi",
                            "দুপচাঁচিয়া" to "Dupchanchia",
                            "নন্দীগ্রাম" to "Nandigram",
                            "সোনাতলা" to "Sonatola",
                            "সারিয়াকান্দি" to "Sariakandi"
                        ))),
                    LocationDistrict("pabna", "পাবনা", "Pabna", "پبنہ", 24.0064, 89.2372,
                        simpleBdThanas("pbn", listOf(
                            "পাবনা সদর" to "Pabna Sadar",
                            "ঈশ্বরদী" to "Ishwardi",
                            "সাঁথিয়া" to "Santhia",
                            "বেড়া" to "Bera",
                            "সুজানগর" to "Sujanagar",
                            "চাটমোহর" to "Chatmohar",
                            "ভাঙ্গুড়া" to "Bhangura",
                            "ফরিদপুর" to "Faridpur",
                            "আটঘরিয়া" to "Atgharia"
                        ))),
                    LocationDistrict("sirajganj", "সিরাজগঞ্জ", "Sirajganj", "سراج گنج", 24.4534, 89.7007,
                        simpleBdThanas("sjg", listOf(
                            "সিরাজগঞ্জ সদর" to "Sirajganj Sadar",
                            "শাহজাদপুর" to "Shahjadpur",
                            "উল্লাপাড়া" to "Ullahpara",
                            "বেলকুচি" to "Belkuchi",
                            "কামারখন্দ" to "Kamarkhanda",
                            "রায়গঞ্জ" to "Raiganj",
                            "কাজীপুর" to "Kazipur",
                            "তাড়াশ" to "Tarash",
                            "চৌহালী" to "Chauhali"
                        ))),
                    LocationDistrict("natore", "নাটোর", "Natore", "ناٹور", 24.4206, 89.0003,
                        simpleBdThanas("ntr", listOf(
                            "নাটোর সদর" to "Natore Sadar",
                            "সিংড়া" to "Singra",
                            "লালপুর" to "Lalpur",
                            "বড়াইগ্রাম" to "Baraigram",
                            "গুরুদাসপুর" to "Gurudaspur",
                            "বাগাতিপাড়া" to "Bagatipara",
                            "নলডাঙ্গা" to "Naldanga"
                        ))),
                    LocationDistrict("naogaon", "নওগাঁ", "Naogaon", "ناؤگاؤں", 24.7936, 88.9318,
                        simpleBdThanas("ngn", listOf(
                            "নওগাঁ সদর" to "Naogaon Sadar",
                            "মহাদেবপুর" to "Mohadevpur",
                            "পত্নীতলা" to "Patnitala",
                            "মান্দা" to "Manda",
                            "বদলগাছী" to "Badalgachhi",
                            "আত্রাই" to "Atrai",
                            "রাণীনগর" to "Raninagar",
                            "ধামইরহাট" to "Dhamoirhat",
                            "সাপাহার" to "Sapahar",
                            "নিয়ামতপুর" to "Niamatpur",
                            "পোরশা" to "Porsha"
                        ))),
                    LocationDistrict("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "Chapainawabganj", "چانپائی نواب گنج", 24.5965, 88.2775,
                        simpleBdThanas("cng", listOf(
                            "চাঁপাইনবাবগঞ্জ সদর" to "Chapainawabganj Sadar",
                            "শিবগঞ্জ" to "Shibganj",
                            "গোমস্তাপুর" to "Gomastapur",
                            "নাচোল" to "Nachole",
                            "ভোলাহাট" to "Bholahat"
                        ))),
                    LocationDistrict("joypurhat", "জয়পুরহাট", "Joypurhat", "جے پور ہاٹ", 25.0968, 89.0227,
                        simpleBdThanas("jph", listOf(
                            "জয়পুরহাট সদর" to "Joypurhat Sadar",
                            "পাঁচবিবি" to "Panchbibi",
                            "আক্কেলপুর" to "Akkelpur",
                            "কালাই" to "Kalai",
                            "ক্ষেতলাল" to "Khetlal"
                        )))
                )
            ),

            // 5. খুলনা বিভাগ (10 districts)
            LocationDivision(
                id = "bd_khulna",
                nameBn = "খুলনা বিভাগ",
                nameEn = "Khulna Division",
                nameUr = "کھلنا ڈویژن",
                districts = listOf(
                    LocationDistrict("khulna", "খুলনা", "Khulna", "کھلنا", 22.8456, 89.5403,
                        listOf(
                            bdThana("khl_sadar", "খুলনা সদর", "Khulna Sadar", listOf(
                                Triple("শিববাড়ী মোড়", "Shibbari Mor", "شب باڑی"),
                                Triple("ডাকবাংলা মোড়", "Dakbangla Mor", "ڈاک بنگلہ"),
                                Triple("ময়লাপোতা", "Moylapota", "میلاپوتا"),
                                Triple("সোনাডাঙ্গা", "Sonadanga", "سونادانگا")
                            )),
                            bdThana("khl_khalishpur", "খালিশপুর", "Khalishpur"),
                            bdThana("khl_daulatpur", "দৌলতপুর", "Daulatpur"),
                            bdThana("khl_dumuria", "ডুমুরিয়া", "Dumuria"),
                            bdThana("khl_phultala", "ফুলতলা", "Phultala"),
                            bdThana("khl_rupsha", "রূপসা", "Rupsha"),
                            bdThana("khl_paikgachha", "পাইকগাছা", "Paikgachha"),
                            bdThana("khl_koyra", "কয়রা", "Koyra"),
                            bdThana("khl_batiaghata", "বটিয়াঘাটা", "Batiaghata")
                        )),
                    LocationDistrict("jashore", "যশোর", "Jashore", "جیسور", 23.1664, 89.2081,
                        simpleBdThanas("jsr", listOf(
                            "যশোর সদর" to "Jashore Sadar",
                            "বেনাপোল / শার্শা" to "Sharsha / Benapole",
                            "ঝিকরগাছা" to "Jhikargachha",
                            "মনিরামপুর" to "Manirampur",
                            "কেশবপুর" to "Keshabpur",
                            "অভয়নগর / নওয়াপাড়া" to "Abhaynagar",
                            "চৌগাছা" to "Chaugachha",
                            "বাঘারপাড়া" to "Bagherpara"
                        ))),
                    LocationDistrict("satkhira", "সাতক্ষীরা", "Satkhira", "ساتکھیرا", 22.7185, 89.0705,
                        simpleBdThanas("stk", listOf(
                            "সাতক্ষীরা সদর" to "Satkhira Sadar",
                            "কলারোয়া" to "Kalaroa",
                            "তালা" to "Tala",
                            "কালীগঞ্জ" to "Kaliganj",
                            "শ্যামনগর" to "Shyamnagar",
                            "আশাশুনি" to "Assasuni",
                            "দেবহাটা" to "Debhata"
                        ))),
                    LocationDistrict("bagerhat", "বাগেরহাট", "Bagerhat", "باگرہاٹ", 22.6516, 89.7859,
                        simpleBdThanas("bgh", listOf(
                            "বাগেরহাট সদর" to "Bagerhat Sadar",
                            "মোংলা" to "Mongla",
                            "মোড়েলগঞ্জ" to "Morrelganj",
                            "ফকিরহাট" to "Fakirhat",
                            "মোল্লাহাট" to "Mollahat",
                            "রামপাল" to "Rampal",
                            "শরণখোলা" to "Sarankhola",
                            "চিতলমারী" to "Chitalmari",
                            "কচুয়া" to "Kachua"
                        ))),
                    LocationDistrict("kushtia", "কুষ্টিয়া", "Kushtia", "کشتیا", 23.9013, 89.1205,
                        simpleBdThanas("kst", listOf(
                            "কুষ্টিয়া সদর" to "Kushtia Sadar",
                            "কুমারখালী" to "Kumarkhali",
                            "ভেড়ামারা" to "Bheramara",
                            "দৌলতপুর" to "Daulatpur",
                            "মিরপুর" to "Mirpur",
                            "খোকসা" to "Khoksa"
                        ))),
                    LocationDistrict("chuadanga", "চুয়াডাঙ্গা", "Chuadanga", "چوادانگا", 23.6402, 88.8418,
                        simpleBdThanas("cdg", listOf(
                            "চুয়াডাঙ্গা সদর" to "Chuadanga Sadar",
                            "আলমডাঙ্গা" to "Alamdanga",
                            "দামুড়হুদা" to "Damurhuda",
                            "জীবননগর" to "Jibannagar"
                        ))),
                    LocationDistrict("jhenaidah", "ঝিনাইদহ", "Jhenaidah", "جھینائدہ", 23.5448, 89.1539,
                        simpleBdThanas("jnd", listOf(
                            "ঝিনাইদহ সদর" to "Jhenaidah Sadar",
                            "কালীগঞ্জ" to "Kaliganj",
                            "শৈলকুপা" to "Shailkupa",
                            "কোটচাঁদপুর" to "Kotchandpur",
                            "মহেশপুর" to "Maheshpur",
                            "হরিণাকুণ্ডু" to "Harinakunda"
                        ))),
                    LocationDistrict("magura", "মাগুরা", "Magura", "ماگورا", 23.4873, 89.4199,
                        simpleBdThanas("mgr", listOf(
                            "মাগুরা সদর" to "Magura Sadar",
                            "শ্রীপুর" to "Sreepur",
                            "মহম্মদপুর" to "Mohammadpur",
                            "শালিখা" to "Shalikha"
                        ))),
                    LocationDistrict("meherpur", "মেহেরপুর", "Meherpur", "مہر پور", 23.7622, 88.6318,
                        simpleBdThanas("mhp", listOf(
                            "মেহেরপুর সদর" to "Meherpur Sadar",
                            "গাংনী" to "Gangni",
                            "মুজিবনগর" to "Mujibnagar"
                        ))),
                    LocationDistrict("narail", "নড়াইল", "Narail", "نڑائل", 23.1725, 89.5127,
                        simpleBdThanas("nrl", listOf(
                            "নড়াইল সদর" to "Narail Sadar",
                            "লোহাগড়া" to "Lohagara",
                            "কালিয়া" to "Kalia"
                        )))
                )
            ),

            // 6. বরিশাল বিভাগ (6 districts)
            LocationDivision(
                id = "bd_barishal",
                nameBn = "বরিশাল বিভাগ",
                nameEn = "Barishal Division",
                nameUr = "باریشال ڈویژن",
                districts = listOf(
                    LocationDistrict("barishal", "বরিশাল", "Barishal", "باریشال", 22.7010, 90.3535,
                        simpleBdThanas("bsl", listOf(
                            "বরিশাল সদর / কোতোয়ালী" to "Barishal Sadar",
                            "বাকেরগঞ্জ" to "Bakerganj",
                            "গৌরনদী" to "Gaurnadi",
                            "উজিরপুর" to "Wazirpur",
                            "বানারীপাড়া" to "Banaripara",
                            "বাবুগঞ্জ" to "Babuganj",
                            "মেহেন্দীগঞ্জ" to "Mehendiganj",
                            "মুলাদী" to "Muladi",
                            "হিজলা" to "Hizla",
                            "আগৈলঝাড়া" to "Agailjhara"
                        ))),
                    LocationDistrict("bhola", "ভোলা", "Bhola", "بھولا", 22.6859, 90.6482,
                        simpleBdThanas("bhl", listOf(
                            "ভোলা সদর" to "Bhola Sadar",
                            "চরফ্যাশন" to "Char Fasson",
                            "লালমোহন" to "Lalmohan",
                            "বোরহানউদ্দিন" to "Burhanuddin",
                            "দৌলতখান" to "Daulatkhan",
                            "তজুমদ্দিন" to "Tazumuddin",
                            "মনপুরা" to "Manpura"
                        ))),
                    LocationDistrict("patuakhali", "পটুয়াখালী", "Patuakhali", "پٹواکھالی", 22.3596, 90.3299,
                        simpleBdThanas("ptk", listOf(
                            "পটুয়াখালী সদর" to "Patuakhali Sadar",
                            "কলাপাড়া / কুয়াকাটা" to "Kalapara",
                            "বাউফল" to "Bauphal",
                            "গলাচিপা" to "Galachipa",
                            "দশমিনা" to "Dashmina",
                            "মির্জাগঞ্জ" to "Mirzaganj",
                            "দুমকী" to "Dumki",
                            "রাঙ্গাবালী" to "Rangabali"
                        ))),
                    LocationDistrict("pirojpur", "পিরোজপুর", "Pirojpur", "پیروز پور", 22.5841, 89.9720,
                        simpleBdThanas("pjp", listOf(
                            "পিরোজপুর সদর" to "Pirojpur Sadar",
                            "মঠবাড়িয়া" to "Mathbaria",
                            "ভান্ডারিয়া" to "Bhandaria",
                            "নেছারাবাদ / স্বরূপকাঠী" to "Nesarabad",
                            "কাউখালী" to "Kawkhali",
                            "নাজিরপুর" to "Nazirpur",
                            "ইন্দুরকানী" to "Indurkani"
                        ))),
                    LocationDistrict("jhalokati", "ঝালকাঠি", "Jhalokati", "جھالوکاٹی", 22.6406, 90.1987,
                        simpleBdThanas("jlk", listOf(
                            "ঝালকাঠি সদর" to "Jhalokati Sadar",
                            "নলছিটি" to "Nalchity",
                            "রাজাপুর" to "Rajapur",
                            "কাঁঠালিয়া" to "Kathalia"
                        ))),
                    LocationDistrict("barguna", "বরগুনা", "Barguna", "برگونا", 22.1592, 90.1256,
                        simpleBdThanas("brg", listOf(
                            "বরগুনা সদর" to "Barguna Sadar",
                            "আমতলী" to "Amtali",
                            "পাথরঘাটা" to "Patharghata",
                            "বেতাগী" to "Betagi",
                            "বামনা" to "Bamna",
                            "তালতলী" to "Taltali"
                        )))
                )
            ),

            // 7. রংপুর বিভাগ (8 districts)
            LocationDivision(
                id = "bd_rangpur",
                nameBn = "রংপুর বিভাগ",
                nameEn = "Rangpur Division",
                nameUr = "رنگپور ڈویژن",
                districts = listOf(
                    LocationDistrict("rangpur", "রংপুর", "Rangpur", "رنگپور", 25.7439, 89.2752,
                        simpleBdThanas("rgp", listOf(
                            "রংপুর সদর / জাহাজ কোম্পানি" to "Rangpur Sadar",
                            "মিঠাপুকুর" to "Mithapukur",
                            "পীরগঞ্জ" to "Pirganj",
                            "বদরগঞ্জ" to "Badarganj",
                            "কাউনিয়া" to "Kaunia",
                            "গঙ্গাচড়া" to "Gangachhara",
                            "পীরগাছা" to "Pirgachha",
                            "তারাগঞ্জ" to "Taraganj"
                        ))),
                    LocationDistrict("dinajpur", "দিনাজপুর", "Dinajpur", "دیناج پور", 25.6279, 88.6332,
                        simpleBdThanas("dnp", listOf(
                            "দিনাজপুর সদর" to "Dinajpur Sadar",
                            "পার্বতীপুর" to "Parbatipur",
                            "বীরগঞ্জ" to "Birganj",
                            "ফুলবাড়ী" to "Phulbari",
                            "বিরামপুর" to "Birampur",
                            "নবাবগঞ্জ" to "Nawabganj",
                            "চিরিরবন্দর" to "Chirirbandar",
                            "বোচাগঞ্জ" to "Bochaganj",
                            "কাহারোল" to "Kaharole",
                            "বিরল" to "Birol",
                            "হাকিমপুর / হিলি" to "Hakimpur",
                            "ঘোড়াঘাট" to "Ghoraghat",
                            "খানসামা" to "Khansama"
                        ))),
                    LocationDistrict("kurigram", "কুড়িগ্রাম", "Kurigram", "کڑی گرام", 25.8054, 89.6362,
                        simpleBdThanas("krg", listOf(
                            "কুড়িগ্রাম সদর" to "Kurigram Sadar",
                            "উলিপুর" to "Ulipur",
                            "নাগেশ্বরী" to "Nageshwari",
                            "ভুরুঙ্গামারী" to "Bhurungamari",
                            "রাজারহাট" to "Rajarhat",
                            "চিলমারী" to "Chilmari",
                            "ফুলবাড়ী" to "Phulbari",
                            "রৌমারী" to "Raomari",
                            "চর রাজিবপুর" to "Char Rajibpur"
                        ))),
                    LocationDistrict("gaibandha", "গাইবান্ধা", "Gaibandha", "گائی بندھا", 25.3288, 89.5281,
                        simpleBdThanas("gbd", listOf(
                            "গাইবান্ধা সদর" to "Gaibandha Sadar",
                            "গোবিন্দগঞ্জ" to "Gobindaganj",
                            "সুন্দরগঞ্জ" to "Sundarganj",
                            "পলাশবাড়ী" to "Palashbari",
                            "সাদুল্লাপুর" to "Sadullapur",
                            "সাঘাটা" to "Saghata",
                            "ফুলছড়ি" to "Phulchhari"
                        ))),
                    LocationDistrict("nilphamari", "নীলফামারী", "Nilphamari", "نیل فاماری", 25.9318, 88.8560,
                        simpleBdThanas("nlp", listOf(
                            "নীলফামারী সদর" to "Nilphamari Sadar",
                            "সৈয়দপুর" to "Saidpur",
                            "ডোমার" to "Domar",
                            "ডিমলা" to "Dimla",
                            "জলঢাকা" to "Jaldhaka",
                            "কিশোরগঞ্জ" to "Kishoreganj"
                        ))),
                    LocationDistrict("lalmonirhat", "লালমনিরহাট", "Lalmonirhat", "لال منیر ہاٹ", 25.9165, 89.4532,
                        simpleBdThanas("lmh", listOf(
                            "লালমনিরহাট সদর" to "Lalmonirhat Sadar",
                            "হাতীবান্ধা" to "Hatibandha",
                            "কালীগঞ্জ" to "Kaliganj",
                            "পাটগ্রাম" to "Patgram",
                            "আদিতমারী" to "Aditmari"
                        ))),
                    LocationDistrict("thakurgaon", "ঠাকুরগাঁও", "Thakurgaon", "ٹھاکر گاؤں", 26.0337, 88.4617,
                        simpleBdThanas("tkg", listOf(
                            "ঠাকুরগাঁও সদর" to "Thakurgaon Sadar",
                            "পীরগঞ্জ" to "Pirganj",
                            "রাণীশংকৈল" to "Ranisankail",
                            "বালিয়াডাঙ্গী" to "Baliadangi",
                            "হরিপুর" to "Haripur"
                        ))),
                    LocationDistrict("panchagarh", "পঞ্চগড়", "Panchagarh", "پنچ گڑھ", 26.3411, 88.5542,
                        simpleBdThanas("pcg", listOf(
                            "পঞ্চগড় সদর" to "Panchagarh Sadar",
                            "তেঁতুলিয়া" to "Tetulia",
                            "বোদা" to "Boda",
                            "দেবীগঞ্জ" to "Debiganj",
                            "আটোয়ারী" to "Atwari"
                        )))
                )
            ),

            // 8. ময়মনসিংহ বিভাগ (4 districts)
            LocationDivision(
                id = "bd_mymensingh",
                nameBn = "ময়মনসিংহ বিভাগ",
                nameEn = "Mymensingh Division",
                nameUr = "میمن سنگھ ڈویژن",
                districts = listOf(
                    LocationDistrict("mymensingh", "ময়মনসিংহ", "Mymensingh", "میمن سنگھ", 24.7471, 90.4203,
                        simpleBdThanas("mym", listOf(
                            "ময়মনসিংহ সদর / কোতোয়ালী" to "Mymensingh Sadar",
                            "ভালুকা" to "Bhaluka",
                            "ত্রিশাল" to "Trishal",
                            "মুক্তাগাছা" to "Muktagachha",
                            "গফরগাঁও" to "Gaffargaon",
                            "ফুলবাড়িয়া" to "Fulbaria",
                            "ঈশ্বরগঞ্জ" to "Ishwarganj",
                            "নান্দাইল" to "Nandail",
                            "গৌরীপুর" to "Gauripur",
                            "ফুলপুর" to "Phulpur",
                            "হালুয়াঘাট" to "Haluaghat",
                            "ধোবাউড়া" to "Dhobaura",
                            "তারাকান্দা" to "Tarakanda"
                        ))),
                    LocationDistrict("jamalpur", "জামালপুর", "Jamalpur", "جمال پور", 24.9375, 89.9378,
                        simpleBdThanas("jmp", listOf(
                            "জামালপুর সদর" to "Jamalpur Sadar",
                            "সরিষাবাড়ী" to "Sarishabari",
                            "মেলান্দহ" to "Melandaha",
                            "ইসলামপুর" to "Islampur",
                            "দেওয়ানগঞ্জ" to "Dewanganj",
                            "মাদারগঞ্জ" to "Madarganj",
                            "বকশীগঞ্জ" to "Baksiganj"
                        ))),
                    LocationDistrict("netrokona", "নেত্রকোণা", "Netrokona", "نیتروکونا", 24.8709, 90.7279,
                        simpleBdThanas("ntk", listOf(
                            "নেত্রকোণা সদর" to "Netrokona Sadar",
                            "কেন্দুয়া" to "Kendua",
                            "দুর্গাপুর" to "Durgapur",
                            "কলমাকান্দা" to "Kalmakanda",
                            "মোহনগঞ্জ" to "Mohanganj",
                            "পূর্বধলা" to "Purbadhala",
                            "বারহাট্টা" to "Barhatta",
                            "আটপাড়া" to "Atpara",
                            "মদন" to "Madan",
                            "খালিয়াজুরী" to "Khaliajuri"
                        ))),
                    LocationDistrict("sherpur", "শেরপুর", "Sherpur", "شیرپور", 25.0205, 90.0153,
                        simpleBdThanas("shp", listOf(
                            "শেরপুর সদর" to "Sherpur Sadar",
                            "নালিতাবাড়ী" to "Nalitabari",
                            "নকলা" to "Nakla",
                            "ঝিনাইগাতী" to "Jhenaigati",
                            "শ্রীবরদী" to "Sreebardi"
                        )))
                )
            )
        )
    )

    private fun buildIndia(): LocationCountry = LocationCountry(
        id = "in",
        nameBn = "ভারত",
        nameEn = "India",
        nameUr = "بھارت",
        divisions = listOf(
            LocationDivision("in_wb", "পশ্চিমবঙ্গ", "West Bengal", "مغربی بنگال", listOf(
                LocationDistrict("kolkata", "কলকাতা", "Kolkata", "کولکاتا", 22.5726, 88.3639, listOf(
                    worldThana("kol_park", "পার্ক সার্কাস / বেনিয়াপুকুর", "Park Circus", "پارک سرکس", listOf(
                        Triple("পার্ক সার্কাস", "Park Circus", "پارک سرکس"),
                        Triple("জাকারিয়া স্ট্রিট / নাখোদা মসজিদ", "Zakaria St / Nakhoda", "ذکریا اسٹریٹ"),
                        Triple("খিদিরপুর", "Kidderpore", "خضرپور"),
                        Triple("মেটিয়াবুরুজ", "Metiabruz", "مٹیا برج")
                    )),
                    worldThana("kol_howrah", "হাওড়া", "Howrah", "ہاوڑہ"),
                    worldThana("kol_barasat", "বারাসাত", "Barasat", "باراسات")
                )),
                LocationDistrict("murshidabad", "মুর্শিদাবাদ", "Murshidabad", "مرشد آباد", 24.1759, 88.2802, listOf(
                    worldThana("msb_berhampore", "বহরমপুর", "Berhampore", "بہرام پور"),
                    worldThana("msb_lalbagh", "লালবাগ", "Lalbagh", "لال باغ"),
                    worldThana("msb_jangipur", "জঙ্গিপুর", "Jangipur", "جنگی پور"),
                    worldThana("msb_domkal", "ডোমকল", "Domkal", "ڈومکل")
                )),
                LocationDistrict("malda", "মালদা", "Malda", "مالدہ", 25.0108, 88.1411, listOf(
                    worldThana("mld_engbazar", "ইংলিশ বাজার", "English Bazar", "انگلش بازار"),
                    worldThana("mld_kaliachak", "কালিয়াচক", "Kaliachak", "کالیا چک"),
                    worldThana("mld_chanchal", "চাঁচল", "Chanchal", "چانچل")
                ))
            )),
            LocationDivision("in_up", "উত্তর প্রদেশ", "Uttar Pradesh", "اتر پردیش", listOf(
                LocationDistrict("bareilly", "বেরেলী শরীফ", "Bareilly Sharif", "بریلی شریف", 28.3670, 79.4304, listOf(
                    worldThana("bly_sadar", "বেরেলী সদর", "Bareilly Sadar", "بریلی صدر", listOf(
                        Triple("সওদাগরান / দরগাহে আলা হযরত", "Saudagaran / Dargah Ala Hazrat", "سوداگران / درگاہ اعلیٰ حضرت"),
                        Triple("কুতুবখানা", "Qutubkhana", "قطب خانہ"),
                        Triple("সিভিল লাইন্স", "Civil Lines", "سول لائنز")
                    ))
                )),
                LocationDistrict("lucknow", "লখনউ", "Lucknow", "لکھنؤ", 26.8467, 80.9462, listOf(
                    worldThana("lko_central", "লখনউ সদর", "Lucknow Central", "لکھنؤ صدر")
                ))
            )),
            LocationDivision("in_rj", "রাজস্থান", "Rajasthan", "راجستھان", listOf(
                LocationDistrict("ajmer", "আজমীর শরীফ", "Ajmer Sharif", "اجمیر شریف", 26.4499, 74.6399, listOf(
                    worldThana("ajm_dargah", "দরগাহ বাজার", "Dargah Bazar", "درگاہ بازار", listOf(
                        Triple("দরগাহ খাজা গরীবে নেওয়াজ رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ", "Dargah Sharif Area", "درگاہ شریف"),
                        Triple("আজমীর সেন্ট্রাল", "Ajmer Central", "اجمیر سینٹرل")
                    ))
                ))
            )),
            LocationDivision("in_dl", "দিল্লি", "Delhi", "دہلی", listOf(
                LocationDistrict("delhi", "নয়া দিল্লি", "New Delhi", "نئی دہلی", 28.6139, 77.2090, listOf(
                    worldThana("dl_old", "পুরান দিল্লি / জামে মসজিদ", "Old Delhi / Jama Masjid", "پرانی دہلی"),
                    worldThana("dl_nizamuddin", "নিযামুদ্দীন", "Nizamuddin", "نظام الدین"),
                    worldThana("dl_okhla", "ওখলা / জামিয়া নগর", "Okhla / Jamia Nagar", "اوکھلا")
                ))
            )),
            LocationDivision("in_mh", "মহারাষ্ট্র", "Maharashtra", "مہاراشٹر", listOf(
                LocationDistrict("mumbai", "মুম্বাই", "Mumbai", "ممبئی", 19.0760, 72.8777, listOf(
                    worldThana("mum_south", "দক্ষিণ মুম্বাই / হাজী আলী", "South Mumbai", "جنوبی ممبئی"),
                    worldThana("mum_bandra", "বান্দ্রা / কুরলা", "Bandra / Kurla", "باندرہ / کرلا")
                ))
            )),
            LocationDivision("in_ts", "তেলেঙ্গানা", "Telangana", "تلنگانہ", listOf(
                LocationDistrict("hyderabad_in", "হায়দরাবাদ", "Hyderabad", "حیدرآباد", 17.3850, 78.4867, listOf(
                    worldThana("hyd_charminar", "চারমিনার / পুরান শহর", "Charminar / Old City", "چارمینار"),
                    worldThana("hyd_sec", "সেকেন্দ্রাবাদ", "Secunderabad", "سکندرآباد")
                ))
            )),
            LocationDivision("in_as", "আসাম", "Assam", "آسام", listOf(
                LocationDistrict("guwahati", "গুয়াহাটি", "Guwahati", "گوہاٹی", 26.1445, 91.7362, listOf(
                    worldThana("ghy_sadar", "গুয়াহাটি সদর", "Guwahati Central", "گوہاٹی صدر"),
                    worldThana("ghy_silchar", "শিলচর / কাছাড়", "Silchar", "سلچر")
                ))
            ))
        )
    )

    private fun buildPakistan(): LocationCountry = LocationCountry(
        id = "pk",
        nameBn = "পাকিস্তান",
        nameEn = "Pakistan",
        nameUr = "پاکستان",
        divisions = listOf(
            LocationDivision("pk_sd", "সিন্ধু", "Sindh", "سندھ", listOf(
                LocationDistrict("karachi", "করাচি", "Karachi", "کراچی", 24.8607, 67.0011, listOf(
                    worldThana("khi_gulshan", "গুলশান-এ-ইকবাল", "Gulshan-e-Iqbal", "گلشنِ اقبال"),
                    worldThana("khi_saddar", "সদর / ফয়যানে মদীনা", "Saddar / Faizan-e-Madina", "صدر / فیضانِ مدینہ"),
                    worldThana("khi_nazimabad", "নাযিমাবাদ", "Nazimabad", "ناظم آباد"),
                    worldThana("khi_korangi", "কোরাঙ্গী", "Korangi", "کورنگی")
                ))
            )),
            LocationDivision("pk_pb", "পাঞ্জাব", "Punjab", "پنجاب", listOf(
                LocationDistrict("lahore", "লাহোর", "Lahore", "لاہور", 31.5204, 74.3587, listOf(
                    worldThana("lhr_data", "দাতা দরবার / ওয়াল্ড সিটি", "Data Darbar / Old City", "داتا دربار"),
                    worldThana("lhr_model", "মডেল টাউন", "Model Town", "ماڈل ٹاؤن"),
                    worldThana("lhr_gulberg", "গুলবার্গ", "Gulberg", "گلبرگ")
                )),
                LocationDistrict("multan", "মুলতান", "Multan", "ملتان", 30.1575, 71.5249, listOf(
                    worldThana("mlt_sadar", "মুলতান সদর", "Multan Sadar", "ملتان صدر")
                ))
            )),
            LocationDivision("pk_isb", "ইসলামাবাদ", "Islamabad", "اسلام آباد", listOf(
                LocationDistrict("islamabad", "ইসলামাবাদ", "Islamabad", "اسلام آباد", 33.6844, 73.0479, listOf(
                    worldThana("isb_f6", "ফয়সাল মসজিদ / সেক্টর F-6/7/8", "Sector F-6/7/8", "فیصل مسجد / سیکٹر ایف"),
                    worldThana("isb_g", "সেক্টর G-9/10/11", "Sector G-9/10/11", "سیکٹر جی")
                ))
            ))
        )
    )

    private fun buildSaudiArabia(): LocationCountry = LocationCountry(
        id = "sa",
        nameBn = "সৌদি আরব",
        nameEn = "Saudi Arabia",
        nameUr = "سعودی عرب",
        divisions = listOf(
            LocationDivision("sa_makkah", "মক্কা প্রদেশ", "Makkah Province", "صوبہ مکہ", listOf(
                LocationDistrict("makkah", "মক্কা মুকাররমা", "Makkah", "مکہ مکرمہ", 21.4225, 39.8262, listOf(
                    worldThana("mk_haram", "মসজিদুল হারাম / আজইয়াদ", "Al-Haram / Ajyad", "مسجد الحرام / اجیاد", listOf(
                        Triple("মসজিদুল হারাম এলাকা", "Al-Haram Area", "مسجد الحرام"),
                        Triple("আজইয়াদ", "Ajyad", "اجیاد"),
                        Triple("আযীযিয়াহ", "Al-Aziziyah", "العزیزیہ"),
                        Triple("মিসফালাহ", "Misfalah", "مسفلہ")
                    ))
                )),
                LocationDistrict("jeddah", "জেদ্দা", "Jeddah", "جدہ", 21.4858, 39.1925, listOf(
                    worldThana("jed_balad", "আল বালাদ", "Al-Balad", "البلد"),
                    worldThana("jed_aziziyah", "আল আযীযিয়াহ", "Al-Aziziyah", "العزیزیہ")
                ))
            )),
            LocationDivision("sa_madinah", "মদীনা প্রদেশ", "Madinah Province", "صوبہ مدینہ", listOf(
                LocationDistrict("madinah", "মদীনা মুনাওয়ারা", "Madinah", "مدینہ منورہ", 24.4672, 39.6112, listOf(
                    worldThana("md_haram", "মসজিদে নববী / মারকাযিয়াহ", "Al-Masjid an-Nabawi", "مسجدِ نبوی", listOf(
                        Triple("মসজিদে নববী / মারকাযিয়াহ", "Central Haram Area", "مرکزیہ"),
                        Triple("কুবা এলাকা", "Quba Area", "قبا"),
                        Triple("আওয়ালী", "Al-Awali", "العوالی")
                    ))
                ))
            )),
            LocationDivision("sa_riyadh", "রিয়াদ প্রদেশ", "Riyadh Province", "صوبہ ریاض", listOf(
                LocationDistrict("riyadh", "রিয়াদ", "Riyadh", "ریاض", 24.7136, 46.6753, listOf(
                    worldThana("ryd_batha", "আল বাথা", "Al-Batha", "البطحاء"),
                    worldThana("ryd_olaya", "আল উলাইয়া", "Al-Olaya", "العلیا")
                ))
            ))
        )
    )

    private fun buildUae(): LocationCountry = LocationCountry(
        id = "ae",
        nameBn = "সংযুক্ত আরব আমিরাত",
        nameEn = "UAE",
        nameUr = "متحدہ عرب امارات",
        divisions = listOf(
            LocationDivision("ae_dxb", "দুবাই", "Dubai", "دبئی", listOf(
                LocationDistrict("dubai", "দুবাই", "Dubai", "دبئی", 25.2048, 55.2708, listOf(
                    worldThana("dxb_deira", "দেইরা", "Deira", "دیرہ"),
                    worldThana("dxb_bur", "বার দুবাই", "Bur Dubai", "بر دبئی"),
                    worldThana("dxb_jumeirah", "জুমাইরাহ", "Jumeirah", "جمیرہ")
                ))
            )),
            LocationDivision("ae_auh", "আবুধাবি", "Abu Dhabi", "ابوظہبی", listOf(
                LocationDistrict("abudhabi", "আবুধাবি", "Abu Dhabi", "ابوظہبی", 24.4539, 54.3773, listOf(
                    worldThana("auh_city", "আবুধাবি সিটি", "Abu Dhabi City", "ابوظہبی سٹی"),
                    worldThana("auh_musaffah", "মুসাফফাহ", "Musaffah", "مصفح")
                ))
            ))
        )
    )

    private fun buildQatar(): LocationCountry = LocationCountry(
        id = "qa",
        nameBn = "কাতার",
        nameEn = "Qatar",
        nameUr = "قطر",
        divisions = listOf(
            LocationDivision("qa_doha", "দোহা", "Doha", "دوحہ", listOf(
                LocationDistrict("doha", "দোহা", "Doha", "دوحہ", 25.2854, 51.5310, listOf(
                    worldThana("doh_central", "দোহা সেন্ট্রাল / নাজমা", "Doha Central / Najma", "دوحہ سینٹرل"),
                    worldThana("doh_wakrah", "আল ওয়াকরাহ", "Al Wakrah", "الوکرہ")
                ))
            ))
        )
    )

    private fun buildUk(): LocationCountry = LocationCountry(
        id = "uk",
        nameBn = "যুক্তরাজ্য",
        nameEn = "United Kingdom",
        nameUr = "برطانیہ",
        divisions = listOf(
            LocationDivision("uk_eng", "ইংল্যান্ড", "England", "انگلینڈ", listOf(
                LocationDistrict("london", "লন্ডন", "London", "لندن", 51.5072, -0.1276, listOf(
                    worldThana("lon_tower", "টাওয়ার হ্যামলেটস / হোয়াইটচ্যাপেল", "Tower Hamlets / Whitechapel", "وائٹ چیپل"),
                    worldThana("lon_newham", "নিউহ্যাম / ইস্ট হ্যাম", "Newham / East Ham", "ایسٹ ہیم"),
                    worldThana("lon_ilford", "রেডব্রিজ / ইলফোর্ড", "Redbridge / Ilford", "الفورڈ")
                )),
                LocationDistrict("birmingham", "বার্মিংহাম", "Birmingham", "برمنگھم", 52.4862, -1.8904, listOf(
                    worldThana("bhm_smallheath", "স্মল হিথ / অ্যাস্টন", "Small Heath / Aston", "سمال ہیتھ")
                ))
            ))
        )
    )

    private fun buildUsa(): LocationCountry = LocationCountry(
        id = "us",
        nameBn = "যুক্তরাষ্ট্র",
        nameEn = "United States",
        nameUr = "امریکہ",
        divisions = listOf(
            LocationDivision("us_ny", "নিউ ইয়র্ক", "New York", "نیویارک", listOf(
                LocationDistrict("new_york", "নিউ ইয়র্ক সিটি", "New York City", "نیویارک سٹی", 40.7128, -74.0060, listOf(
                    worldThana("nyc_queens", "কুইন্স / জ্যাকসন হাইটস / জ্যামাইকা", "Queens / Jamaica", "کوئنز / جمیکا"),
                    worldThana("nyc_brooklyn", "ব্রুকলিন", "Brooklyn", "بروکلین"),
                    worldThana("nyc_bronx", "ব্রঙ্কস", "Bronx", "برونکس")
                ))
            ))
        )
    )

    fun defaultSelection(): SelectedLocationHierarchy {
        val country = COUNTRIES.first()
        val division = country.divisions.first()
        val district = division.districts.first()
        val thana = district.thanas.first()
        val area = thana.areas.first()
        return SelectedLocationHierarchy(country, division, district, thana, area)
    }

    fun findByDistrictId(districtId: String): SelectedLocationHierarchy? {
        for (c in COUNTRIES) {
            for (div in c.divisions) {
                for (dist in div.districts) {
                    if (dist.id.equals(districtId, ignoreCase = true)) {
                        val thana = dist.thanas.first()
                        return SelectedLocationHierarchy(c, div, dist, thana, thana.areas.first())
                    }
                }
            }
        }
        return null
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val rLat1 = Math.toRadians(lat1)
        val rLon1 = Math.toRadians(lon1)
        val rLat2 = Math.toRadians(lat2)
        val rLon2 = Math.toRadians(lon2)
        val dLat = rLat2 - rLat1
        val dLon = rLon2 - rLon1
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
        return 6371.0 * 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
    }

    private fun normalizeLoc(text: String): String =
        java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
            .lowercase()
            .replace("\u09AF\u09BC", "\u09DF") // normalize both NFC/NFD Bangla Ya-nukta consistently if needed
            .let { java.text.Normalizer.normalize(it, java.text.Normalizer.Form.NFC) }
            .trim()

    private fun thanaMatchesHint(
        thana: LocationThana,
        areaHint: String?,
        districtNameBn: String? = null,
        districtNameEn: String? = null
    ): Boolean {
        if (areaHint.isNullOrBlank()) return false
        val hintNorm = normalizeLoc(areaHint)
        val enNorm = normalizeLoc(thana.nameEn)
        val bnNorm = normalizeLoc(thana.nameBn)
        if (hintNorm.contains(enNorm) || hintNorm.contains(bnNorm)) {
            return true
        }
        val cleanEn = enNorm
            .replace("sadar", "")
            .replace("upazila", "")
            .trim()
        val cleanBn = bnNorm
            .replace("সদর", "")
            .replace("উপজেলা", "")
            .trim()
        val distEnNorm = districtNameEn?.let(::normalizeLoc).orEmpty()
        val distBnNorm = districtNameBn?.let(::normalizeLoc).orEmpty()
        val isEnSameAsDistrict = cleanEn.isNotEmpty() && cleanEn == distEnNorm
        val isBnSameAsDistrict = cleanBn.isNotEmpty() && cleanBn == distBnNorm
        return (!isEnSameAsDistrict && cleanEn.length >= 4 && hintNorm.contains(cleanEn)) ||
            (!isBnSameAsDistrict && cleanBn.length >= 3 && hintNorm.contains(cleanBn))
    }

    fun findNearestHierarchy(
        latitude: Double,
        longitude: Double,
        areaHint: String? = null
    ): SelectedLocationHierarchy {
        // 1. First match against all thanas that have exact coordinates (e.g., all 494 BD upazilas/thanas)
        var bestThanaScore = Double.MAX_VALUE
        var bestThanaRealKm = Double.MAX_VALUE
        var bestThanaSelection: SelectedLocationHierarchy? = null

        for (c in COUNTRIES) {
            for (div in c.divisions) {
                for (dist in div.districts) {
                    for (thana in dist.thanas) {
                        val tLat = thana.latitude ?: continue
                        val tLon = thana.longitude ?: continue
                        val realKm = haversineKm(latitude, longitude, tLat, tLon)
                        val isExplicitHintMatch = realKm <= 45.0 &&
                            thanaMatchesHint(thana, areaHint, dist.nameBn, dist.nameEn)
                        val hintBonus = if (isExplicitHintMatch) 28.0 else 0.0
                        val effectiveScore = (realKm - hintBonus).coerceAtLeast(0.0)
                        if (effectiveScore < bestThanaScore ||
                            (effectiveScore == bestThanaScore && realKm < bestThanaRealKm)
                        ) {
                            bestThanaScore = effectiveScore
                            bestThanaRealKm = realKm
                            bestThanaSelection = SelectedLocationHierarchy(c, div, dist, thana, thana.areas.first())
                        }
                    }
                }
            }
        }

        if (bestThanaSelection != null && bestThanaRealKm <= 80.0) {
            return bestThanaSelection
        }

        // 2. Fallback to nearest District centroid (e.g., outside Bangladesh)
        var bestDistKm = Double.MAX_VALUE
        var bestSelection = defaultSelection()

        for (c in COUNTRIES) {
            for (div in c.divisions) {
                for (dist in div.districts) {
                    val dKm = haversineKm(latitude, longitude, dist.latitude, dist.longitude)
                    if (dKm < bestDistKm) {
                        bestDistKm = dKm
                        val matchedThana = dist.thanas.firstOrNull {
                            thanaMatchesHint(it, areaHint, dist.nameBn, dist.nameEn)
                        } ?: dist.thanas.first()
                        bestSelection = SelectedLocationHierarchy(c, div, dist, matchedThana, matchedThana.areas.first())
                    }
                }
            }
        }
        return bestSelection
    }

    fun resolveInitial(
        cityId: String,
        gpsLat: Double?,
        gpsLng: Double?,
        savedLabel: String
    ): SelectedLocationHierarchy {
        // 1. Try matching saved breadcrumb label against known districts/thanas/areas (Unicode NFC normalized)
        val cleanLabel = savedLabel.trim()
        val labelNorm = normalizeLoc(cleanLabel)
        if (labelNorm.isNotEmpty()) {
            for (c in COUNTRIES) {
                for (div in c.divisions) {
                    for (dist in div.districts) {
                        val distMatch = labelNorm.contains(normalizeLoc(dist.nameBn)) ||
                            labelNorm.contains(normalizeLoc(dist.nameEn)) ||
                            labelNorm.contains(normalizeLoc(dist.nameUr))
                        if (distMatch) {
                            // Prefer exact full-name match first so "Nilphamari - Saidpur" never resolves to "Nilphamari Sadar"
                            val explicitThana = dist.thanas.firstOrNull { t ->
                                val en = normalizeLoc(t.nameEn)
                                val bn = normalizeLoc(t.nameBn)
                                labelNorm.contains(en) || labelNorm.contains(bn)
                            } ?: dist.thanas.firstOrNull { t ->
                                thanaMatchesHint(t, cleanLabel, dist.nameBn, dist.nameEn)
                            }
                            val thana = explicitThana ?: if (gpsLat != null && gpsLng != null) {
                                findNearestHierarchy(gpsLat, gpsLng, cleanLabel).thana
                            } else {
                                dist.thanas.first()
                            }
                            val area = thana.areas.firstOrNull { a ->
                                labelNorm.contains(normalizeLoc(a.nameBn)) ||
                                    labelNorm.contains(normalizeLoc(a.nameEn))
                            } ?: thana.areas.first()
                            return SelectedLocationHierarchy(c, div, dist, thana, area)
                        }
                    }
                }
            }
        }
        // 2. Try GPS coordinates
        if (gpsLat != null && gpsLng != null) {
            return findNearestHierarchy(gpsLat, gpsLng, cleanLabel.ifEmpty { null })
        }
        // 3. Try cityId
        return findByDistrictId(cityId) ?: defaultSelection()
    }
}
