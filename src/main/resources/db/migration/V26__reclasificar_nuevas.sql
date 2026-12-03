-- Reclasificar los artículos que la ingesta ha ido creando desde V25.
--
-- La ingesta crea cada pieza con section_id = 'general' y nunca la clasifica:
-- el clasificador vive en otro sitio. Mientras eso no se arregle en el código,
-- cada tanda nueva vuelve a amontonarse. Este es el mismo CASE de V25, aplicado
-- a lo que ha entrado después.
--
-- V24 encadenaba seis UPDATE, cada uno filtrando `section_id = 'general'`. Eso
-- significa que el PRIMERO que capturaba un artículo se lo quedaba, y los
-- siguientes ya no podían quitárselo. La prioridad salió invertida: un titular
-- de elecciones que rozaba una palabra tecnológica se quedaba en 'tecnologia' y
-- 'politica', que iba después, ya no lo veía.
--
-- Aquí se recalcula todo de una vez con un CASE, que evalúa las condiciones en
-- orden y se queda con la primera que casa. Y parte de cero, no de 'general',
-- para corregir también lo que V24 movió mal.

update article a
   set section_id = case
       -- Deportes primero: un partido del Barcelona es deporte, no España.
       when t.texto similar to '%(deport|fútbol|futbol|liga |laliga|gol |goles|baloncesto|nba |tenis|motogp|fórmula 1|formula 1|real madrid|atlético|selección española|olímpic|nadal|champions|uefa|fifa|copa del rey|supercopa|entrenador|fichaje|portero|delantero|lesión|jornada|estadio|messi|ronaldo)%'
           then 'deportes'
       -- Política antes que economía: "Sánchez y la inflación" es política.
       when t.texto similar to '%(gobierno|congreso|senado|eleccion|electoral|partido |sánchez|feijóo|ayuso|ministro|ministra|parlamento|ley |psoe| pp |vox|sumar|podemos|investidura|amnist|campaña|debate|urna|escaño|diputad|senador|coalición|oposición|moncloa|moción)%'
           then 'politica'
       when t.texto similar to '%(econom|inflaci|pension|paro |empleo|desempleo|pib |empresa|mercado|bolsa|ibex|hacienda|impuesto|fiscal|salario|sueldo|banca|hipoteca|precio|tarifa|presupuesto|deuda|déficit|autónomo|pyme|comercio|inversión|euríbor)%'
           then 'economia'
       when t.texto similar to '%(tecnolog|inteligencia artificial|cibersegur|ciberataque|software|google|apple|microsoft|amazon|chatgpt|openai|algoritm|robot|iphone|android|red social|satélite|semiconductor|videojuego|streaming)%'
           then 'tecnologia'
       when t.texto similar to '%(internacional|ucrania|rusia|gaza|israel|palestin|china|estados unidos|trump|unión europea|otan|guerra|migrante|irán|venezuela|argentina|brasi|méxico|colombia|bruselas|onu |casa blanca|kremlin|afganistán|oriente medio)%'
           then 'mundo'
       when t.texto similar to '%(españa|español|madrid|cataluña|andaluc|valencia|galicia|país vasco|euskadi|ayuntamiento|comunidad autónoma|dana|guardia civil|policía nacional|castilla|aragón|asturias|canarias|baleares|navarra|extremadura|murcia|la rioja|cantabria|zarzuela)%'
           then 'espana'
       else 'general'
   end
  from (
        select a2.id, lower(a2.title || ' ' || coalesce(i.body, '')) as texto
          from article a2
          left join ingest_item i on i.id::text = a2.ingest_item_id
       ) t
 where t.id = a.id;
