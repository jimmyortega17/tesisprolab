---
name: humanizar-texto
description: Reescribe textos académicos en español (TAF, tesis, resúmenes, párrafos sueltos) para que suenen escritos por una persona y no por una IA. Úsalo siempre que el usuario pida humanizar, naturalizar, "que no suene a IA", quitar tono robótico o revisar el estilo de un párrafo o capítulo, y también antes de entregar cualquier texto nuevo del TAF o la tesis CENTRUM PUCP, aunque no lo pida de forma explícita.
---

# Humanizar texto académico

El objetivo es que el texto lea como lo escribiría un estudiante cuidadoso: preciso, con voz propia y sin los tics de los modelos. Un jurado nota esos tics (frases infladas, tríadas, cierres que repiten) porque no aportan información; quitarlos deja el texto más corto y más creíble.

## Qué se conserva siempre
- Cifras, nombres, citas (autor, año) y referencias cruzadas (Tabla J4, Apéndice D). Si el texto tiene campos de Word, se edita el texto de las corridas sin tocar los campos.
- La estructura: títulos, orden de ideas, llamados a tablas y apéndices.
- Las reglas CENTRUM del proyecto (ver CLAUDE.md): registro formal, sin primera persona, párrafos con sangría y mínimo cuatro oraciones, sin negritas salvo títulos, números menores a diez en letras.
- El sentido. No se agregan opiniones, advertencias, datos ni fuentes nuevas, y no se reintroducen frases que el usuario ya pidió borrar.

## Cómo reescribir
1. Lee el párrafo completo y ubica qué dice de verdad cada oración. Si una oración solo valora o repite («esto es clave para…», «en conjunto…»), se elimina o se funde con la anterior.
2. Revisa el texto contra `references/patrones.md` (30 patrones). Los más frecuentes en este proyecto: «de modo que», «integral», «clave», «en conjunto», «en síntesis», tríadas por costumbre, «no es X, es Y», «sirve como», gerundios que explican la importancia, rayas largas.
3. Reemplaza cada patrón por una forma directa: el verbo simple («es», «tiene»), el dato concreto en lugar del adjetivo, una coma o un punto en lugar de la raya.
4. Varía el largo: mezcla oraciones de ocho o diez palabras con otras de veinticinco. Evita que tres oraciones seguidas empiecen igual o midan lo mismo.
5. Cuida la cohesión sin muletillas: encadena con el contenido (una consecuencia, un dato) y no con conectores decorativos.
6. Comprueba al final que el párrafo sigue teniendo al menos cuatro oraciones, que las cifras coinciden con el original y que no se coló ningún patrón nuevo.

## Entrega
Devuelve el texto reescrito y, si se pidió un cambio en el documento, aplícalo en el .docx original (no regeneres desde cero). Si el cambio mueve el largo de una página, avisa porque el cuerpo del TAF tiene tope de 30 páginas.
