# ScoreBet: base de datos de usuarios (borrador para aprobar)

Estado: **diseño. No hay código ni pruebas todavía.** Las reglas de `firestore.rules` no se han ejecutado.

## 1. Decisiones propuestas

| Tema | Propuesta | Por qué |
|---|---|---|
| Tecnología | Firebase Authentication + Cloud Firestore | Se integra con Android y tiene plan gratuito (Spark) |
| Entrada | Cuenta anónima al abrir la app. Opcional: vincular Google para recuperar compras en otro teléfono | El usuario no tiene que registrarse para probar |
| Nombre de usuario | Obligatorio para Premium, opcional en Gratis. Único | Sirve para soporte y para el perfil |
| Mayoría de edad | Casilla "Tengo 18 años o más" con fecha. No se guarda fecha de nacimiento | Menos datos personales |
| Verificación de compras | Debe hacerla un servidor con la API de Google Play | La app sola puede ser manipulada. Esto exige el plan Blaze u otro servidor |

## 2. Qué se guarda y qué no

Se guarda: identificador anónimo, nombre de usuario, país, idioma, aceptación de términos y privacidad (versión y fecha), confirmación de edad, preferencias de avisos, qué pronósticos vio y cuándo, y sus compras.

**No se guarda:** DNI, teléfono, ubicación, contactos, fecha de nacimiento ni datos de tarjeta (los maneja Google Play).

## 3. Colecciones

| Ruta | Contenido | Quién escribe |
|---|---|---|
| `users/{uid}` | username, country, locale, createdAt, lastSeenAt, ageConfirmedAt, termsVersion, termsAcceptedAt, privacyVersion, notifications{dailyPick, results}, fcmToken | El usuario, solo esos campos |
| `usernames/{nombre_minuscula}` | uid, createdAt | El usuario, solo para reservar un nombre libre |
| `users/{uid}/views/{predictionId}` | viewedAt | El usuario, solo una vez y antes del inicio del partido |
| `users/{uid}/stats/summary` | seen, hits, last30{seen, hits}, updatedAt | **Solo el servidor** |
| `users/{uid}/messageState/{messageId}` | seenAt, dismissedAt | El usuario |
| `predictions/{id}` | matchId, competition, kickoffAt, publishedAt, home, away, market, pick, probability, modelVersion, tier (free o premium), prevHash, hash | **Solo el servidor** |
| `outcomes/{predictionId}` | result (hit, miss, void), resolvedAt, finalScore | **Solo el servidor** |
| `stats/global` | total, hits, ventanas de 7, 30 y 90 días, por mercado y por competición. Siempre con totales | **Solo el servidor** |
| `entitlements/{uid}` | premiumUntil, unlockedDates[] | **Solo el servidor** |
| `purchases/{id}` | uid, productId, tipo, estado, purchasedAt, expiresAt, tokenHash | **Solo el servidor** |
| `dailyPicks/{fecha}` | Contenido de la selección del día | **Solo el servidor** |
| `messages/{id}` | Texto de avisos dentro de la app | **Solo el servidor** |
| `support/{id}` | uid, asunto, texto, createdAt | El usuario crea y lee los suyos |

## 4. Historial que no se puede alterar

- Cada pronóstico se escribe **antes del partido** con `publishedAt` y no se edita.
- El resultado va en otra colección (`outcomes`), así el pronóstico original nunca cambia.
- Cada registro lleva `hash` (huella del contenido) y `prevHash` (huella del anterior). Si alguien cambia uno, la cadena se rompe.
- Cada día se publica la última huella en un lugar público (por ejemplo el repositorio de GitHub). Eso permite demostrar que el historial no se reescribió.

## 5. Cómo se calcula "cuántas veces acertamos"

1. Al mostrar un pronóstico, la app crea `users/{uid}/views/{predictionId}`.
2. Cuando el partido termina, el servidor escribe `outcomes/{predictionId}`.
3. Un proceso diario cruza `views` con `outcomes` y actualiza `users/{uid}/stats/summary`.
4. El aviso dentro de la app usa **siempre** el mismo formato, con período y total: "En los últimos 30 días, 18 de 30 pronósticos coincidieron con el resultado". Se envía con la misma regla a todos, haya racha o no.

## 6. Qué ve cada plan

- **Gratis:** pronósticos con `tier = free` (los de mañana).
- **Premium:** todos los pronósticos de los tres días, mientras `entitlements.premiumUntil` sea futuro.
- **Selección del día (compra única):** `dailyPicks/{fecha}` se lee solo si esa fecha está en `unlockedDates`.
- El contenido de pago **no viaja dentro de la app**. Lo entrega la base de datos según las reglas.

## 7. Cuenta y borrado

- Pantalla "Eliminar mi cuenta": borra `users/{uid}`, sus subcolecciones y el nombre reservado.
- Las compras se conservan sin datos personales (solo `tokenHash`) por obligaciones contables.
- Google Play exige, cuando hay cuentas, poder borrarla dentro de la app y desde un enlace web.

## 8. Cumplimiento

- Formulario "Seguridad de los datos" de Google Play: se declaran identificadores de usuario, historial de compras y actividad en la app.
- Perú: Ley 29733 de Protección de Datos Personales. Hace falta consentimiento informado y revisar con un abogado si el banco de datos debe registrarse. **No está verificado.**
- La política de privacidad debe describir exactamente lo de la sección 2.

## 9. Límites y costos del plan gratuito

Firestore gratis incluye 50 mil lecturas y 20 mil escrituras por día. Si una persona genera unas 25 lecturas al abrir la app, alcanza para unas 2,000 aperturas diarias. Pasado ese punto hay que pasar a Blaze. Las cifras son estimaciones y deben revisarse en la página de precios de Firebase.

## 10. Pendiente

- Aprobar este diseño.
- Servidor que verifique compras (necesita autorización de costo).
- Probar las reglas con el emulador de Firebase.
- Crear el proyecto de Firebase (lo haces tú con tu cuenta de Google).
