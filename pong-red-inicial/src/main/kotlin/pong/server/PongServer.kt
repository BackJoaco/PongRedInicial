package pong.server

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpHandler
import com.sun.net.httpserver.HttpServer
import pong.model.ClientCommand
import pong.model.ColaEventos
import pong.model.ConfiguracionJuegoException
import pong.model.ConfiguradorJuego
import pong.model.EventContainer
import pong.model.GameConstants
import pong.model.GameState
import pong.model.JuegoConfig
import pong.model.MovimientoInvalidoException
import pong.model.PhysicsEngine
import pong.model.PhysicsState
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class PongServer(private val config: JuegoConfig) {
    private val physicsEngine = PhysicsEngine(config.velocidadPelota)
    private var p1Connected = false
    private var p2Connected = false

    private val defaultState = GameState()

    // Estructuras provistas
    private val inputCommandsContainer = ColaEventos<ClientCommand>()
    private val outputPhysicsStateContainer = ColaEventos<PhysicsState>()

    private val stateLock = Any()

    @Volatile
    private var lastPs: PhysicsState = physicsEngine.tick()

    private val gameLoopScheduler = Executors.newSingleThreadScheduledExecutor()
    private val httpExecutor = Executors.newFixedThreadPool(10)

    init {
        val framePeriodMs = (1000 / GameConstants.TARGET_FPS).toLong()
        gameLoopScheduler.scheduleAtFixedRate({
            try {
                synchronized(stateLock) {
                    while (!inputCommandsContainer.estaVacia()) {
                        val cmd = inputCommandsContainer.obtener()
                        if (cmd != null) {
                            try {
                                physicsEngine.movePaddle(cmd.playerId(), cmd.targetY())
                            } catch (e: MovimientoInvalidoException) {
                                println("[GAME-LOOP] Movimiento rechazado: ${e.message}")
                            }
                        }
                    }

                    val physicsState = physicsEngine.tick()
                    lastPs = physicsState
                    outputPhysicsStateContainer.agregar(physicsState)
                }
            } catch (e: Exception) {
                println("[GAME-LOOP] Error en simulación: ${e.message}")
            }
        }, 0, framePeriodMs, TimeUnit.MILLISECONDS)
    }

    fun start() {
        try {
            val server = HttpServer.create(
                InetSocketAddress(config.host, config.puerto), 0
            )

            server.executor = httpExecutor

            // POST /connect?player=1 o /connect?player=2
            server.createContext("/connect", object : HttpHandler {
                override fun handle(exchange: HttpExchange) {
                    if (!exchange.requestMethod.equals("POST", ignoreCase = true)) {
                        sendResponse(exchange, 405, "Metodo no permitido")
                        return
                    }

                    val query = exchange.requestURI.query
                    var requestedId = parseParam(query, "player")



                    val response: String = synchronized(stateLock) {
                        if (requestedId == -1) {
                            requestedId = if (!p1Connected) defaultState.p1Id else if (!p2Connected) defaultState.p2Id else -1
                        }
                        val res = when (requestedId) {
                            defaultState.p1Id -> {
                                p1Connected = true
                                println("[SERVER] Jugador 1 (${defaultState.p1Name}) conectado.")
                                "INIT:${defaultState.p1Id},${defaultState.p1Name},${defaultState.p1KeyUp},${defaultState.p1KeyDown}"
                            }
                            defaultState.p2Id -> {
                                p2Connected = true
                                println("[SERVER] Jugador 2 (${defaultState.p2Name}) conectado.")
                                "INIT:${defaultState.p2Id},${defaultState.p2Name},${defaultState.p2KeyUp},${defaultState.p2KeyDown}"
                            }
                            else -> {
                                "FULL"
                            }
                        }
                        physicsEngine.isGameRunning = (p1Connected && p2Connected)
                        res
                    }
                    sendResponse(exchange, 200, response)
                }
            })

            // POST /disconnect?player=1 o /disconnect?player=2
            server.createContext("/disconnect", object : HttpHandler {
                override fun handle(exchange: HttpExchange) {
                    if (!exchange.requestMethod.equals("POST", ignoreCase = true)) {
                        sendResponse(exchange, 405, "Metodo no permitido")
                        return
                    }

                    val query = exchange.requestURI.query
                    val playerId = parseParam(query, "player")

                    synchronized(stateLock) {
                        if (playerId == defaultState.p1Id) {
                            p1Connected = false
                            println("[SERVER] Jugador 1 (${defaultState.p1Name}) desconectado.")
                        } else if (playerId == defaultState.p2Id) {
                            p2Connected = false
                            println("[SERVER] Jugador 2 (${defaultState.p2Name}) desconectado.")
                        }

                        physicsEngine.isGameRunning = (p1Connected && p2Connected)
                    }

                    sendResponse(exchange, 200, "OK")
                }
            })

            // POST /move?player=1&y=120
            server.createContext("/move", object : HttpHandler {
                override fun handle(exchange: HttpExchange) {
                    if (!exchange.requestMethod.equals("POST", ignoreCase = true)) {
                        sendResponse(exchange, 405, "Metodo no permitido")
                        return
                    }

                    val query = exchange.requestURI.query
                    val playerId = parseParam(query, "player")
                    val targetY = parseParam(query, "y")

                    if (playerId != -1 && targetY != -1) {
                        // ColaEventos es thread-safe, no requiere bloquear stateLock
                        inputCommandsContainer.agregar(ClientCommand(playerId, targetY))
                        sendResponse(exchange, 200, "OK")
                    } else {
                        sendResponse(exchange, 400, "Parametros invalidos")
                    }
                }
            })

            // GET /state
            server.createContext("/state", object : HttpHandler {
                override fun handle(exchange: HttpExchange) {
                    if (!exchange.requestMethod.equals("GET", ignoreCase = true)) {
                        sendResponse(exchange, 405, "Metodo no permitido")
                        return
                    }

                    var physicsStateToSend = lastPs
                    while (!outputPhysicsStateContainer.estaVacia()) {
                        val nextState = outputPhysicsStateContainer.obtener()
                        if (nextState != null) {
                            physicsStateToSend = nextState
                        }
                    }

                    val response = "STATE:${physicsStateToSend.paddle1Y()},${physicsStateToSend.paddle2Y()}," +
                            "${physicsStateToSend.ballX()},${physicsStateToSend.ballY()}," +
                            "${physicsStateToSend.score1()},${physicsStateToSend.score2()}," +
                            "${physicsStateToSend.gameRunning()}"

                    sendResponse(exchange, 200, response)
                }
            })

            server.start()
            println("[SERVER] Servidor mono-hilo listo en http://${GameConstants.SERVER_HOST}:${GameConstants.SERVER_PORT}/")

        } catch (e: IOException) {
            println("[SERVER] Error al iniciar servidor: ${e.message}")
        }
    }

    private fun sendResponse(exchange: HttpExchange, statusCode: Int, responseText: String) {
        val bytes = responseText.toByteArray(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(statusCode, bytes.size.toLong())
        val os = exchange.responseBody
        os.write(bytes)
        os.close()
    }

    private fun parseParam(query: String?, key: String): Int {
        if (query.isNullOrEmpty()) return -1
        for (pair in query.split("&")) {
            val kv = pair.split("=")
            if (kv.size == 2 && kv[0].equals(key, ignoreCase = true)) {
                return kv[1].toIntOrNull() ?: -1
            }
        }
        return -1
    }
}

fun main() {
    try {
        val config = ConfiguradorJuego.cargarConfiguracion(GameConstants::class.java)
        PongServer(config).start()
    } catch (e: ConfiguracionJuegoException) {
        System.err.println("[SERVER] Error de configuración: ${e.message}")
    }
}