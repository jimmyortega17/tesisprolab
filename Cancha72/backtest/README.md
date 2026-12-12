# Validación histórica de Cancha 72

Mide qué tan bien habría pronosticado `Model.java` (el mismo código de la app) partidos ya jugados.

- **Datos:** Premier League 1992-93 a 2020-21, 11 266 partidos, repositorio abierto `footballcsv/england` (licencia CC0). No son los datos de ESPN que usa la app.
- **Método:** para cada partido solo se usan resultados conocidos con 1 o 3 días de antelación, misma temporada, últimos 8 partidos dentro de 90 días, mínimo 3 por equipo. Los partidos sin historial suficiente (≈ 9 %) no se evalúan.
- **Ejecutar:**

      git clone --depth 1 https://github.com/footballcsv/england datos/england
      javac -d out ../app/src/main/java/pe/cancha72/futbol/Model.java Backtest.java Tune.java
      java -cp out pe.cancha72.futbol.Backtest datos/england 1 true
      java -cp out pe.cancha72.futbol.Tune datos/england

La salida completa está en `resultados.txt`.

## Resultados (horizonte 1 día; con 3 días son iguales salvo décimas)

| Medida | Modelo | Siempre local | Frecuencias históricas | Uniforme |
|---|---|---|---|---|
| Acierto 1X2 | **49,3 %** (IC95 % 48,3–50,3) | 46,2 % | 46,2 % | — |
| Brier (menor es mejor) | 0,616 | — | 0,642 | 0,667 |
| Log loss (menor es mejor) | 1,028 | — | 1,063 | 1,099 |
| Marcador exacto | 12,4 % | | | |

Lectura: el modelo supera de forma consistente a las referencias simples, pero por poco (unos 3 puntos de acierto). Acertar el resultado 1X2 cerca de la mitad de las veces no es una ventaja que se pueda prometer a un cliente. El marcador exacto se acierta 1 de cada 8 veces.

Calibración: las probabilidades son algo conservadoras. Cuando dice 50–59 % acierta cerca de 59 %, y cuando dice 60–69 % acierta cerca de 69 %.

## Ajuste de parámetros

Se probaron 48 combinaciones de prior (k), goles medios (mu) y ventaja local (hf), entrenando con temporadas hasta 2009-10 y evaluando desde 2010-11. La mejor combinación en entrenamiento (hf = 1,2) no mejoró a la actual (k = 2, mu = 1,3, hf = 1,1) en la prueba, así que **no se cambió el modelo**.

## Límites

- Solo Premier League. La app ofrece 10 competiciones; Liga 1 de Perú y las copas no se han validado.
- No se comparó con cuotas de casas de apuestas ni con otros modelos, que son la referencia real de calidad.
- Los datos y la fuente de producción serán distintos a los de este análisis.
