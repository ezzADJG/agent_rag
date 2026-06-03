package setup

import com.google.cloud.aiplatform.v1.CreateRagCorpusRequest
import com.google.cloud.aiplatform.v1.GcsSource
import com.google.cloud.aiplatform.v1.ImportRagFilesConfig
import com.google.cloud.aiplatform.v1.ImportRagFilesRequest
import com.google.cloud.aiplatform.v1.RagCorpus
import com.google.cloud.aiplatform.v1.RagFileChunkingConfig
import com.google.cloud.aiplatform.v1.RagFileTransformationConfig
import com.google.cloud.aiplatform.v1.VertexRagDataServiceClient
import com.google.cloud.aiplatform.v1.VertexRagDataServiceSettings
import config.Env

fun main() {
    val settings = VertexRagDataServiceSettings.newBuilder()
        .setEndpoint(Env.endpoint)
        .build()

    val client = VertexRagDataServiceClient.create(settings)

    try {
        println("\nCreando corpus en Vertex AI RAG Engine...")

        val request = CreateRagCorpusRequest.newBuilder()
            .setParent(Env.parent)
            .setRagCorpus(
                RagCorpus.newBuilder()
                    .setDisplayName("negocio-el-mirador")
                    .setDescription("Informacion del Hotel & Restaurante El Mirador")
                    .build()
            )
            .build()

        val operation = client.createRagCorpusAsync(request)
        val corpus = operation.get()

        println("Corpus creado exitosamente")
        println("---------------------------------------------")
        println("CORPUS_ID: ${corpus.name}")
        println("---------------------------------------------")
        println("Copia este valor en tu archivo .env\n")

        println("Ingiriendo documentos desde GCS...")

        val importRequest = ImportRagFilesRequest.newBuilder()
            .setParent(corpus.name)
            .setImportRagFilesConfig(
                ImportRagFilesConfig.newBuilder()
                    .setGcsSource(
                        GcsSource.newBuilder()
                            .addUris("gs://${Env.bucket}/negocio-info.txt")
                            .build()
                    )
                    .setRagFileTransformationConfig(
                        RagFileTransformationConfig.newBuilder()
                            .setRagFileChunkingConfig(
                                RagFileChunkingConfig.newBuilder()
                                    .setFixedLengthChunking(
                                        RagFileChunkingConfig.FixedLengthChunking.newBuilder()
                                            .setChunkSize(512)
                                            .setChunkOverlap(100)
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        val importOperation = client.importRagFilesAsync(importRequest)
        importOperation.get()

        println("Documentos procesados y vectorizados")
        println("\nSetup completo. Ya puedes correr el servidor con: ./gradlew run")

    } finally {
        client.close()
    }
}
