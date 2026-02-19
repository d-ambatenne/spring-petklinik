package petklinik.backend.security

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import petklinik.backend.BackendApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import org.springframework.web.servlet.function.router

@SpringBootTest(classes = [BackendApplication::class])
@Import(ApiKeyAuthenticationTest.TestConfig::class)
class ApiKeyAuthenticationTest {

    @Configuration
    class TestConfig {
        @Bean
        fun testRouter(): RouterFunction<ServerResponse> = router {
            GET("/partners/test") {
                ok().contentType(MediaType.TEXT_PLAIN).body("OK")
            }
        }
    }

    @Autowired
    lateinit var context: WebApplicationContext

    lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply<DefaultMockMvcBuilder>(springSecurity())
            .build()
    }

    @Test
    fun `valid API key returns 200`() {
        mockMvc.get("/partners/test") {
            header("X-API-KEY", "test-api-key")
        }.andExpect {
            status { isOk() }
            content { string("OK") }
        }
    }

    @Test
    fun `invalid API key returns 401`() {
        mockMvc.get("/partners/test") {
            header("X-API-KEY", "invalid-key")
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    fun `missing API key returns 401`() {
        mockMvc.get("/partners/test")
            .andExpect {
                status { isUnauthorized() }
            }
    }
}
