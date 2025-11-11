# Ejemplos de cURL para PacienteController

## POST - Crear un nuevo paciente

```bash
curl -X POST http://localhost:8080/paciente \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez",
    "numeroContacto": 1234567890,
    "fechaIngreso": "2024-01-15",
    "email": "juan.perez@example.com",
    "domicilio": {
      "calle": "Av. Principal",
      "numero": 123,
      "localidad": "Buenos Aires",
      "provincia": "CABA"
    }
  }'
```

**Ejemplo con domicilio sin ID (para nuevo domicilio):**
```bash
curl -X POST http://localhost:8080/paciente \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "María",
    "apellido": "González",
    "numeroContacto": 9876543210,
    "fechaIngreso": "2024-02-20",
    "email": "maria.gonzalez@example.com",
    "domicilio": {
      "calle": "Calle Secundaria",
      "numero": 456,
      "localidad": "La Plata",
      "provincia": "Buenos Aires"
    }
  }'
```

**Ejemplo sin domicilio:**
```bash
curl -X POST http://localhost:8080/paciente \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Carlos",
    "apellido": "Rodríguez",
    "numeroContacto": 5555555555,
    "fechaIngreso": "2024-03-10",
    "email": "carlos.rodriguez@example.com",
    "domicilio": null
  }'
```

---

## PUT - Actualizar un paciente existente

**Nota:** Necesitas el ID del paciente que quieres actualizar. Primero obtén un paciente con GET para ver su ID.

```bash
curl -X PUT http://localhost:8080/paciente \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "numeroContacto": 1234567890,
    "fechaIngreso": "2024-01-15",
    "email": "juan.perez.actualizado@example.com",
    "domicilio": {
      "id": 1,
      "calle": "Av. Principal Actualizada",
      "numero": 123,
      "localidad": "Buenos Aires",
      "provincia": "CABA"
    }
  }'
```

**Ejemplo actualizando solo algunos campos:**
```bash
curl -X PUT http://localhost:8080/paciente \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "nombre": "Juan Carlos",
    "apellido": "Pérez",
    "numeroContacto": 1111111111,
    "fechaIngreso": "2024-01-15",
    "email": "juan.perez@example.com",
    "domicilio": {
      "id": 1,
      "calle": "Nueva Calle",
      "numero": 789,
      "localidad": "Córdoba",
      "provincia": "Córdoba"
    }
  }'
```

---

## DELETE - Eliminar un paciente

```bash
curl -X DELETE http://localhost:8080/paciente/1
```

**Ejemplo eliminando paciente con ID 2:**
```bash
curl -X DELETE http://localhost:8080/paciente/2
```

---

## GET - Obtener todos los pacientes (para verificar)

```bash
curl -X GET http://localhost:8080/paciente
```

## GET - Obtener un paciente por ID

```bash
curl -X GET http://localhost:8080/paciente/1
```

## GET - Obtener un paciente por email

```bash
curl -X GET http://localhost:8080/paciente/email/juan.perez@example.com
```

---

## Notas para Postman:

1. **POST**: 
   - Method: POST
   - URL: `http://localhost:8080/paciente`
   - Headers: `Content-Type: application/json`
   - Body: raw JSON (usar el JSON de ejemplo)

2. **PUT**: 
   - Method: PUT
   - URL: `http://localhost:8080/paciente`
   - Headers: `Content-Type: application/json`
   - Body: raw JSON (incluir el `id` del paciente)

3. **DELETE**: 
   - Method: DELETE
   - URL: `http://localhost:8080/paciente/{id}` (reemplazar {id} con el ID real)

**Recuerda:** Asegúrate de que tu aplicación Spring Boot esté corriendo en el puerto 8080 (o ajusta el puerto según tu configuración).

