package com.noticiasplaneta.news.application.port.in;

import java.util.Optional;

/**
 * De dónde salió una noticia.
 *
 * <p>El portal no guarda el texto completo de otros medios: guarda el titular y el
 * resumen que publica su RSS. Publicar ese resumen sin decir de dónde viene ni
 * dónde está el resto sería quedarse con lo ajeno a medias. Esta consulta da el
 * enlace y el nombre del medio para poder mandar al lector al original.
 */
public interface GetArticleOriginUseCase {

    Optional<Origen> de(String articleId);

    /**
     * @param url   enlace canónico a la noticia original
     * @param medio nombre del medio que la publicó
     * @param autor autoría tal como la declara el feed, si la trae
     */
    record Origen(String url, String medio, String autor) {
    }
}
