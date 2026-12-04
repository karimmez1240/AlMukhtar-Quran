package com.nedaluof.data.model

enum class CalculationMethod(
  val titleAr: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaMinutesAfterMaghrib: Int? = null
) {
  ALGERIA("وزارة الشؤون الدينية (الجزائر)", 18.0, 17.0),
  MWL("رابطة العالم الإسلامي", 18.0, 17.0),
  UMM_AL_QURA("أم القرى (مكة المكرمة)", 18.5, 0.0, 90),
  EGYPT("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
  ISNA("الجمعية الإسلامية بأمريكا الشمالية", 15.0, 15.0)
}

enum class AdhanVoice(val titleAr: String) {
  MAKKAH("أذان المسجد الحرام (مكة)"),
  MADINAH("أذان المسجد النبوي (المدينة)"),
  TAKBIR("تكبير قصير"),
  SILENT("تنبيه صامت بدون صوت")
}

data class CityPreset(
  val nameAr: String,
  val latitude: Double,
  val longitude: Double
)

object DefaultCities {
  val list = listOf(
    CityPreset("عين البيضاء - ورقلة (الجزائر)", 31.9500, 5.3667),
    CityPreset("ورقلة (الجزائر)", 31.9493, 5.3250),
    CityPreset("الجزائر العاصمة", 36.7538, 3.0588),
    CityPreset("وهران (الجزائر)", 35.6971, -0.6308),
    CityPreset("قسنطينة (الجزائر)", 36.3650, 6.6147),
    CityPreset("مكة المكرمة", 21.4225, 39.8262),
    CityPreset("المدينة المنورة", 24.4672, 39.6112),
    CityPreset("القاهرة (مصر)", 30.0444, 31.2357),
    CityPreset("تونس العاصمة", 36.8065, 10.1815),
    CityPreset("الدار البيضاء (المغرب)", 33.5731, -7.5898)
  )
}

data class PrayerSettings(
  val cityName: String = DefaultCities.list.first().nameAr,
  val latitude: Double = DefaultCities.list.first().latitude,
  val longitude: Double = DefaultCities.list.first().longitude,
  val method: CalculationMethod = CalculationMethod.ALGERIA,
  val adhanVoice: AdhanVoice = AdhanVoice.MAKKAH,
  val adhanNotificationsEnabled: Boolean = true,
  val prayerSourceLabel: String = "حساب فلكي محلي دقيق (يعمل دون إنترنت)"
)
