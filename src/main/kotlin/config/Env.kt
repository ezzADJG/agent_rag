package config

object Env {
    val projectId = System.getenv("GOOGLE_CLOUD_PROJECT") ?: error("GOOGLE_CLOUD_PROJECT is not set")
    val location = System.getenv("GOOGLE_CLOUD_LOCATION") ?: "us-west1"
    val corpusId = System.getenv("RAG_CORPUS") ?: error("RAG_CORPUS is not set")
    val apiKey = System.getenv("GOOGLE_API_KEY") ?: error("GOOGLE_API_KEY is not set")
    val bucket = System.getenv("GCS_BUCKET") ?: error("GCS_BUCKET is not set")
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val model = System.getenv("MODEL_NAME") ?: error("MODEL_NAME is not set")
    val parent get() = "projects/$projectId/locations/$location"
    val endpoint get() = "$location-aiplatform.googleapis.com:443"
}
