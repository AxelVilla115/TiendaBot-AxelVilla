# Prompt para continuar el proyecto (pégalo en un chat nuevo)

Ayúdame con mi Proyecto Integrador individual (tienda en línea). Stack: bot de Telegram en Java (corre LOCAL, no se despliega) → servicio principal Spring Boot + MySQL (Railway) → servicio auxiliar Node sin BD (Railway). Todo en un solo repo de GitHub mío (carpetas: servicio-principal, servicio-descuentos, bot).

## Requisitos
- Dominio: Categoria 1→N Producto. Auxiliar = descuentos (recibe precio+categoria, regresa porcentaje y precioFinal; porcentaje por categoría documentado en README; máx 2 endpoints; sin BD).
- Principal: GET /productos (200), GET /productos/{id} (200/404), GET /categorias/{id}/productos (200/404), POST /productos (201; 400 si faltan datos). Respuesta de productos incluye precio final con descuento.
- GET públicos; escrituras con Basic Auth (un solo usuario por variables de entorno; sin roles/JWT/tabla usuarios). POST sin credenciales 401, malas 401, buenas 201.
- Datos en MySQL (no en memoria). Si el auxiliar cae, el principal responde sin el descuento (no truena). URL del auxiliar en variable de entorno.
- Bot: listar, buscar <id> (mensaje claro si no existe), categorias (categorías con sus productos), agregar (POST con Basic Auth), mensaje claro si la API no responde. token.txt y credenciales.txt locales y NO subidos a GitHub.
- Entrega: repo, URLs públicas, username del bot (@test_axelwebbot), PDF con capturas (Postman: GET lista, GET id, GET 404, GET relación, POST 401 sin creds, POST 401 creds malas, POST 201, respuesta con descuento; Telegram: listar/buscar/categorias/agregar; servicios en la nube) y README (cómo correr el bot, URLs, username, credenciales de prueba, % por categoría).
- Calificación: principal 40, Basic Auth 10, auxiliar+comunicación 20, bot 20, despliegue/entrega 10. Se revisa en vivo el chat de Telegram y hay ronda de preguntas.

## Configuración
- Bot username: test_axelwebbot (token en token.txt, NUNCA en el chat)
- Spring env vars: DB_URL (jdbc:mysql://HOST:PUERTO/railway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC), DB_USER, DB_PASSWORD, AUTH_USER, AUTH_PASSWORD, DESCUENTOS_URL, PORT
- Bot env var: API_URL (URL pública del principal). Java 17, Spring Boot 3.3.5, telegrambots 6.9.7.1.
- Descuentos: Electronica 10%, Ropa 15%, Hogar 20%, Libros 5%, otra 0%.

## Estado actual
(describe aquí qué ya funciona y qué error tienes)
