package com.noticiasplaneta.news.adapter.out.persistence;

import com.noticiasplaneta.news.application.port.in.GetArticleOriginUseCase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Lee de dónde vino una noticia.
 *
 * <p>{@code article.ingest_item_id} es {@code text}, no uuid: por eso el join va con
 * {@code i.id::text}. Si se compara directo, PostgreSQL no encuentra nada y el
 * artículo se queda sin enlace a su fuente sin dar ningún error.
 */
@Component
class JdbcArticleOriginAdapter implements GetArticleOriginUseCase {

    private final JdbcTemplate jdbc;

    JdbcArticleOriginAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Origen> de(String articleId) {
        List<Origen> filas = jdbc.query("""
                select i.canonical_url, s.name, i.author
                  from article a
                  join ingest_item i on i.id::text = a.ingest_item_id
                  left join source s on s.id = i.source_id
                 where a.id = ?::uuid
                   and i.canonical_url is not null
                   and i.canonical_url <> ''
                """,
                (rs, n) -> new Origen(rs.getString("canonical_url"),
                        rs.getString("name") == null ? "el medio original" : rs.getString("name"),
                        rs.getString("author")),
                articleId);
        return filas.stream().findFirst();
    }
}
