package com.noticiasplaneta.web;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Las páginas de error no deben ser la Whitelabel de Spring, y deben contestar el
 * código correcto.
 *
 * <p>Importa por dos motivos: la Whitelabel está en inglés y enseña el framework,
 * y una respuesta que un navegador no reconoce como HTML se ofrece para descargar
 * en vez de mostrarse — que es justo el síntoma que se estaba investigando.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@DisplayName("Páginas de error · en español, con su código y sin descargar")
class PaginasDeErrorTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:0.8.5-pg16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("media.root", () -> System.getProperty("java.io.tmpdir") + "/np-error-test");
        registry.add("security.api-key", () -> "clave-test");
        registry.add("admin.bootstrap.email", () -> "");
    }

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("Una sección con barra final redirige en vez de dar 404")
    void barraFinalRedirige() throws Exception {
        mvc.perform(get("/seccion/general/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/seccion/general"));
    }

    @Test
    @DisplayName("Un 404 contesta HTML, en español, y sigue siendo 404")
    void error404EsHtml() throws Exception {
        String html = mvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 404)
                        .header("Accept", "text/html"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", containsString("text/html")))
                .andExpect(content().string(not(containsString("Whitelabel"))))
                .andExpect(content().string(containsString("no existe")))
                .andReturn().getResponse().getContentAsString();

        // No es un 200 disfrazado: un buscador no debe indexar esto.
        org.assertj.core.api.Assertions.assertThat(html)
                .as("la página de error se renderiza")
                .isNotBlank();
    }

    @Test
    @DisplayName("Un 500 también contesta HTML en español")
    void error500EsHtml() throws Exception {
        mvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 500)
                        .header("Accept", "text/html"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("Whitelabel"))))
                .andExpect(content().string(containsString("Volver a la portada")));
    }
}
