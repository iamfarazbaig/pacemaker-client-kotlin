package controllers

import com.google.gson.Gson
import com.sun.net.httpserver.HttpServer
import models.Activity
import models.User
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class LocalPacemaker : AutoCloseable {
    private val gson = Gson()
    private val users = linkedMapOf<String, User>()
    private val activities = linkedMapOf<String, MutableMap<String, Activity>>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    val api: PacemakerAPI
    init {
        server.createContext("/users") { exchange ->
            val route = exchange.requestURI.path.trim('/').split('/')
            val id = route.getOrNull(1)
            val activityId = route.getOrNull(3)
            val query = exchange.requestURI.rawQuery.orEmpty().split('&').mapNotNull {
                val parts = it.split('=', limit = 2)
                if (parts.size == 2) parts[0] to URLDecoder.decode(parts[1], StandardCharsets.UTF_8) else null
            }.toMap()
            var status = 200
            var body: Any? = null
            when {
                route.getOrNull(2) == "activities" && id != null -> {
                    val list = activities.getOrPut(id) { linkedMapOf() }
                    when(exchange.requestMethod) {
                        "POST" -> { val activity = gson.fromJson(exchange.requestBody.reader(), Activity::class.java); list[activity.id] = activity; body = activity }
                        "GET" -> if (activityId == null) body = list.values else { body = list[activityId]; if(body == null) status = 404 }
                        "DELETE" -> { list.clear(); status = 204 }
                        else -> status = 405
                    }
                }
                id == null -> when(exchange.requestMethod) {
                    "POST" -> { val user = gson.fromJson(exchange.requestBody.reader(), User::class.java); users[user.id] = user; body = user }
                    "GET" -> { body = users.values.filter { (query["id"] == null || query["id"] == it.id) && (query["email"] == null || query["email"] == it.email) } }
                    "DELETE" -> { users.clear(); activities.clear(); status = 204 }
                    else -> status = 405
                }
                else -> when(exchange.requestMethod) {
                    "PUT" -> if (users.containsKey(id)) {
                        val user = gson.fromJson(exchange.requestBody.reader(), User::class.java).copy(id = id); users[id] = user; body = user
                    } else status = 404
                    "DELETE" -> if (users.remove(id) != null) status = 204 else status = 404
                    "GET" -> { body = users[id]; if (body == null) status = 404 }
                    else -> status = 405
                }
            }
            if (status == 204) exchange.sendResponseHeaders(status, -1) else {
                val bytes = gson.toJson(body).toByteArray(StandardCharsets.UTF_8)
                exchange.responseHeaders.set("Content-Type", "application/json")
                exchange.sendResponseHeaders(status, bytes.size.toLong())
                exchange.responseBody.use { it.write(bytes) }
            }
            exchange.close()
        }
        server.start()
        api = PacemakerAPI("http://127.0.0.1:${server.address.port}/")
    }
    override fun close() { server.stop(0) }
}
