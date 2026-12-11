# Proyecto Integrador – Tienda en línea

Aplicación con tres piezas que se comunican por HTTP:

```
Alumno en Telegram
  → Bot de Telegram en Java (corre en mi computadora)
    → Servicio principal en Spring + MySQL (Railway)
      → Servicio auxiliar de descuentos en Node, sin BD (Railway)
```

Dominio: tienda en línea. Relación **Categoría 1 → N Productos**.

## Estructura del repo

```
├── servicio-principal/   Spring Boot + MySQL
├── servicio-descuentos/  Node + Express (sin base de datos)
└── bot/                  Bot de Telegram en Java (solo local)
```

## URLs de los servicios

| Servicio | URL pública |
|---|---|
| Servicio principal (Spring + MySQL) | https://PRINCIPAL.up.railway.app |
| Servicio auxiliar (Node, descuentos) | https://DESCUENTOS.up.railway.app |

Pruebas rápidas en el navegador:
- `https://PRINCIPAL.up.railway.app/productos`
- `https://DESCUENTOS.up.railway.app/health`

## Bot de Telegram

- **Username:** [@test_axelwebbot](https://t.me/test_axelwebbot)
- Comandos: `listar`, `buscar <id>`, `categorias`, `agregar nombre;precio;categoriaId`
    - Ejemplo: `agregar Mouse gamer;450.50;1`

## Credenciales de prueba (Basic Auth)

Las escrituras (POST) requieren Basic Auth con un solo usuario, configurado por variables de entorno (`AUTH_USER` y `AUTH_PASSWORD`). Los GET son públicos.

| Usuario | Contraseña |
|---|---|
| `admin` | `axelvilla123` |

## Porcentaje de descuento por categoría

| Categoría | Descuento |
|---|---|
| Electronica | 10 % |
| Ropa | 15 % |
| Hogar | 20 % |
| Libros | 5 % |
| Cualquier otra | 0 % |

## Cómo correr el bot

El bot **no se despliega**: corre en mi computadora y le habla al servicio principal ya desplegado.

Requisitos: Java 17 o superior y Maven.

1. Entrar a la carpeta del bot:
   ```bash
   cd bot
   ```
2. Crear dos archivos locales (están en `.gitignore`, no se suben a GitHub):
    - `token.txt`: contiene solo el token del bot (el que da @BotFather).
    - `credenciales.txt`: una sola línea con `usuario:password`, igual a las credenciales de Basic Auth. Ejemplo:
      ```
      admin:axelvilla123
      ```
   (Hay archivos `.example` como referencia.)
3. Indicar la URL del servicio principal:
   ```bash
   export API_URL=https://TU-PRINCIPAL.up.railway.app
   ```
   En PowerShell: `$env:API_URL="https://TU-PRINCIPAL.up.railway.app"`.
   Si no se define, usa `http://localhost:8080`.
4. Arrancar el bot:
   ```bash
   mvn -q compile exec:java
   ```
5. Abrir Telegram, buscar `@test_axelwebbot`, pulsar **Start** y usar los comandos.

> El bot debe correr desde la carpeta `bot/`, porque ahí busca `token.txt` y `credenciales.txt`.

## Endpoints del servicio principal

| Método | Ruta | Auth | Respuestas |
|---|---|---|---|
| GET | `/productos` | No | 200 |
| GET | `/productos/{id}` | No | 200 / 404 |
| GET | `/categorias` | No | 200 (categorías con sus productos) |
| GET | `/categorias/{id}/productos` | No | 200 / 404 |
| POST | `/productos` | **Basic Auth** | 201 / 400 / 401 |
| POST | `/categorias` | **Basic Auth** | 201 / 400 / 401 / 409 |

Body para crear un producto:

```json
{ "nombre": "Mouse gamer", "precio": 450.50, "categoriaId": 1 }
```

Cada producto incluye `descuentoPorcentaje` y `precioFinal`, obtenidos del servicio auxiliar. Si el auxiliar no responde, esos dos campos regresan `null` y el principal sigue respondiendo con normalidad.

## Variables de entorno

**Servicio principal**

| Variable | Descripción |
|---|---|
| `DB_URL` | URL JDBC de MySQL |
| `DB_USER` / `DB_PASSWORD` | Usuario y contraseña de MySQL |
| `AUTH_USER` / `AUTH_PASSWORD` | Usuario y contraseña del Basic Auth |
| `DESCUENTOS_URL` | URL pública del servicio auxiliar |
| `PORT` | Puerto (lo asigna Railway) |

**Servicio auxiliar:** solo `PORT` (lo asigna Railway).