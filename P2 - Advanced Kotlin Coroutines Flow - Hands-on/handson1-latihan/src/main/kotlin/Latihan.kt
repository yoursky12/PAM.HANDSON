import kotlinx.coroutines.*

// Hands-on 1: Coroutines Dasar
// Tugas: Ambil data dari 2 sumber secara PARALEL menggunakan async/await,
// lalu gabungkan hasilnya. Target waktu eksekusi sekitar 1000ms.

suspend fun fetchUserProfile(userId: String): String {
    delay(1000) // Simulasi network delay
    return "User: John Doe"
}

suspend fun fetchUserPosts(userId: String): List<String> {
    delay(800) // Simulasi network delay
    return listOf("Post 1", "Post 2", "Post 3")
}

fun main() = runBlocking {
    val startTime = System.currentTimeMillis()
    val userId = "1"
    val profileRequest = async { fetchUserProfile(userId) }
    val postsRequest = async { fetchUserPosts(userId) }

    val profile = profileRequest.await()
    val posts = postsRequest.await()
    println("$profile\nPosts: ${posts.joinToString()}")

    val endTime = System.currentTimeMillis()
    println("Waktu: ${endTime - startTime}ms")
}
