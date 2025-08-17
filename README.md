## EventHub

Full Java Servlet + JSP web app for event management with role based access (admin vs student), MySQL persistence, BCrypt password hashing, and a lightweight seed utility.

### Features
- User registration (students) and secure login (BCrypt)
- Admin can create/list/delete events
- Students can view events and register (single registration constraint assumed by UI)
- Auth filter protecting /admin/* and /student/*
- Health endpoint (/health) shows DB status and counts
- Seed utility to wipe & load dummy data

### Tech Stack
- Java 8+ (built/tested with 17)
- Servlet 4 (javax.servlet-api provided by Tomcat 9)
- MySQL 8.x
- Maven (war packaging)
- BCrypt (org.mindrot.jbcrypt)

### Project Layout (key parts)
```
src/main/java/com/example/web/    # Servlets & filter
src/main/java/com/example/dao/    # DAO classes
src/main/java/com/example/model/  # POJOs
src/main/java/com/example/db/     # DB connection helper
src/main/java/com/example/util/   # SeedData utility
src/main/webapp/                  # JSPs & static
src/main/webapp/WEB-INF/web.xml   # Deployment descriptor (servlet & filter mappings)
pom.xml                           # Build + deps
```

### Prerequisites
- Tomcat 9 installed (example path C:\apache-tomcat-9.0.106)
- MySQL running locally
- User `eventhub_user` with password configured in `src/main/resources/eventhub-db.properties` (or env vars)

Create DB & user (adjust password to your secure choice):
```sql
CREATE DATABASE eventhub CHARACTER SET utf8mb4;
CREATE USER 'eventhub_user'@'localhost' IDENTIFIED BY 'AchiReddy@3154';
GRANT ALL PRIVILEGES ON eventhub.* TO 'eventhub_user'@'localhost';
FLUSH PRIVILEGES;
```

### Build
```powershell
mvn clean package -DskipTests
```
WAR output: `target/eventhub.war` (finalName set)

### Deploy (manual)
```powershell
Copy-Item target/eventhub.war C:\apache-tomcat-9.0.106\webapps\eventhub.war -Force
& C:\apache-tomcat-9.0.106\bin\shutdown.bat; Start-Sleep -Seconds 2
Remove-Item C:\apache-tomcat-9.0.106\webapps\eventhub -Recurse -Force -ErrorAction SilentlyContinue
& C:\apache-tomcat-9.0.106\bin\startup.bat
```
Access (note your Tomcat HTTP port—example uses 8081 in logs):
```
http://localhost:8081/eventhub/
```

### Seeding Data
Seeds admin + student + 3 sample events (TRUNCATES existing):
```powershell
mvn exec:java
```
Credentials:
```
Admin:   admin@example.com / admin123
Student: student1@example.com / student123
```

### Configuration
`src/main/resources/eventhub-db.properties` or environment variables:
```
EVENTHUB_DB_HOST, EVENTHUB_DB_PORT, EVENTHUB_DB_NAME, EVENTHUB_DB_USER, EVENTHUB_DB_PASS
```

### Run Health Check
```
http://localhost:8081/eventhub/health
```

### Git Quick Start
```powershell
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/AchiReddy3154/eventhub.git
git push -u origin main
```

### Next Ideas
- Event registration limits & capacity
- Pagination & search
- Unified error page
- Docker compose (MySQL + Tomcat)

---
MIT style license (add LICENSE file if publishing publicly).
