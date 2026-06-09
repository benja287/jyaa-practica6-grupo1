# Práctica 6 — REST con JAX-RS (guía completa)

Proyecto **aparte** de `backend/`. No modifica el `pom.xml` del congreso.

---

## 1. La duda grande: ¿dónde persisto? ¿GitLab? ¿MySQL del curso?

### Qué dijo Diego Bellante (foro del curso)

- `mysql.java.linti.unlp.edu.ar` **solo es accesible desde el contenedor** (app deployada en JYAA-CI).
- Desde tu PC (Eclipse, consola, `ping`, `mysql` CLI) **no llegás** a ese host.
- **phpMyAdmin sí abre** (`https://dbadmin.jyaa-ci.linti.unlp.edu.ar/`) porque está en la red interna del curso.

### Cadena mental

| Origen | ¿Llega a MySQL del curso? |
|--------|---------------------------|
| Tu PC (Eclipse, Postman local) | **NO** |
| Contenedor Docker GitLab (`grupo1`) | **SÍ** |
| phpMyAdmin | **SÍ** |

Por eso tu `backend/` con `persistence.xml` apuntando al servidor del curso **anda en** `https://grupo1.jyaa-ci.linti.unlp.edu.ar/` pero **a menudo falla en local**.

### Entonces, ¿dónde persistís en la práctica 6?

| Qué querés hacer | Base de datos | ¿Subís a GitLab? |
|------------------|---------------|------------------|
| Practicar JAX-RS + Postman en tu PC | **MySQL local** | **NO** |
| Usar `jyaa2026_bd1` del curso | BD del servidor | Solo si deployás en contenedor |

**Respuesta directa:** para la práctica 6 en tu casa con Postman **no necesitás GitLab**. GitLab es para el proyecto del grupo (`backend/`). La 6 es un laboratorio aparte en `practica6-jaxrs/`.

Postman habla con **Tomcat en tu PC** (`localhost:8080`), no con GitLab.

---

## 2. ¿Por qué primero práctica 6 y después práctica 4?

1. **Práctica 6** = aprender REST “de libro” con JAX-RS (`@Path`, `@GET`, `@POST`…) y ABM de Usuarios.
2. **Práctica 4** = integrar todo al Congreso (React + backend real + deploy).

Primero el laboratorio chico; después el proyecto grande.

Tu `backend/` hoy usa **Servlets + Gson** (REST-like). La 6 es para entender **JAX-RS** sin mezclarlo con las 15 entidades del congreso.

---

## 3. Estructura del proyecto

```
practica6-jaxrs/
├── pom.xml                         ← Jersey + JPA + MySQL (perfiles local/servidor)
├── GUIA-PRACTICA-6.md              ← esta guía
├── scripts/crear-bd-local.sql
├── postman/Practica6-Usuarios.postman_collection.json
└── src/main/
    ├── java/.../practica6/
    │   ├── rest/UsuarioResource.java
    │   ├── dao/UsuarioDAOImpl.java
    │   ├── modelo/Usuario.java     ← tabla usuarios_p6
    │   └── config/                 ← Jersey + JPA
    ├── resources/META-INF/persistence.xml
    └── webapp/WEB-INF/web.xml
```

Tabla **`usuarios_p6`** — no pisa la tabla `usuarios` del proyecto principal.

---

## 4. Punto 1 del PDF — diseño REST (respuestas)

### a) URI de un usuario particular

`/api/usuarios/{id}`

Ejemplo: `/api/usuarios/5` = usuario con id 5.

### b) Verbo HTTP por operación

| Operación | Verbo | URI |
|-----------|-------|-----|
| Alta | POST | `POST /api/usuarios` |
| Baja | DELETE | `DELETE /api/usuarios/{id}` |
| Modificación | PUT | `PUT /api/usuarios/{id}` |
| Consulta uno | GET | `GET /api/usuarios/{id}` |
| Listado | GET | `GET /api/usuarios` |

### c) y d) Alta — petición y respuesta

**Petición:**

```http
POST /api/usuarios HTTP/1.1
Content-Type: application/json

{
  "nombre": "Ana",
  "apellido": "García",
  "email": "ana@ejemplo.com",
  "password": "abc123",
  "activo": true
}
```

**Respuesta (201 Created):**

```http
HTTP/1.1 201 Created
Location: http://localhost:8080/api/usuarios/1
Content-Type: application/json

{ "id": 1, "nombre": "Ana", ... }
```

`Location`: le dice al cliente la URL del recurso recién creado.

### e) Resto de operaciones

**Baja:** `DELETE /api/usuarios/1` → **204 No Content**

**Modificación:** `PUT /api/usuarios/1` + JSON → **200 OK** + JSON actualizado

**Consulta por id:** `GET /api/usuarios/1` → **200 OK** o **404**

**Listado:** `GET /api/usuarios` → **200 OK** + `[ {...}, {...} ]`

---

## 5. Punto 2 — flujo del código JAX-RS

Cuando Postman manda `POST /api/usuarios`:

1. Tomcat recibe la petición HTTP.
2. `web.xml` mapea `/api/*` a Jersey (`ServletContainer`).
3. Jersey lee `@Path("/usuarios")` en `UsuarioResource`.
4. Ejecuta el método con `@POST`.
5. Jackson convierte el JSON del body a objeto `Usuario`.
6. `UsuarioResource` llama a `UsuarioDAOImpl.alta()`.
7. `JpaUtil` abre transacción → Hibernate → `INSERT` en MySQL local.
8. Jersey responde **201** con header `Location` y el JSON del usuario creado.

### Diferencia con tu `backend/`

| | backend/ grupo 1 | practica6-jaxrs/ |
|--|------------------|------------------|
| Rutas | `@WebServlet("/api/trabajos")` | `@Path("/usuarios")` |
| JSON | Gson manual | Jackson automático |
| Framework REST | Servlets a mano | JAX-RS (Jersey) |

---

## 6. Paso a paso en tu PC (sin GitLab)

### Paso 1 — MySQL local

```bash
mysql -u root -p < practica6-jaxrs/scripts/crear-bd-local.sql
```

Crea la base `jyaa_practica6_local`.

Si tu usuario/clave no son `root`/`root`, editá el perfil `local` en `pom.xml`:

```xml
<db.user>root</db.user>
<db.password>TU_CLAVE</db.password>
```

### Paso 2 — Compilar

```bash
cd practica6-jaxrs
mvn clean package
```

Genera: `target/practica6-jaxrs.war`

### Paso 3 — Eclipse + Tomcat 10

1. File → Import → Maven → Existing Maven Projects → carpeta `practica6-jaxrs`.
2. Run As → Maven build → Goals: `clean package`.
3. Agregá el WAR al servidor Tomcat 10.
4. Arrancá Tomcat.
5. Hibernate crea la tabla `usuarios_p6` solo (`hbm2ddl.auto=update`).

### Paso 4 — Postman (ejercicio 3 del PDF)

| # | Método | URL |
|---|--------|-----|
| 1 | POST | `http://localhost:8080/api/usuarios` + JSON body |
| 2 | GET | `http://localhost:8080/api/usuarios` |
| 3 | GET | `http://localhost:8080/api/usuarios/1` |
| 4 | PUT | `http://localhost:8080/api/usuarios/1` + JSON |
| 5 | DELETE | `http://localhost:8080/api/usuarios/1` |

Importá la colección: `postman/Practica6-Usuarios.postman_collection.json`

Verificá status (201, 200, 204, 404) y el header `Location` en el POST.

---

## 7. Perfil servidor (opcional, solo desde contenedor)

```bash
mvn clean package -Pservidor
```

Usa `jyaa2026_bd1` / `jyaa2026_usr1` / `jyaa2026_pwd1`. Solo funcionará si el WAR corre en un Tomcat que **sí** alcance MySQL (contenedor del curso). **No es lo normal** para practicar en casa.

---

## 8. Resumen en una cadena

1. La práctica 6 es **aparte** del `backend/` — no tocamos el pom del congreso.
2. Aprendés **JAX-RS** con ABM Usuarios en `/api/usuarios`.
3. MySQL del curso solo se alcanza **desde el contenedor**; en tu PC usás **MySQL local**.
4. phpMyAdmin funciona porque está en la red interna; tu PC no.
5. **Postman + Tomcat local = no necesitás GitLab** para la práctica 6.
6. GitLab = deploy del proyecto del grupo; la 6 es laboratorio en Eclipse.
7. Después, en la práctica 4, llevás lo aprendido al proyecto real.
