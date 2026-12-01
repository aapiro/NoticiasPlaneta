package com.noticiasplaneta.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El artículo tiene que mandar al original.
 *
 * <p>El portal guarda el resumen del RSS, no el texto completo: son 30 o 40
 * palabras. Publicar eso sin decir de dónde viene ni dónde está el resto deja al
 * lector a medias y se queda con lo ajeno. El enlace al medio es obligatorio.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@DisplayName("Artículo · el resumen enlaza a la fuente original")
class EnlaceAlOriginalTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:0.8.5-pg16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("media.root", () -> System.getProperty("java.io.tmpdir") + "/np-origen-test");
        registry.add("security.api-key", () -> "clave-test");
        registry.add("admin.bootstrap.email", () -> "");
    }

    private static final String URL_ORIGINAL = "https://elpais.com/espana/2026-12-01/noticia-de-prueba.html";
    private static final String SLUG = "noticia-con-fuente";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void sembrar() {
        jdbc.update("delete from article where slug = ?", SLUG);
        jdbc.update("delete from ingest_item where canonical_url = ?", URL_ORIGINAL);

        UUID sourceId = UUID.randomUUID();
        jdbc.update("""
                insert into source (id, name, feed_url, state, confianza, failure_count)
                values (?, 'El País', ?, 'ACTIVE', true, 0)
                on conflict do nothing
                """, sourceId, "https://example.com/" + sourceId + ".xml");

        UUID itemId = UUID.randomUUID();
        jdbc.update("""
                insert into ingest_item (id, source_id, external_id, content_hash, title, body,
                                         canonical_url, published_at, author)
                values (?, ?, ?, 'hash-' || ?, 'Titular de prueba',
                        'Resumen corto del feed, de unas cuarenta palabras como mucho.',
                        ?, now(), 'Redacción')
                """, itemId, sourceId, "ext-" + itemId, itemId.toString(), URL_ORIGINAL);

        jdbc.update("""
                insert into article (id, slug, section_id, title, state, origin, ingest_item_id,
                                     language, published_at, revision_count, created_at)
                values (?, ?, 'general', 'Titular de prueba', 'PUBLISHED', 'INGEST', ?, 'es', now(), 1, now())
                """, UUID.randomUUID(), SLUG, itemId.toString());
    }

    @Test
    @DisplayName("La página del artículo enlaza al medio original y avisa de que es un resumen")
    void elArticuloEnlazaAlOriginal() throws Exception {
        mvc.perform(get("/general/" + SLUG))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Leer la noticia completa en")))
                .andExpect(content().string(containsString("El País")))
                .andExpect(content().string(containsString(URL_ORIGINAL)))
                .andExpect(content().string(containsString("resumen")));
    }
}
