-- Reclasificar lo que el `ilike` del script mandó a 'general'.
--
-- El script de edición miraba SOLO el titular y, lo que no casaba con una lista
-- corta de palabras, lo dejaba en 'general'. Con 841 noticias eso significa que
-- seis de las siete secciones estaban vacías y todo el portal parecía la misma
-- página.
--
-- Esto no sustituye al clasificador de IA (F6): es una pasada por reglas, gratis
-- y determinista, para que el contenido ya publicado deje de estar amontonado.
-- Mira titular Y cuerpo, que es la mitad que faltaba.
--
-- El orden importa: cada bloque pisa al anterior, así que van de menos a más
-- específico. 'deportes' al final porque un partido del Barcelona es deporte
-- antes que España.

-- 1. España y territorial
update article a
   set section_id = 'espana'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(españa|español|española|madrid|cataluña|catalan|andaluc|valencia|valencian|galicia|galleg|país vasco|vasco|euskadi|ayuntamiento|comunidad autónoma|dana|ave |guardia civil|policía nacional|moncloa|zarzuela|castilla|aragón|asturias|canarias|baleares|navarra|extremadura|murcia|la rioja|cantabria)%');

-- 2. Economía
update article a
   set section_id = 'economia'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(econom|inflaci|pension|paro |empleo|desempleo|pib |empresa|empresarial|mercado|bolsa|ibex|euro |hacienda|impuesto|fiscal|salario|sueldo|banca|banco|hipoteca|precio|tarifa|presupuesto|deuda|déficit|autónomo|pyme|comercio|inversión|accionista|dividendo|euríbor)%');

-- 3. Mundo
update article a
   set section_id = 'mundo'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(internacional|ucrania|rusia|gaza|israel|palestin|china|estados unidos|trump|europa|unión europea|otan|guerra|conflicto|migrante|irán|irak|siria|venezuela|argentina|brasil|méxico|colombia|chile|bruselas|onu |casa blanca|kremlin|afganistán|áfrica|asia|oriente medio)%');

-- 4. Tecnología
update article a
   set section_id = 'tecnologia'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(tecnolog|inteligencia artificial|ia |cibersegur|cibserataque|ciberataque|software|hardware|google|apple|microsoft|amazon|meta |chatgpt|openai|algoritm|robot|digital|aplicación móvil|iphone|android|datos personales|red social|internet|satélite|chip|semiconductor|videojuego|streaming)%');

-- 5. Política
update article a
   set section_id = 'politica'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(gobierno|congreso|senado|eleccion|electoral|partido |sánchez|sanchez|feijóo|feijoo|ayuso|ministro|ministra|parlamento|ley |psoe| pp |vox|sumar|podemos|investidura|amnist|moncloa|campaña|debate|urna|escaño|diputad|senador|coalición|oposición|presidente del gobierno|consejo de ministros|moción)%');

-- 6. Deportes (al final: gana a todo lo anterior)
update article a
   set section_id = 'deportes'
  from ingest_item i
 where i.id::text = a.ingest_item_id
   and a.section_id = 'general'
   and (lower(a.title || ' ' || coalesce(i.body, '')) similar to
        '%(deport|fútbol|futbol|liga |laliga|gol |goles|partido|baloncesto|nba |tenis|motogp|moto gp|fórmula 1|formula 1|f1 |real madrid|barcelona|atlético|atletico|selección española|olímpic|olimpic|nadal|champions|uefa|fifa|copa del rey|supercopa|entrenador|fichaje|portero|delantero|lesión|clasificación|jornada|estadio|messi|ronaldo)%');

-- Lo que sigue en 'general' es porque no encaja en ninguna: se queda ahí a
-- propósito. Una sección equivocada es peor que la sección de reserva.
