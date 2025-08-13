import io.vertx.core.Vertx
import io.vertx.core.http.HttpServer
import io.vertx.core.http.HttpServerResponse
import io.vertx.ext.web.Router
import io.vertx.ext.web.RoutingContext

data class Service(
    val name: String,
    val description: String,
    val endpoint: String,
    val method: String,
    val response: String
)

fun main() {
    val vertx = Vertx.vertx()
    val router = Router.router(vertx)
    val services = listOf(
        Service("Hello World", "A simple hello world service", "/hello", "GET", "Hello, World!"),
        Service("User Data", "Fetch user data", "/user", "GET", "{\"name\":\"John Doe\",\"age\":30}"),
        Service("Add Numbers", "Add two numbers", "/add", "POST", "{result:%d+%d}"),
        Service("Generate UUID", "Generate a UUID", "/uuid", "GET", "%s")
    )

    services.forEach { service ->
        when (service.method) {
            "GET" -> router.get(service.endpoint) { handleServiceGet(service, it) }
            "POST" -> router.post(service.endpoint) { handleServicePost(service, it) }
        }
    }

    val server = vertx.createHttpServer()
    server.requestHandler(router).listen(8080) { println("Server started on port 8080") }
}

fun handleServiceGet(service: Service, context: RoutingContext) {
    val response = context.response()
    response.putHeader("Content-Type", "application/json")
    response.end(service.response)
}

fun handleServicePost(service: Service, context: RoutingContext) {
    val response = context.response()
    response.putHeader("Content-Type", "application/json")
    val body = context.getBodyAsJson().getObject()
    val num1 = body.getInteger("num1")
    val num2 = body.getInteger("num2")
    response.end(String.format(service.response, num1, num2))
}