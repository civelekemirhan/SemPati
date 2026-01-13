package com.wexec.sempati.feature.main.discovery.component.data

import com.wexec.sempati.R


sealed interface Post {
    val id: Int
    val imageUrls: List<String>
    val username: String
    val profileImage: Int
    val description: String
    val postType: PostType

    enum class PostType(val type: String, val label: String) {

        LOST_POST("LOST", "KAYIP"),
        ADOPTION_POST("ADOPTION", "SAHİPLENDİRME"),
        CARETAKER_REQUEST("CARETAKER", "BAKICI"),
        STANDART_POST("NORMAL", "NORMAL")
    }
}


data class StandartPost(
    override val id: Int,
    override val imageUrls: List<String>,
    override val username: String,
    override val profileImage: Int = R.drawable.ic_launcher_foreground,
    override val description: String,
    val likeCount: String = "0",
    val commentCount: String = "0",
) : Post {
    override val postType = Post.PostType.STANDART_POST
}


sealed interface AnimalPost : Post {
    val animalName: String
}


data class LostPost(
    override val id: Int,
    override val imageUrls: List<String>,
    override val username: String,
    override val profileImage: Int = R.drawable.ic_launcher_foreground,
    override val description: String,
    override val animalName: String
) : AnimalPost {
    override val postType = Post.PostType.LOST_POST
}


data class AdoptionPost(
    override val id: Int,
    override val imageUrls: List<String>,
    override val username: String,
    override val profileImage: Int = R.drawable.ic_launcher_foreground,
    override val description: String,
    override val animalName: String,
    val animalAge: String,
    val animalBreed: String,
    val animalVaccineStatus: String,
    val animalSpayed: String
) : AnimalPost {
    override val postType = Post.PostType.ADOPTION_POST
}


data class CaretakerRequestPost(
    override val id: Int,
    override val imageUrls: List<String>,
    override val username: String,
    override val profileImage: Int = R.drawable.ic_launcher_foreground,
    override val description: String,
    override val animalName: String,
    val animalAge: String,
    val animalBreed: String,
    val animalNotes: String
) : AnimalPost {
    override val postType = Post.PostType.CARETAKER_REQUEST
}


val mockPostList: List<Post> = listOf(
    LostPost(
        2,
        listOf("https://picsum.photos/id/237/800/1200", "https://picsum.photos/id/100/800/1200"),
        "ayse_yilmaz",
        description = "En son Kadıköy'de kayboldu. Görenlerin iletişime geçmesi rica olunur.",
        animalName = "Mırnav"
    ),
    AdoptionPost(
        3,
        listOf("https://picsum.photos/id/219/800/1200"),
        "mehmet_kaya",
        description = "Çok uysal bir Golden. Sahiplenmek isteyenler DM.",
        animalName = "Golden",
        animalAge = "5 yaş",
        animalBreed = "Golden",
        animalVaccineStatus = "Aşılı",
        animalSpayed = "Kısırlaştırılmadı"
    ),
    StandartPost(
        4,
        listOf(
            "https://picsum.photos/id/250/800/1200",
            "https://picsum.photos/id/251/800/1200",
            "https://picsum.photos/id/252/800/1200"
        ),
        "zeynep_acar",
        description = "Yeni oyuncağına bayıldı!",
        likeCount = "850",
        commentCount = "30"
    ),
    CaretakerRequestPost(
        5,
        listOf("https://picsum.photos/id/253/800/1200"),
        "ali_demir",
        description = "1 hafta şehir dışındayım. Güvenilir bakıcı arıyorum.",
        animalName = "Maltese",
        animalAge = "1 yaş",
        animalBreed = "Maltese",
        animalNotes = "Özel maması var."
    ),
)