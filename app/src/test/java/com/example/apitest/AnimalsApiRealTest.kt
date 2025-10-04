package com.example.apitest

import io.qameta.allure.Allure
import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Story
import io.qameta.allure.model.Status
import io.qameta.allure.model.StepResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID
//Проект

@Epic("Animals API (public-apis)")
@Feature("Real HTTP (no mocks)")
class AnimalsApiRealTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun httpClient() = HttpClient {
        install(ContentNegotiation) { json(json) }
        install(Logging) { level = LogLevel.INFO }
    }

    private suspend fun <T> stepSuspend(name: String, block: suspend () -> T): T {
        val uuid = UUID.randomUUID().toString()
        Allure.getLifecycle().startStep(uuid, StepResult().setName(name))
        return try {
            val result = block()
            Allure.getLifecycle().updateStep(uuid) { it.status = Status.PASSED }
            result
        } catch (t: Throwable) {
            Allure.getLifecycle().updateStep(uuid) { it.status = Status.FAILED }
            throw t
        } finally {
            Allure.getLifecycle().stopStep(uuid)
        }
    }
    @Serializable
    data class CatFact(
        val fact: String,
        val length: Int
    )

    @Serializable
    data class DogResponse(
        val message: String,
        val status: String
    )

    @Test
    @Story("GET /fact (catfact.ninja)")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка, что сервис возвращает непустой факт о котах и корректную длину")
    fun get_cat_fact_success() = runTest {
        httpClient().use { client ->
            val res: CatFact = stepSuspend("GET https://catfact.ninja/fact") {
                client.get("https://catfact.ninja/fact").body()
            }

            Allure.addAttachment(
                "CatFact.raw",
                """
                fact   = ${res.fact}
                length = ${res.length}
                """.trimIndent()
            )

            assertTrue(res.fact.isNotBlank(), "Факт не должен быть пустым")
            assertTrue(res.length > 0, "Длина факта должна быть > 0")

            assertTrue(res.length >= res.fact.length, "length в ответе не меньше фактической длины текста")
        }
    }

    @Test
    @Story("GET /breeds/image/random (dog.ceo)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка, что сервис возвращает валидную ссылку на изображение собаки и статус success")
    fun get_dog_image_success() = runTest {
        httpClient().use { client ->
            val res: DogResponse = stepSuspend("GET https://dog.ceo/api/breeds/image/random") {
                client.get("https://dog.ceo/api/breeds/image/random").body()
            }

            Allure.addAttachment(
                "DogResponse.raw",
                """
                status  = ${res.status}
                message = ${res.message}
                """.trimIndent()
            )

            assertTrue(res.status == "success", "Статус ответа должен быть success")
            assertTrue(res.message.startsWith("http"), "URL картинки должен начинаться с http")

            val lower = res.message.lowercase()
            assertTrue(
                listOf(".jpg", ".jpeg", ".png", ".gif", ".webp").any { lower.contains(it) },
                "Ссылка должна быть на изображение"
            )
        }
    }
}
