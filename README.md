# Proyecto Integrador – Tienda en línea

Alumno → **Bot de Telegram (Java, local)** → **Servicio principal (Spring + MySQL, nube)** → **Servicio de descuentos (Node, nube)**

```
tienda/
├── servicio-principal/   Spring Boot + MySQL (Railway)
├── servicio-descuentos/  Node + Express, sin BD (Railway)
└── bot/                  Bot de Telegram en Java (corre en tu PC)
```

## Datos de entrega (completa estos campos)
- Repo: `https://github.com/<tu-usuario>/<tu-repo>`
- Servicio principal: `https://<TU-PRINCIPAL>.up.railway.app`
- Servicio de descuentos: `https://<TU-DESCUENTOS>.up.railway.app`
- Bot: `@test_axelwebbot`
- Credenciales de prueba Basic Auth: usuario `<AUTH_USER>` / contraseña `<AUTH_PASSWORD>` (de prueba)

## Porcentaje de descuento por categoría
| Categoría   | Descuento |
|-------------|-----------|
| Electronica | 10 % |
| Ropa        | 15 % |
| Hogar       | 20 % |
| Libros      | 5 % |
| Otra        | 0 % |

## Endpoints del servicio principal
| Método | Ruta | Auth | Respuestas |
|---|---|---|---|
| GET | `/productos` | No | 200 |
| GET | `/productos/{id}` | No | 200 / 404 |
| GET | `/categorias` | No | 200 (categorías con sus productos) |
| GET | `/categorias/{id}/productos` | No | 200 / 404 |
| POST | `/productos` | **Basic Auth** | 201 / 400 / 401 |
| POST | `/categorias` | **Basic Auth** | 201 / 400 / 401 / 409 |

Body POST producto: `{"nombre":"Mouse","precio":450.50,"categoriaId":1}`
Si el servicio de descuentos está caído, `descuentoPorcentaje` y `precioFinal` regresan `null` (no truena).

## Variables de entorno
**servicio-principal**
| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:PUERTO/railway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | (la de tu MySQL en Railway) |
| `AUTH_USER` / `AUTH_PASSWORD` | usuario y contraseña del Basic Auth |
| `DESCUENTOS_URL` | URL pública del servicio de descuentos |
| `PORT` | lo pone Railway |

**servicio-descuentos**: solo `PORT` (lo pone Railway).

## Correr en local
```bash
# 1) Descuentos
cd servicio-descuentos && npm install && npm start          # :3000

# 2) Principal (PowerShell)
cd servicio-principal
$env:DB_URL="jdbc:mysql://HOST:PUERTO/railway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER="root"; $env:DB_PASSWORD="..."
$env:AUTH_USER="admin"; $env:AUTH_PASSWORD="1234"
$env:DESCUENTOS_URL="http://localhost:3000"
mvn spring-boot:run                                          # :8080
# (en bash/Mac/Linux usa: export DB_URL=... etc.)
```

## Correr el bot (local, NO se despliega)
1. Entra a `bot/` y crea **`token.txt`** (solo el token de BotFather) y **`credenciales.txt`** (una línea: `usuario:password`, igual a `AUTH_USER:AUTH_PASSWORD`). Ver los `.example`. Están en `.gitignore`.
2. Apunta a tu servicio ya desplegado y arranca:
```powershell
cd bot
$env:API_URL="https://<TU-PRINCIPAL>.up.railway.app"
mvn -q compile exec:java
```
3. En Telegram abre `@test_axelwebbot`: `listar`, `buscar 1`, `categorias`, `agregar Mouse gamer;450.50;1`.

## Despliegue en Railway
Un mismo repo, dos servicios: en cada servicio de Railway configura **Root Directory** = `servicio-principal` o `servicio-descuentos`, y sus variables. Genera dominio público en *Settings → Networking*.
