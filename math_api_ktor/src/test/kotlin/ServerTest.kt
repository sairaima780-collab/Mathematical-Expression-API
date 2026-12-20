package com.example

import com.example.dto.ErrorResponse
import com.example.dto.EvaluationResponse
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlin.test.*
import com.example.dto.EvaluationRequest
import kotlinx.serialization.encodeToString
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ServerTest {
    //post
    @Test
    fun `test successful POST evaluation`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":"10+20"}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.decodeFromString<EvaluationResponse>(
            response.bodyAsText()
        )

        assertEquals(true, responseBody.success)
        assertEquals("10+20", responseBody.expression)
        assertEquals("30", responseBody.result.toPlainString())
    }
    //get
    @Test
    fun `test successful GET evaluation`() = testApplication {
        configure()

        val response = client.get("/evaluate") {
            parameter("expression", "10+20")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.decodeFromString<EvaluationResponse>(
            response.bodyAsText()
        )

        assertEquals(true, responseBody.success)
        assertEquals("10+20", responseBody.expression)
        assertEquals("30", responseBody.result.toPlainString())
    }
    //invalid math exp
    @Test
    fun `test division by zero returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":"10/0"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val errorBody = Json.decodeFromString<ErrorResponse>(
            response.bodyAsText()
        )

        assertEquals(false, errorBody.success)
        assertTrue(errorBody.message.isNotBlank())
        assertTrue(errorBody.requestId.isNotBlank())
    }
    //malformed json
    @Test
    fun `test malformed JSON returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val errorBody = Json.decodeFromString<ErrorResponse>(
            response.bodyAsText()
        )

        assertEquals(false, errorBody.success)
        assertTrue(errorBody.message.isNotBlank())
        assertTrue(errorBody.requestId.isNotBlank())
    }
    //incorrect json type
    @Test
    fun `test incorrect JSON data type returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":12345}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val errorBody = Json.decodeFromString<ErrorResponse>(
            response.bodyAsText()
        )

        assertEquals(false, errorBody.success)
        assertTrue(errorBody.message.isNotBlank())
        assertTrue(errorBody.requestId.isNotBlank())
    }
    //missing json field
    @Test
    fun `test missing expression field returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"wrongField":"10+20"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val errorBody = Json.decodeFromString<ErrorResponse>(
            response.bodyAsText()
        )

        assertEquals(false, errorBody.success)
        assertTrue(errorBody.message.isNotBlank())
        assertTrue(errorBody.requestId.isNotBlank())
    }
    //Test 7 – Empty expression
    @Test
    fun `test empty expression returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":""}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }
    //Blank expression
    @Test
    fun `test blank expression returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":"   "}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }
    //Unsupported Content-Type
    @Test
    fun `test unsupported content type returns error`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Text.Plain)
            setBody("10+20")
        }

        assertEquals(HttpStatusCode.UnsupportedMediaType, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }
    //Expression exceeds 250 characters
    @Test
    fun `test expression exceeding maximum length returns bad request`() = testApplication {
        configure()

        val longExpression = "1".repeat(251)

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody(Json.encodeToString(
                EvaluationRequest(longExpression)
            ))
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }
    //missing get parameter
    @Test
    fun `test missing GET expression parameter returns bad request`() = testApplication {
        configure()

        val response = client.get("/evaluate")

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }

    // TEST 12: Verify that multiple expression query parameters are rejected.
    // The API requires exactly one expression parameter.
    @Test
    fun `test multiple GET parameters returns bad request`() = testApplication {
        configure()

        val response = client.get("/evaluate?expression=10&expression=20")

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 13: Verify that requests to an unknown endpoint return 404.
    @Test
    fun `test unknown endpoint returns not found`() = testApplication {
        configure()

        val response = client.get("/unknown")

        assertEquals(HttpStatusCode.NotFound, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 14: Verify that an unsupported HTTP method returns 405.
    // PUT is not supported by our /evaluate endpoint.
    @Test
    fun `test unsupported HTTP method returns method not allowed`() = testApplication {
        configure()

        val response = client.put("/evaluate")

        assertEquals(HttpStatusCode.MethodNotAllowed, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals(false, error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 15: Verify that a successful response contains a request ID.
    // The request ID helps identify and trace individual API requests.
    @Test
    fun `test successful response contains request ID`() = testApplication {
        configure()

        val response = client.get("/evaluate") {
            parameter("expression", "5+5")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val requestId = response.headers["X-Request-ID"]

        assertNotNull(requestId)
        assertTrue(requestId.isNotBlank())
    }

    // TEST 16: Verify that a null expression is rejected during JSON deserialization.
    @Test
    fun `test null expression returns bad request`() = testApplication {
        configure()

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody("""{"expression":null}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertFalse(error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 17: Verify that a blank GET query parameter is rejected.
    @Test
    fun `test blank GET expression returns bad request`() = testApplication {
        configure()

        val response = client.get("/evaluate") {
            parameter("expression", "   ")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertFalse(error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 18: Verify that a GET expression exceeding 250 characters is rejected.
    @Test
    fun `test long GET expression returns bad request`() = testApplication {
        configure()

        val longExpression = "1".repeat(251)

        val response = client.get("/evaluate") {
            parameter("expression", longExpression)
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertFalse(error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 19: Verify that a request body larger than 4 KB is rejected.
    @Test
    fun `test oversized request body returns payload too large`() = testApplication {
        configure()

        val largeExpression = "1".repeat(5000)

        val response = client.post("/evaluate") {
            contentType(ContentType.Application.Json)
            setBody(Json.encodeToString(EvaluationRequest(largeExpression)))
        }

        assertEquals(HttpStatusCode.PayloadTooLarge, response.status)

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertFalse(error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


    // TEST 20: Verify that a preflight request from a disallowed origin is rejected.
    @Test
    fun `test disallowed CORS origin returns forbidden`() = testApplication {
        configure()

        val response = client.options("/evaluate") {
            header("Origin", "http://evil.com")
            header("Access-Control-Request-Method", "POST")
            header("Access-Control-Request-Headers", "content-type")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)

        // A rejected origin must not receive permission through CORS.
        assertNull(response.headers["Access-Control-Allow-Origin"])

        val error = Json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertFalse(error.success)
        assertTrue(error.message.isNotBlank())
        assertTrue(error.requestId.isNotBlank())
    }


}
