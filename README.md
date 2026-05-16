# Bike Rental API

Sistema de alquiler de bicicletas desarrollado con Spring Boot bajo principios de arquitectura limpia.

## Tecnologías utilizadas

* Java 19
* Spring Boot 3
* Spring Data JPA
* H2 Database (en memoria)
* Maven
* Swagger / OpenAPI
* JUnit 5 + Mockito
* Lombok



## Arquitectura

El proyecto sigue una **arquitectura limpia (Clean Architecture)** separada en tres capas:

### Domain
Contiene las reglas de negocio puras, sin dependencia de ningún framework:
* Entidades de dominio
* Enums (`BikeType`, `BikeStatus`)
* Excepciones de negocio (`BusinessException`)

### Application
Contiene los casos de uso de la aplicación:
* Servicios (`RentalService`)
* DTOs de entrada y salida (`CreateRentalRequest`, `RentalResponse`)
* Orquestación de la lógica de negocio

### Infrastructure
Contiene los detalles técnicos e implementaciones concretas:
* Controladores REST
* Persistencia con JPA (repositorios, entidades)
* Configuración de Spring

**Justificación:** Esta separación permite que la lógica de negocio sea completamente independiente del framework, la base de datos y el protocolo HTTP. Esto facilita las pruebas unitarias (se mockean los repositorios sin levantar Spring) y hace el sistema más mantenible y escalable.


## Reglas de negocio

* Una bicicleta solo puede alquilarse si su estado es `DISPONIBLE`
* Al iniciar un alquiler, la bicicleta pasa a estado `ALQUILADA`
* El costo se calcula al finalizar el alquiler según el tipo de bicicleta:
    * `URBANA`: $3.500/hora
    * `MONTANA`: $5.000/hora
    * `ELECTRICA`: $7.500/hora
* Si el cliente supera las horas estimadas, se aplica una **multa del 50% por hora adicional**
* Al finalizar el alquiler, la bicicleta vuelve a estado `DISPONIBLE`
* El tiempo se redondea hacia arriba (ej: 1h 10min = 2 horas)
* Si el cliente devuelve la bicicleta en menos de 1 hora, se cobra mínimo 1 hora de uso.



## Manejo de errores

La API responde con mensajes claros ante errores de negocio:

| Situación | HTTP | Mensaje |
|---|---|---|
| Bicicleta no encontrada | 404 | `Bike not found` |
| Bicicleta no disponible | 400 | `Bike is not available` |
| Alquiler no encontrado o ya finalizado | 404 | `Rental not found or already finished` |


## Cómo ejecutar el proyecto

### Requisitos previos
* Java 19
* Maven 3.8+

### Forma 1: IntelliJ IDEA
Ejecutar la clase principal: `BikeRentalApplication`

### Forma 2: Maven
```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`


## Swagger / Documentación interactiva
http://localhost:8080/swagger-ui/index.html
Desde Swagger pueden probar todos los endpoints sin necesidad de curl y tampoco tendria la necesidad de usar Postman.

## Ejemplos de uso (API)

### 1. Crear alquiler
```bash
curl -X POST http://localhost:8080/rentals \
-H "Content-Type: application/json" \
-d '{
  "customerName": "Luis Morales",
  "bikeCode": "BIC-001",
  "estimatedHours": 5
}'
```

**Respuesta exitosa:**
```json
{
  "id": 1,
  "customerName": "Luis Morales",
  "bikeCode": "BIC-001",
  "startTime": "2026-05-15T10:00:00"
}
```

### 2. Finalizar alquiler
```bash
curl -X PUT http://localhost:8080/rentals/1/finish
```

**Respuesta exitosa:**
```json
{
  "rentalId": 1,
  "customerName": "Luis Morales",
  "bikeCode": "BIC-001",
  "realHours": 6,
  "totalCost": 24500,
  "fined": true
}
```

### 3. Consultar bicicletas disponibles
```bash
curl http://localhost:8080/bikes/available
```

### 4. Historial de alquileres por bicicleta
```bash
curl http://localhost:8080/rentals/history/BIC-001
```

---

## Tests automatizados

Se incluyen pruebas unitarias con JUnit 5 y Mockito que validan los flujos principales de negocio **sin necesidad de levantar el contexto de Spring**:

| Test | Qué valida |
|---|---|
| `shouldFailIfBikeNotAvailable` | Lanza excepción si la bicicleta no está disponible |
| `shouldStartRentalSuccessfully` | Crea el alquiler y cambia el estado de la bicicleta |
| `shouldCalculateCostWithoutFine` | Calcula el costo correctamente sin multa |
| `shouldApplyFineWhenRentalIsDelayed` | Aplica multa cuando se superan las horas estimadas |

### Ejecutar tests:
```bash
./mvnw test
```


