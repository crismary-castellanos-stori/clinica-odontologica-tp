# Sistema de Gestión de Clínica Odontológica

## 📋 Descripción

Sistema de gestión para una clínica odontológica desarrollado con Spring Boot que permite administrar odontólogos, pacientes y turnos. La aplicación implementa una arquitectura en capas con APIs RESTful, utilizando JPA/Hibernate para la persistencia de datos y patrones DTO para la transferencia de información.

**Autor:** Crismary Castellanos  
**Versión:** 0.0.1-SNAPSHOT  
**Materia:** Microservicios y APIs Escalables

---

## 🏗️ Arquitectura

### Patrón Arquitectónico

El proyecto sigue una **arquitectura en capas (Layered Architecture)** con separación clara de responsabilidades:

```
┌─────────────────────────────────────┐
│      Controllers (REST API)         │  ← Capa de Presentación
├─────────────────────────────────────┤
│         Services (Lógica)           │  ← Capa de Negocio
├─────────────────────────────────────┤
│      Repositories (Datos)           │  ← Capa de Acceso a Datos
├─────────────────────────────────────┤
│      Entities (Modelo)              │  ← Capa de Dominio
└─────────────────────────────────────┘
```

### Estructura de Paquetes

```
com.clinicaOdontologica.UP/
├── Controller/          # Controladores REST
├── service/             # Lógica de negocio
├── repository/           # Acceso a datos (JPA)
├── entity/              # Entidades del dominio
├── dto/                 # Data Transfer Objects
│   └── mapper/          # Mappers DTO ↔ Entity
├── Exceptions/          # Excepciones personalizadas
└── config/              # Configuraciones (DataSeeder)
```

---

## 🛠️ Stack Tecnológico

### Dependencias Principales

| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| **Spring Boot** | 3.5.7 | Framework principal |
| **Java** | 17 | Lenguaje de programación |
| **Spring Data JPA** | 3.5.7 | Abstracción de acceso a datos |
| **Hibernate** | (incluido) | ORM |
| **H2 Database** | (runtime) | Base de datos en memoria |
| **Lombok** | (incluido) | Reducción de boilerplate |
| **Log4j** | 1.2.17 | Sistema de logging |
| **Jackson** | (incluido) | Serialización JSON |

### Características de Spring Boot

- **Auto-configuración**: Configuración automática basada en dependencias
- **Embedded Server**: Servidor Tomcat embebido
- **Spring Data JPA**: Repositorios con métodos derivados
- **Spring Web**: Soporte para REST APIs

---

## 📊 Modelo de Datos

### Entidades y Relaciones

#### 1. **Odontologo**
```java
@Entity
@Table(name = "odontologos")
public class Odontologo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nombre;
    private String apellido;
    
    @Column(unique = true, nullable = false)
    private String matricula;
    
    @OneToMany(mappedBy = "odontologo", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Turno> turnos;
}
```

**Características:**
- Matrícula única y obligatoria
- Relación OneToMany con Turno (LAZY loading)
- `@JsonIgnore` en turnos para evitar ciclos en JSON

#### 2. **Paciente**
```java
@Entity
@Table(name = "pacientes")
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nombre;
    private String apellido;
    private Integer numeroContacto;
    private LocalDate fechaIngreso;
    private String email;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "domicilio_id")
    private Domicilio domicilio;
    
    @OneToMany(mappedBy = "paciente", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Turno> turnos;
}
```

**Características:**
- Email único (validado en servicio)
- Relación OneToOne con Domicilio (CASCADE ALL)
- Relación OneToMany con Turno (LAZY loading)

#### 3. **Domicilio**
```java
@Entity
@Table(name = "domicilios")
public class Domicilio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String calle;
    private Integer numero;
    private String localidad;
    private String provincia;
}
```

**Características:**
- Entidad dependiente de Paciente
- Se persiste automáticamente con Paciente (CASCADE)

#### 4. **Turno**
```java
@Entity
@Table(name = "turnos")
public class Turno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDateTime fecha;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "odontologo_id", nullable = false)
    private Odontologo odontologo;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;
}
```

**Características:**
- Relación ManyToOne con Odontologo y Paciente
- Fecha obligatoria y validada (no puede ser pasada)

### Diagrama de Relaciones

```
┌─────────────┐         ┌─────────────┐
│ Odontologo  │◄────────┤    Turno     │
│             │ 1      * │             │
└─────────────┘         └─────────────┘
                               ▲
                               │ *
                               │
                        ┌──────┴──────┐
                        │   Paciente  │
                        │             │
                        └──────┬──────┘
                               │ 1
                               │
                        ┌──────┴──────┐
                        │  Domicilio  │
                        └─────────────┘
```

---

## 🔌 API REST Endpoints

### Base URL
```
http://localhost:8080
```

### 1. Odontólogos

| Método | Endpoint | Descripción | Códigos HTTP |
|--------|----------|-------------|--------------|
| `GET` | `/odontologo` | Listar todos | 200 |
| `GET` | `/odontologo/{id}` | Buscar por ID | 200, 404 |
| `GET` | `/odontologo/matricula/{matricula}` | Buscar por matrícula | 200, 404 |
| `GET` | `/odontologo/{id}/detalle` | Detalle con turnos | 200, 404 |
| `GET` | `/odontologo/{id}/turnos` | Turnos del odontólogo | 200, 404 |
| `POST` | `/odontologo` | Crear nuevo | 201, 400 |
| `PUT` | `/odontologo` | Actualizar | 200, 400, 404 |
| `DELETE` | `/odontologo/{id}` | Eliminar | 200, 404 |

**Ejemplo POST:**
```json
{
  "nombre": "Ana",
  "apellido": "Gutiérrez",
  "matricula": "MAT-1001"
}
```

### 2. Pacientes

| Método | Endpoint | Descripción | Códigos HTTP |
|--------|----------|-------------|--------------|
| `GET` | `/paciente` | Listar todos | 200 |
| `GET` | `/paciente/{id}` | Buscar por ID | 200, 404 |
| `GET` | `/paciente/email/{email}` | Buscar por email | 200, 404 |
| `GET` | `/paciente/{id}/detalle` | Detalle con turnos | 200, 404 |
| `GET` | `/paciente/{id}/turnos` | Turnos del paciente | 200, 404 |
| `POST` | `/paciente` | Crear nuevo | 201, 400 |
| `PUT` | `/paciente` | Actualizar | 200, 400, 404 |
| `DELETE` | `/paciente/{id}` | Eliminar | 200, 404 |

**Ejemplo POST:**
```json
{
  "nombre": "Lucía",
  "apellido": "Fernández",
  "numeroContacto": 1134567890,
  "fechaIngreso": "2024-01-15",
  "email": "lucia.fernandez@example.com",
  "domicilio": {
    "calle": "San Martín",
    "numero": 1234,
    "localidad": "Buenos Aires",
    "provincia": "Buenos Aires"
  }
}
```

### 3. Turnos

| Método | Endpoint | Descripción | Códigos HTTP |
|--------|----------|-------------|--------------|
| `GET` | `/turno` | Listar todos | 200 |
| `GET` | `/turno/{id}` | Buscar por ID | 200, 404 |
| `POST` | `/turno` | Crear nuevo | 201, 400, 404 |
| `PUT` | `/turno` | Actualizar | 200, 400, 404 |
| `DELETE` | `/turno/{id}` | Eliminar | 200, 404 |

**Ejemplo POST:**
```json
{
  "fecha": "2024-12-25T10:30:00",
  "odontologoId": 1,
  "pacienteId": 1
}
```

---

## 🎯 Patrones y Buenas Prácticas Implementadas

### 1. **DTO Pattern (Data Transfer Object)**

Separación entre entidades de dominio y objetos de transferencia:

- **RequestDTO**: Para recibir datos del cliente (sin ID, solo IDs de relaciones)
- **ResponseDTO**: Para enviar datos al cliente (con ID completo, entidades anidadas)

**Ejemplo:**
```java
// RequestDTO - Solo IDs de relaciones
public class TurnoRequestDTO {
    private LocalDateTime fecha;
    private Long odontologoId;
    private Long pacienteId;
}

// ResponseDTO - Entidades completas
public class TurnoResponseDTO {
    private Long id;
    private LocalDateTime fecha;
    private OdontologoResponseDTO odontologo;
    private PacienteResponseDTO paciente;
}
```

**Beneficios:**
- Control de qué datos se exponen
- Prevención de problemas de serialización
- Flexibilidad para cambios en el modelo

### 2. **Mapper Pattern**

Componentes especializados para convertir entre DTOs y Entidades:

```java
@Component
public class TurnoMapper {
    public Turno toEntity(TurnoRequestDTO dto, Odontologo odontologo, Paciente paciente);
    public TurnoResponseDTO toDTO(Turno turno);
    public void updateEntityFromDTO(Turno turno, TurnoRequestDTO dto, ...);
}
```

**Beneficios:**
- Separación de responsabilidades
- Reutilización de lógica de mapeo
- Facilita mantenimiento

### 3. **Repository Pattern**

Abstracción del acceso a datos mediante Spring Data JPA:

```java
public interface TurnoRepository extends JpaRepository<Turno, Long> {
    List<Turno> findByPacienteId(Long pacienteId);
    List<Turno> findByOdontologoId(Long odontologoId);
}
```

**Características:**
- Métodos derivados automáticos
- Consultas personalizadas cuando es necesario
- Transaccionalidad automática

### 4. **Service Layer Pattern**

Capa de servicios que encapsula la lógica de negocio:

```java
@Service
public class PacienteService {
    public Paciente guardarPaciente(Paciente paciente) {
        // Validación de unicidad de email
        pacienteRepository.findByEmail(paciente.getEmail())
            .ifPresent(existing -> {
                throw new ResourceConflictException("Ya existe un paciente con ese email");
            });
        return pacienteRepository.save(paciente);
    }
}
```

### 5. **Global Exception Handling**

Manejo centralizado de excepciones con `@ControllerAdvice`:

```java
@ControllerAdvice
public class GlobalException {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> tratamientoResourceNotFoundException(...) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
    // ... más handlers
}
```

**Excepciones personalizadas:**
- `ResourceNotFoundException` → 404
- `BadRequestException` → 400
- `ResourceConflictException` → 400
- `ValidationException` → 400

---

## ✅ Validaciones Implementadas

### Validaciones de Negocio

#### Odontólogos
- ✅ Nombre obligatorio
- ✅ Apellido obligatorio
- ✅ Matrícula obligatoria
- ✅ Matrícula única (validada en servicio y repositorio)

#### Pacientes
- ✅ Nombre obligatorio
- ✅ Apellido obligatorio
- ✅ Email obligatorio
- ✅ Email con formato válido (regex)
- ✅ Email único (validado en servicio)
- ✅ Fecha de ingreso obligatoria
- ✅ Número de contacto obligatorio
- ✅ Domicilio obligatorio

#### Turnos
- ✅ Fecha obligatoria
- ✅ Fecha no puede ser pasada
- ✅ Odontólogo obligatorio y debe existir
- ✅ Paciente obligatorio y debe existir
- ✅ Enriquecimiento automático de entidades relacionadas

### Validaciones de Integridad

- **Prevención de duplicados**: Email de pacientes, matrícula de odontólogos
- **Validación de existencia**: Turnos validan que odontólogo y paciente existan
- **Validación de actualización**: ID obligatorio en operaciones PUT

---

## 🗄️ Base de Datos

### Configuración

**H2 Database** (en memoria):
```properties
spring.datasource.url=jdbc:h2:mem:~/clinicaFeliz
spring.datasource.username=sa
spring.datasource.password=sa
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

**Características:**
- Base de datos en memoria (se reinicia cada ejecución)
- Consola H2 habilitada en: `http://localhost:8080/h2-console`
- DDL automático (crea/elimina tablas)
- SQL visible en logs

### Data Seeding

Carga automática de datos de prueba al iniciar la aplicación:

```java
@Component
public class DataSeeder implements CommandLineRunner {
    // Carga 3 odontólogos, 3 pacientes y 3 turnos
}
```

**Datos iniciales:**
- 3 Odontólogos (Ana Gutiérrez, Bruno Martínez, Carla Sosa)
- 3 Pacientes (Lucía Fernández, Diego Ramírez, María Ponce)
- 3 Turnos (asignados automáticamente)

---

## 🧪 Testing

### Estrategia de Testing

#### 1. **Tests de Servicio** (`*ServiceTest.java`)
- Prueban la lógica de negocio aislada
- Uso de `@Transactional` para rollback automático
- Validación de reglas de negocio

**Ejemplo:**
```java
@Test
void guardar_matriculaDuplicada_falla() {
    Odontologo primero = odontologoService.guardarOdontologo(crearOdontologo("MAT-ABC"));
    Odontologo duplicado = crearOdontologo("MAT-ABC");
    assertThrows(DataIntegrityViolationException.class, 
        () -> odontologoService.guardarOdontologo(duplicado));
}
```

#### 2. **Tests de Integración** (`*IntegrationTest.java`)
- Prueban el flujo completo HTTP
- Uso de `MockMvc` para simular peticiones
- Validación de endpoints, códigos HTTP y respuestas JSON

**Características:**
- Datos únicos por test (timestamps)
- Tests independientes y ejecutables en paralelo
- Cobertura de casos exitosos y de error

**Ejemplo:**
```java
@Test
public void crearTurnoFechaPasada() throws Exception {
    // ... preparación de datos ...
    mockMvc.perform(MockMvcRequestBuilders.post("/turno")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(turnoRequest)))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(MockMvcResultMatchers.content()
            .string("Error de validación: No se pueden crear turnos con fechas pasadas"));
}
```

### Cobertura de Tests

- ✅ Creación de recursos
- ✅ Actualización de recursos
- ✅ Eliminación de recursos
- ✅ Búsqueda por ID
- ✅ Búsqueda por criterios específicos
- ✅ Validaciones de negocio
- ✅ Manejo de errores (404, 400)
- ✅ Prevención de duplicados

---

## 📝 Logging

### Configuración Log4j

**Archivo:** `src/main/resources/log4j.properties`

**Características:**
- **Nivel:** DEBUG
- **Salidas:** Consola y archivo
- **Archivo:** `sucesos.log` (rotación automática)
- **Tamaño máximo:** 5MB por archivo
- **Backups:** 10 archivos históricos

**Formato:**
```
[yyyy-MM-dd HH:mm:ss] [LEVEL] [Clase:Línea] Mensaje
```

**Ejemplo:**
```
[2024-01-15 10:30:45] [INFO] [PacienteService:22] Guardando paciente con email: lucia@example.com
```

---

## 🚀 Ejecución del Proyecto

### Requisitos Previos

- **Java 17** o superior
- **Maven 3.6+** (o usar el wrapper incluido: `mvnw`)

### Opción 1: Maven Wrapper

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

### Opción 2: Maven

```bash
mvn clean install
mvn spring-boot:run
```

### Opción 3: IDE

Ejecutar la clase `UpApplication.java` como aplicación Java.

### Acceso

- **API Base:** `http://localhost:8080`
- **H2 Console:** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:~/clinicaFeliz`
  - Usuario: `sa`
  - Password: `sa`

---

## 📦 Estructura del Proyecto

```
UP/
├── pom.xml                          # Configuración Maven
├── mvnw.cmd                         # Maven Wrapper (Windows)
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/clinicaOdontologica/UP/
│   │   │       ├── UpApplication.java          # Clase principal
│   │   │       ├── Controller/                 # REST Controllers
│   │   │       │   ├── OdontologoController.java
│   │   │       │   ├── PacienteController.java
│   │   │       │   └── TurnoController.java
│   │   │       ├── service/                    # Lógica de negocio
│   │   │       │   ├── OdontologoService.java
│   │   │       │   ├── PacienteService.java
│   │   │       │   └── TurnoService.java
│   │   │       ├── repository/                 # Repositorios JPA
│   │   │       │   ├── OdontologoRepository.java
│   │   │       │   ├── PacienteRepository.java
│   │   │       │   └── TurnoRepository.java
│   │   │       ├── entity/                     # Entidades JPA
│   │   │       │   ├── Odontologo.java
│   │   │       │   ├── Paciente.java
│   │   │       │   ├── Domicilio.java
│   │   │       │   └── Turno.java
│   │   │       ├── dto/                        # Data Transfer Objects
│   │   │       │   ├── OdontologoRequestDTO.java
│   │   │       │   ├── OdontologoResponseDTO.java
│   │   │       │   ├── PacienteRequestDTO.java
│   │   │       │   ├── PacienteResponseDTO.java
│   │   │       │   ├── TurnoRequestDTO.java
│   │   │       │   ├── TurnoResponseDTO.java
│   │   │       │   ├── DomicilioRequestDTO.java
│   │   │       │   ├── DomicilioResponseDTO.java
│   │   │       │   └── mapper/                 # Mappers
│   │   │       │       ├── OdontologoMapper.java
│   │   │       │       ├── PacienteMapper.java
│   │   │       │       └── TurnoMapper.java
│   │   │       ├── Exceptions/                # Excepciones personalizadas
│   │   │       │   ├── GlobalException.java
│   │   │       │   ├── ResourceNotFoundException.java
│   │   │       │   ├── BadRequestException.java
│   │   │       │   ├── ResourceConflictException.java
│   │   │       │   └── ValidationException.java
│   │   │       └── config/                     # Configuraciones
│   │   │           └── DataSeeder.java
│   │   └── resources/
│   │       ├── application.properties          # Configuración Spring
│   │       ├── log4j.properties               # Configuración logging
│   │       └── static/                        # Frontend estático (HTML/JS)
│   └── test/
│       └── java/
│           └── com/clinicaOdontologica/UP/
│               ├── OdontologoServiceTest.java
│               ├── OdontologoIntegrationTest.java
│               ├── PacienteTestService.java
│               ├── PacienteIntegrationTest.java
│               ├── TurnoServiceTest.java
│               └── TurnoIntegrationTest.java
└── target/                                     # Archivos compilados
```

---

## 🔍 Características Técnicas Destacadas

### 1. **Inyección de Dependencias**

Uso de constructor injection (recomendado por Spring):

```java
@Autowired
public OdontologoService(OdontologoRepository odontologoRepository) {
    this.odontologoRepository = odontologoRepository;
}
```

**Ventajas:**
- Facilita testing (mock fácil)
- Dependencias explícitas
- Inmutabilidad

### 2. **Lazy Loading**

Relaciones configuradas con `FetchType.LAZY`:

```java
@OneToMany(mappedBy = "paciente", fetch = FetchType.LAZY)
@JsonIgnore
private Set<Turno> turnos;
```

**Beneficios:**
- Mejor rendimiento (carga bajo demanda)
- Evita N+1 queries innecesarias
- `@JsonIgnore` previene serialización infinita

### 3. **Cascade Operations**

Domicilio se persiste automáticamente con Paciente:

```java
@OneToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "domicilio_id")
private Domicilio domicilio;
```

### 4. **Enriquecimiento de Entidades**

Los turnos validan y cargan entidades relacionadas antes de persistir:

```java
private void enriquecerTurnoConEntidadesPersistidas(Turno turno) {
    Odontologo odontologo = odontologoService.obtenerOdontologo(odontologoId)
        .orElseThrow(() -> new ResourceNotFoundException(...));
    // ... similar para paciente
    turno.setOdontologo(odontologo);
    turno.setPaciente(paciente);
}
```

### 5. **Endpoints de Detalle**

Endpoints especiales que agregan información relacionada:

```java
@GetMapping("/{id}/detalle")
public ResponseEntity<Map<String, Object>> buscarDetalleConTurnos(@PathVariable Long id) {
    // Retorna paciente + turnos + cantidad
}
```

---

## 🎓 Conceptos Aplicados

### Arquitectura
- ✅ Arquitectura en capas
- ✅ Separación de responsabilidades (SRP)
- ✅ Inversión de dependencias (DIP)

### Patrones de Diseño
- ✅ Repository Pattern
- ✅ Service Layer Pattern
- ✅ DTO Pattern
- ✅ Mapper Pattern
- ✅ Exception Handler Pattern

### Spring Framework
- ✅ Dependency Injection
- ✅ Aspect-Oriented Programming (AOP) - Transacciones
- ✅ Spring Data JPA
- ✅ Spring MVC

### JPA/Hibernate
- ✅ Entity Relationships (OneToOne, OneToMany, ManyToOne)
- ✅ Lazy Loading
- ✅ Cascade Operations
- ✅ Query Methods

### Testing
- ✅ Unit Tests
- ✅ Integration Tests
- ✅ MockMvc
- ✅ Test Isolation

---

## 📚 Recursos Adicionales

### Documentación
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Hibernate Documentation](https://hibernate.org/orm/documentation/)

### Herramientas Útiles
- **Postman/Insomnia**: Para probar APIs
- **H2 Console**: Para inspeccionar la base de datos
- **Logs**: Revisar `sucesos.log` para debugging

---

## 🔄 Flujo de una Petición

```
Cliente HTTP Request
    ↓
Controller (validación de entrada)
    ↓
Service (lógica de negocio, validaciones)
    ↓
Repository (acceso a datos)
    ↓
JPA/Hibernate (persistencia)
    ↓
Database (H2)
    ↓
Response (DTO serializado a JSON)
```

---

## ⚠️ Consideraciones

### Limitaciones Actuales

1. **Arquitectura Monolítica**: Todo en un solo artefacto
2. **Base de Datos en Memoria**: Datos se pierden al reiniciar
3. **Sin Autenticación**: Endpoints públicos
4. **Sin Paginación**: Listados completos sin límites
5. **Sin Cache**: Cada consulta va a la base de datos

### Mejoras Futuras Sugeridas

- [ ] Migración a microservicios
- [ ] Implementar Eureka (Service Discovery)
- [ ] Configurar Spring Cloud Config Server
- [ ] Agregar API Gateway
- [ ] Implementar autenticación/autorización (JWT)
- [ ] Paginación en listados
- [ ] Cache con Redis
- [ ] Base de datos persistente (PostgreSQL/MySQL)
- [ ] Dockerización
- [ ] CI/CD Pipeline


---

## 📝 Notas Finales

Este proyecto demuestra una implementación sólida de una API REST con Spring Boot, aplicando buenas prácticas de desarrollo, arquitectura en capas, y patrones de diseño comunes en el ecosistema Java/Spring. Aunque actualmente es una aplicación monolítica, la estructura está preparada para una futura migración a una arquitectura de microservicios.


