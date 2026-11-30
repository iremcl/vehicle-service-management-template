# Vehicle Service Management – student starter

Compilable starter template for COMP 301 Assignment 1. Java 21, Spring Boot 4.2.0, Maven, Spring Web, Spring Data JPA, H2 and Spring `RestClient`. This is not a completed solution: implement all `TODO` items and complete the assignment rubric.

## Run locally (no Docker)
1. Start instructor `parts-inventory-service` at port 8081.
2. Run `mvn spring-boot:run` here. Vehicle service listens on port 8080.
3. Health check: `GET http://localhost:8080/api/health`.
4. H2 console: `http://localhost:8080/h2-console`; JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password.

## Included
- Customer, Vehicle, ServiceAppointment and AppointmentItem entity skeletons with relationships
- JPQL and Named Query repository declarations
- Customer and vehicle registration/list endpoints
- `RestClient` wrapper skeleton and appointment service/controller TODOs

## Your implementation
Complete appointment creation and retrieval; remote part lookup and availability checks; error mapping (404, 409, 503, 400); server-side prices/totals; all required endpoints; `@RestControllerAdvice`; tests; and JSON-safe DTO responses (avoid bidirectional entity serialization recursion). Refer to the lab handout for full requirements.

## Test

Start `parts-inventory-service` first, then this service. Send the requests below in this order with curl, Postman or IntelliJ HTTP Client.

1. Register a customer. Expected: 201.
   ```
   curl -i -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d '{"fullName":"Ali Veli","email":"ali@example.com","phone":"5551234567"}'
   ```
2. Register a vehicle for customer 1. Expected: 201.
   ```
   curl -i -X POST http://localhost:8080/api/customers/1/vehicles -H "Content-Type: application/json" -d '{"plateNumber":"34ABC123","brand":"Toyota","model":"Corolla","productionYear":2020}'
   ```
3. List the vehicles of customer 1. Expected: 200.
   ```
   curl -i http://localhost:8080/api/customers/1/vehicles
   ```
4. Create an appointment when all parts are available. Expected: 201 and `estimatedTotal` 950.00.
   ```
   curl -i -X POST http://localhost:8080/api/appointments -H "Content-Type: application/json" -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Oil filter replacement","partId":101,"quantity":2},{"description":"Air filter replacement","partId":102,"quantity":1}]}'
   ```
5. Create an appointment with part 105, which has no stock. Expected: 409.
   ```
   curl -i -X POST http://localhost:8080/api/appointments -H "Content-Type: application/json" -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Engine belt replacement","partId":105,"quantity":1}]}'
   ```
6. Create an appointment with unknown part 999. Expected: 404.
   ```
   curl -i -X POST http://localhost:8080/api/appointments -H "Content-Type: application/json" -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Unknown part","partId":999,"quantity":1}]}'
   ```
7. Stop `parts-inventory-service` and send the request from step 4 again. Expected: 503. Start the inventory service again after this step.
8. Retrieve appointments with the repository queries. Expected: 200. The first and fourth requests use the JPQL queries, the second and third use the named queries.
   ```
   curl -i http://localhost:8080/api/customers/1/appointments
   curl -i http://localhost:8080/api/vehicles/1/appointments
   curl -i http://localhost:8080/api/customers/1/appointments/total
   curl -i "http://localhost:8080/api/appointments?status=SCHEDULED&after=2026-12-01"
   ```
