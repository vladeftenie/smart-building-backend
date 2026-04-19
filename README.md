# Smart Building Management Platform - Backend

Platforma web pentru gestionarea cladirilor inteligente, a camerelor, dispozitivelor IoT, citirilor senzorilor si alertelor.

## Tehnologii

- Java 17+
- Spring Boot 3.2.5
- Spring Data JPA + Hibernate
- Spring Security + JWT
- PostgreSQL 15
- Flyway (migrari baza de date)
- Lombok
- SpringDoc OpenAPI (Swagger)
- JavaMailSender (MailTrap)

## Setup si rulare

### 1. Pornire baza de date PostgreSQL

docker-compose up -d

### 2. Configurare MailTrap

Creati un cont pe mailtrap.io, mergeti la Sandboxes → My Sandbox si copiati credentialele SMTP in src/main/resources/application.properties.

### 3. Build proiect

mvn clean install -DskipTests

### 4. Rulare aplicatie

mvn spring-boot:run

### 5. Accesare Swagger UI

http://localhost:8080/swagger-ui.html

## Autentificare

La prima rulare se creeaza automat un utilizator admin:
- Email: admin@smartbuilding.com
- Password: admin123

Executati POST /api/auth/login, copiati token-ul JWT, apasati Authorize in Swagger si introduceti: Bearer <token>