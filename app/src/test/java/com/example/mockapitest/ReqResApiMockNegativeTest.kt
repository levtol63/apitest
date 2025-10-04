package com.example.mockapitest

import com.example.mockapitest.data.reqres.CreateUserReq
import com.example.mockapitest.data.reqres.ReqResApi
import com.example.mockapitest.data.reqres.UpdateUserReq
import io.qameta.allure.*
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpResponseData
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail

//Проект

@Epic("ReqRes API Mock")
@Feature("Negative cases")
class ReqResApiMockNegativeTest {

    private fun mockClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ): HttpClient = HttpClient(MockEngine) {
        expectSuccess = true
        engine { addHandler { req -> handler(req) } }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(Logging) { level = LogLevel.BODY }
        defaultRequest {
            url("https://reqres.in")
            contentType(ContentType.Application.Json)
        }
    }

    @Test
    @Story("Create user -> 400")
    @Severity(SeverityLevel.CRITICAL)
    fun create_user_validation_error_400() = runTest {
        val client = mockClient {
            respond(
                content = """{"error":"invalid"}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)

        Allure.step("Ожидаем ClientRequestException на 400", Allure.ThrowableRunnableVoid {
            runBlocking {
                try {
                    api.createUser(CreateUserReq(name = "", job = ""))
                    fail("Ожидали ClientRequestException, но вызов прошёл без исключения")
                } catch (e: io.ktor.client.plugins.ClientRequestException) {
                }
            }
        })
    }

    @Test
    @Story("Get user -> 404")
    @Severity(SeverityLevel.NORMAL)
    fun get_user_not_found_404() = runTest {
        val client = mockClient {
            respond(
                content = """{"error":"not found"}""",
                status = HttpStatusCode.NotFound,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)

        Allure.step("Ожидаем ClientRequestException на 404", Allure.ThrowableRunnableVoid {
            runBlocking {
                try {
                    api.getUser(999)
                    fail("Ожидали ClientRequestException (404)")
                } catch (e: io.ktor.client.plugins.ClientRequestException) {
                    // ok
                }
            }
        })
    }

    @Test
    @Story("Update user -> 400")
    @Severity(SeverityLevel.NORMAL)
    fun update_user_bad_request_400() = runTest {
        val client = mockClient {
            respond(
                content = """{"error":"bad request"}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)

        Allure.step("Ожидаем ClientRequestException на 400", Allure.ThrowableRunnableVoid {
            runBlocking {
                try {
                    api.updateUser(2, UpdateUserReq(job = ""))
                    fail("Ожидали ClientRequestException (400)")
                } catch (e: io.ktor.client.plugins.ClientRequestException) {
                }
            }
        })
    }

    @Test
    @Story("Delete user -> 404")
    @Severity(SeverityLevel.MINOR)
    fun delete_user_not_found_404() = runTest {
        val client = mockClient {
            respond(
                content = """{"error":"not found"}""",
                status = HttpStatusCode.NotFound,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)

        Allure.step("Ожидаем ClientRequestException на 404", Allure.ThrowableRunnableVoid {
            runBlocking {
                try {
                    api.deleteUser(42)
                    fail("Ожидали ClientRequestException (404)")
                } catch (e: io.ktor.client.plugins.ClientRequestException) {

                }
            }
        })
    }

    @Test
    @Story("Get user -> 500")
    @Severity(SeverityLevel.CRITICAL)
    fun get_user_server_error_500() = runTest {
        val client = mockClient {
            respond(
                content = """{"error":"oops"}""",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)

        Allure.step("Ожидаем ServerResponseException на 500", Allure.ThrowableRunnableVoid {
            runBlocking {
                try {
                    api.getUser(2)
                    fail("Ожидали ServerResponseException (500)")
                } catch (e: io.ktor.client.plugins.ServerResponseException) {
                }
            }
        })
    }
}
