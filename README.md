# Práctica 6 — REST con JAX-RS (Usuarios)

Laboratorio aparte del backend del congreso. ABM de usuarios con Jersey + JPA + MySQL local (Docker).

## Requisitos

- Java 21 JDK
- Maven 3.x
- Docker
- Eclipse + Tomcat 10 (opcional; también sirve solo terminal + Tomcat)

## Arranque rápido

```bash
# 1. MySQL en Docker
./scripts/levantar-mysql-docker.sh

# 2. Compilar
mvn clean package

# 3. Desplegar en Tomcat 10 (Eclipse: Run on Server)
#    o copiar target/practica6-jaxrs.war a webapps/

# 4. Probar (Tomcat corriendo)
curl http://localhost:8080/practica6-jaxrs/api/usuarios
```

## Probar ABM con curl

Base: `http://localhost:8080/practica6-jaxrs/api/usuarios`

```bash
# Alta
curl -i -X POST http://localhost:8080/practica6-jaxrs/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana","apellido":"García","email":"ana@ejemplo.com","password":"abc123","activo":true}'

# Listado
curl http://localhost:8080/practica6-jaxrs/api/usuarios

# Consulta
curl http://localhost:8080/practica6-jaxrs/api/usuarios/1

# Modificación
curl -i -X PUT http://localhost:8080/practica6-jaxrs/api/usuarios/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana María","apellido":"García","email":"ana@ejemplo.com","password":"abc123","activo":true}'

# Baja
curl -i -X DELETE http://localhost:8080/practica6-jaxrs/api/usuarios/1
```

## Notas

- MySQL del curso (`mysql.java.linti.unlp.edu.ar`) **no** se alcanza desde tu PC; usá Docker local.
- Postman **web** no llega a `localhost`; usá curl o Postman desktop.
- Guía detallada: `GUIA-PRACTICA-6.md`
- Colección Postman (opcional): `postman/Practica6-Usuarios.postman_collection.json`
