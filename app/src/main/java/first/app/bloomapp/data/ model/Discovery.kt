package first.app.bloomapp.data.model

data class Discovery(
    val id: String = "",
    val name: String = "",
    val aiSummary: String = "",
    val imagePath: String = "",  // URL de l'image (ImgBB)
    val timestamp: Long = 0L,
    val userId: String = ""
)
