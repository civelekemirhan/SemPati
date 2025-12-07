package com.wexec.sempati.core.common.data

object InternalCodeConstants {

    const val GEN_001 = "GEN_001"
    const val GEN_001_MESSAGE = "Sunucu kaynaklı beklenmeyen bir hata oluştu."
    const val GEN_002 = "GEN_002"
    const val GEN_002_MESSAGE = "Geçersiz istek."
    const val GEN_003 = "GEN_003"
    const val GEN_003_MESSAGE = "Veri doğrulama hatası."
    const val GEN_004 = "GEN_004"
    const val GEN_004_MESSAGE = "Dosya okunamadı veya bozuk."
    const val GEN_005 = "GEN_005"
    const val GEN_005_MESSAGE = "Dosya sunucuya yüklenirken hata oluştu."

    const val AUTH_001 = "AUTH_001"
    const val AUTH_001_MESSAGE = "E-posta veya şifre hatalı."
    const val AUTH_002 = "AUTH_002"
    const val AUTH_002_MESSAGE = "Bu e-posta adresi zaten kullanımda."
    const val AUTH_003 = "AUTH_003"
    const val AUTH_003_MESSAGE = "Hesabınız henüz doğrulanmamış."
    const val AUTH_004 = "AUTH_004"
    const val AUTH_004_MESSAGE = "Oturum süreniz dolmuş."
    const val AUTH_005 = "AUTH_005"
    const val AUTH_005_MESSAGE = "Geçersiz token."
    const val AUTH_006 = "AUTH_006"
    const val AUTH_006_MESSAGE = "Şifreler uyuşmuyor."
    const val AUTH_007 = "AUTH_007"
    const val AUTH_007_MESSAGE = "Refresh Token bulunamadı."
    const val AUTH_008 = "AUTH_008"
    const val AUTH_008_MESSAGE = "Oturum süresi dolmuş, lütfen tekrar giriş yapın."

    const val MAIL_001 = "MAIL_001"
    const val MAIL_001_MESSAGE = "E-posta gönderimi başarısız oldu."

    const val POST_001 = "POST_001"
    const val POST_001_MESSAGE = "İlgili gönderi bulunamadı."
    const val POST_002 = "POST_002"
    const val POST_002_MESSAGE = "Tüm gönderiler gösterildi."

    const val USER_001 = "USER_001"
    const val USER_001_MESSAGE = "Kullanıcı bulunamadı."

    const val IMG_001 = "IMG_001"
    const val IMG_001_MESSAGE = "Yüklenen fotoğrafta kedi veya köpek tespit edilemedi."
    const val IMG_002 = "IMG_002"
    const val IMG_002_MESSAGE = "Yapay zeka servisine erişilemedi."

    const val RESET_001 = "RESET_001"
    const val RESET_001_MESSAGE = "Doğrulama kodu bulunamadı veya geçersiz."
    const val RESET_002 = "RESET_002"
    const val RESET_002_MESSAGE = "Kodun süresi dolmuş."
    const val RESET_003 = "RESET_003"
    const val RESET_003_MESSAGE = "Şifreler uyuşmuyor."
    const val RESET_004 = "RESET_004"
    const val RESET_004_MESSAGE = "Girdiğiniz kod hatalı."
    const val RESET_005 = "RESET_005"
    const val RESET_005_MESSAGE = "Geçersiz işlem tokenı."
    const val RESET_006 = "RESET_006"
    const val RESET_006_MESSAGE = "İşlem süresi dolmuş."

    private val errorMap = mapOf(
        GEN_001 to GEN_001_MESSAGE,
        GEN_002 to GEN_002_MESSAGE,
        GEN_003 to GEN_003_MESSAGE,
        GEN_004 to GEN_004_MESSAGE,
        GEN_005 to GEN_005_MESSAGE,
        AUTH_001 to AUTH_001_MESSAGE,
        AUTH_002 to AUTH_002_MESSAGE,
        AUTH_003 to AUTH_003_MESSAGE,
        AUTH_004 to AUTH_004_MESSAGE,
        AUTH_005 to AUTH_005_MESSAGE,
        AUTH_006 to AUTH_006_MESSAGE,
        AUTH_007 to AUTH_007_MESSAGE,
        AUTH_008 to AUTH_008_MESSAGE,
        MAIL_001 to MAIL_001_MESSAGE,
        POST_001 to POST_001_MESSAGE,
        POST_002 to POST_002_MESSAGE,
        USER_001 to USER_001_MESSAGE,
        IMG_001 to IMG_001_MESSAGE,
        IMG_002 to IMG_002_MESSAGE,
        RESET_001 to RESET_001_MESSAGE,
        RESET_002 to RESET_002_MESSAGE,
        RESET_003 to RESET_003_MESSAGE,
        RESET_004 to RESET_004_MESSAGE,
        RESET_005 to RESET_005_MESSAGE,
        RESET_006 to RESET_006_MESSAGE
    )

    fun getMessageForCode(code: String?): String? {
        return errorMap[code]
    }
}