package com.example.mockapitest

import com.example.mockapitest.data.reqres.*
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

import io.qameta.allure.Allure
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Story
import io.qameta.allure.Description

import java.io.ByteArrayInputStream
//Проект

@Epic("ReqRes API Mock")
@Feature("Users CRUD")
class ReqResApiMockSuccessTest {

    private fun mockClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ): HttpClient = HttpClient(MockEngine) {
        engine { addHandler { req -> handler(req) } }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; isLenient = true }) }
        install(Logging) { level = LogLevel.BODY }
        defaultRequest {
            url("https://reqres.in")
            contentType(ContentType.Application.Json)
        }
    }

    @Test
    @Story("Create user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST /api/users — успешное создание пользователя")
    fun create_user_success() = runTest {
        val client = mockClient { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertTrue(request.url.encodedPath.endsWith("/api/users"))
            respond(
                content = """{"id":"123","name":"Ivan","job":"QA","createdAt":"2025-09-28T12:00:00Z"}""",
                status = HttpStatusCode.Created,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)
        val res = api.createUser(CreateUserReq("Ivan", "QA"))

        Allure.step("Проверка поля ответа createUser", Allure.ThrowableRunnableVoid {
            val json = """
                {"id":"${res.id}","name":"${res.name}","job":"${res.job}","createdAt":"${res.createdAt}"}
            """.trimIndent()
            Allure.addAttachment(
                "create response",
                "application/json",
                ByteArrayInputStream(json.toByteArray()),
                "json"
            )

            assertEquals("Ivan", res.name)
            assertEquals("QA", res.job)
            assertTrue(res.id.isNotBlank())
            assertTrue(res.createdAt.isNotBlank())
        })
    }

    @Test
    @Story("Read user")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /api/users/{id} — успешное получение пользователя")
    fun get_user_success() = runTest {
        val client = mockClient {
            respond(
                content = """{"data":{"id":2,"email":"test@reqres.in"}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)
        val res = api.getUser(2)

        Allure.step("Проверяем тело ответа getUser(2)", Allure.ThrowableRunnableVoid {
            assertNotNull(res.data)
            assertEquals(2, res.data!!.id)
            assertTrue(res.data!!.email.contains("@"))
        })
    }

    @Test
    @Story("Update user")
    @Severity(SeverityLevel.NORMAL)
    @Description("PUT /api/users/{id} — успешное обновление пользователя")
    fun update_user_success() = runTest {
        val client = mockClient {
            respond(
                content = """{"job":"Developer","updatedAt":"2025-09-28T12:05:00Z"}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val api = ReqResApi(client)
        val res = api.updateUser(2, UpdateUserReq("Developer"))

        Allure.step("Проверяем поля ответа updateUser", Allure.ThrowableRunnableVoid {
            assertEquals("Developer", res.job)
            assertTrue(res.updatedAt.isNotBlank())
        })
    }

    @Test
    @Story("Delete user")
    @Severity(SeverityLevel.MINOR)
    @Description("DELETE /api/users/{id} — успешное удаление (204)")
    fun delete_user_success() = runTest {
        val client = mockClient {
            respond(content = ByteReadChannel.Empty, status = HttpStatusCode.NoContent)
        }
        val api = ReqResApi(client)
        api.deleteUser(2)

        Allure.step("Удаление прошло успешно: сервер вернул 204 No Content", Allure.ThrowableRunnableVoid { })
    }
}
