# DataMigration (Local version)

This project is a local replacement for the original assignment (no GCP).
It uses:
- Java 17
- Spring Boot (Thymeleaf UI)
- H2 database (file mode)
- Apache POI to parse Excel (.xlsx)

## Features
- Upload an Excel file with columns:
  `name, dob(yyyy-MM-dd), email, password, phone, gender, address`
- Save rows into `users` table.
- Login page to verify email/password.
- Migrate page copies rows from `users` -> `users_copy` to simulate BigQuery.
- H2 Console available at `/h2-console`

## Run locally
1. Unzip the project.
2. Build & run:
   ```
   mvn spring-boot:run
   ```
3. Open:
   - Upload page: http://localhost:8080/upload
   - Login page: http://localhost:8080/login
   - Migrate page: http://localhost:8080/migrate
   - H2 console: http://localhost:8080/h2-console
     - JDBC URL: jdbc:h2:file:./data/datamigration-db
     - username: sa
     - password: (empty)

## Notes
- DOB parsing expects `yyyy-MM-dd`. Excel date cells are supported.
- This project is a self-contained local alternative and does not use any GCP services.

