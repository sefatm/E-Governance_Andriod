# E-Governance Android

An Android and Spring Boot based municipal e-governance system for citizen services, e-voting, e-tendering, family card distribution, EPI/health services, payments, notices, reports, and administrative workflows.

## Project Structure

```text
E-Governance (andriod)/
+-- Andriod/        # Native Android app
+-- governance2/    # Spring Boot backend API
`-- govt_andriod.sql
```

> Note: The local SQL dump may contain real development data. Do not publish it without sanitizing personal records first.

## Features

- Citizen registration, login, profile update, and password reset
- Role based dashboards for citizen, admin, super admin, health, election, project, and accountant users
- E-voting voter verification, nominee application, voting, result, and election management
- E-tender notices, bidding, bid review, awards, and blacklist management
- Family card, TCB, VGD, LPG, and farmer card workflows
- Birth/death, citizen, trade license, holding, passport, and ownership transfer services
- Tax assessment, tax payment, water billing, payment receipt, and reports
- Health/EPI child registration, vaccination schedule, approval, and statistics
- Notices, notifications, audit logs, feedback, complaints, and GIS/ward data

## Tech Stack

### Android App

- Java
- Android Gradle Plugin
- Retrofit and Gson
- OkHttp logging interceptor
- Material Components
- Glide
- ZXing barcode/QR tools
- MPAndroidChart

### Backend

- Java 17
- Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA/JDBC
- MySQL
- JWT authentication
- iText PDF generation
- Firebase Admin SDK
- Spring Mail

## Requirements

- JDK 17+
- Android Studio or Android SDK
- MySQL 8+
- Maven wrapper and Gradle wrapper included in the project

## Backend Setup

1. Create a MySQL database:

```sql
CREATE DATABASE govt_andriod;
```

2. Configure environment variables if needed:

```bash
DB_URL=jdbc:mysql://localhost:3306/govt_andriod
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_ACCESS_SECRET=change-this-access-secret
JWT_REFRESH_SECRET=change-this-refresh-secret
MAIL_USERNAME=your_email
MAIL_APP_PASSWORD=your_app_password
```

3. Run the backend:

```bash
cd governance2
mvnw.cmd spring-boot:run
```

The backend starts on:

```text
http://localhost:8080
```

## Android Setup

1. Open the `Andriod` folder in Android Studio.
2. Update the backend URL in:

```text
Andriod/app/src/main/java/com/governance/api/RetrofitClient.java
```

For Android emulator, use:

```text
http://10.0.2.2:8080/
```

For a physical device, use the computer's local network IP:

```text
http://YOUR_PC_IP:8080/
```

3. Build the debug APK:

```bash
cd Andriod
gradlew.bat assembleDebug
```

## Verification

The project was checked with:

```bash
cd Andriod
gradlew.bat testDebugUnitTest assembleDebug
gradlew.bat lintDebug

cd ../governance2
mvnw.cmd test
mvnw.cmd -DskipTests package
```

Current status:

- Android build and unit test: passing
- Android lint: passing with warnings
- Backend tests: passing
- Backend package: passing

## Important Notes

- Do not commit `local.properties`, build outputs, `target/`, `.gradle/`, uploaded user documents, or unsanitized SQL dumps.
- Replace default JWT secrets before production deployment.
- Use HTTPS and disable cleartext traffic before release.
- Configure CORS for the real frontend/mobile client origin before production.
- The Android app currently depends on a reachable backend URL; update it before installing on another device.

## Repository

[GitHub Repository](https://github.com/sefatm/E-Governance_Andriod)
