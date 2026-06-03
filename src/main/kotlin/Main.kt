import api.configureRoutes
import config.Env
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*

fun main() {
    println("Iniciando Agente El Mirador en puerto ${Env.port}...")

    embeddedServer(Netty, port = Env.port) {
        install(ContentNegotiation) { json() }
        configureRoutes()
    }.start(wait = true)
}
