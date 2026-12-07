---
name: humanizar-texto
description: Humaniza cualquier texto personal en español (correos, ensayos, trabajos, tesis, resúmenes, publicaciones, mensajes) para que no suene escrito por una IA. Úsalo siempre que el usuario pida humanizar, naturalizar, "que no suene a IA", quitar el tono robótico o revisar el estilo de un texto, y también antes de entregar cualquier texto que escribas para el usuario, aunque no lo pida. El usuario ya explicó todo lo que debe evitar; no le pidas que lo repita.
---

# Humanizar texto

El usuario quiere que sus textos suenen a una persona, no a un modelo, y no quiere tener que explicarlo cada vez. Esta guía reúne lo que ya se encontró (la guía de Wikipedia «Signs of AI writing», sus discusiones y la lista de The Decoder). Esos tics se notan porque no aportan información: quitarlos deja el texto más corto, más concreto y más creíble.

## Reglas que no se negocian
- Conserva el significado, las cifras, los nombres, las citas y las referencias cruzadas. No inventes datos ni fuentes.
- No agregues opiniones, advertencias ni cierres que el original no tenga. Si el usuario ya pidió borrar una frase, no la reintroduzcas.
- Respeta la voz y el registro del texto: formal si es académico, cercano si es un mensaje. Humanizar no es volver el texto informal.
- Edita el archivo original cuando exista (docx, md); no lo regeneres desde cero. En Word, cambia el texto de las corridas sin tocar los campos (referencias, índices).
- Si hay reglas del proyecto (por ejemplo un CLAUDE.md con formato académico: sin primera persona, párrafos de mínimo cuatro oraciones, sin negritas salvo títulos), siguen vigentes y mandan sobre cualquier gusto de estilo.

## Cómo reescribir
1. Lee el texto entero y anota qué dice de verdad cada oración. Si solo valora, repite o anuncia («esto es clave», «en conjunto…», «en resumen»), elimínala o fúndela con la anterior.
2. Revisa los patrones de `references/patrones.md` y sustitúyelos por la forma directa: el verbo simple («es», «tiene»), el dato concreto en lugar del adjetivo, coma o punto en lugar de la raya larga.
3. Varía el largo de las oraciones. Mezcla oraciones cortas con otras largas y evita que tres seguidas empiecen igual o midan lo mismo.
4. Encadena las ideas con el contenido (una causa, una consecuencia, un dato) y no con conectores decorativos.
5. Mantén la voz: una afirmación puede ser clara y firme sin sonar a folleto. Si el texto original tenía una opinión del autor, se queda.
6. Al terminar, relee buscando patrones que se hayan colado y compara las cifras con el original.

## Los patrones, en una línea cada uno
- Importancia inflada, legado, «tendencias más amplias», frases solemnes.
- Lenguaje de folleto: «vibrante», «rico», «rica herencia», «sin igual».
- Vocabulario de moda: delve/profundizar, tapestry/tapiz, testament/testimonio, pivotal, underscore/subrayar, landscape/panorama.
- Evitar «es/son» con «sirve como», «se erige como», «marca un hito».
- Regla de tres por costumbre; listas siempre de tres.
- «No solo X, sino Y» y «no es X, es Y»; «Sin X. Sin Y. Solo Z.».
- Gerundios que explican la importancia («destacando…», «reflejando…»).
- Raya larga (—) en cada frase.
- Cierres «en resumen», «en definitiva», «en síntesis» que repiten lo dicho.
- Relleno: «cabe destacar», «hoy en día», «es importante señalar».
- Muletillas de transición repetidas (además, asimismo, por otro lado).
- Tono neutro y perfecto, sin voz propia; atribuciones vagas («los expertos dicen»).
- Formato: negritas dentro de párrafos, Title Case en títulos, comillas curvas innecesarias, listas con negrita al inicio, encabezados que resumen el argumento.
- Frases de chatbot («Espero que esto ayude», «¡Claro!», «¿Quieres que…?») y avisos de fecha de corte de conocimiento.

Estas señales son indicios, no pruebas: un texto formal puede ser humano. Se corrigen por calidad de escritura, no para engañar a un detector.
