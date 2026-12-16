# Bank Management System — Deployment

This application is a Java Jakarta Servlet web application. Deploy it as a Docker service on a host that supports Docker (for example, Render), not as a Node.js/Vercel application.

## Repository branch

Use the `deployment/render-tomcat` branch.

## Runtime

- Java 17
- Maven WAR build
- Jakarta Servlet 6.0
- Tomcat 10.1
- MySQL 8-compatible database

## 1. Create the MySQL database

Create a managed MySQL database with your database provider. Open its SQL console and run [database/schema.sql](database/schema.sql).

This creates empty tables only. It does not restore old records. Use test data only until authentication and data-protection improvements have been completed.

## 2. Configure the web service

Create a new Web Service from this GitHub repository and select the `deployment/render-tomcat` branch.

Choose **Docker** as the runtime/environment. Do not choose Node, Yarn, or a Node start command. The repository Dockerfile builds the WAR and runs it on Tomcat 10.1.

## 3. Add environment variables

Add these variables in the hosting provider's service settings. Use the exact connection details supplied by your MySQL provider; do not commit credentials to GitHub.

| Variable | Value |
|---|---|
| `DB_URL` | Full JDBC URL, for example `jdbc:mysql://HOST:3306/bankdb?serverTimezone=UTC&useSSL=true` |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |

Replace `HOST` with the actual database hostname. Ensure the database provider allows connections from the web service.

## 4. Deploy and test

Start the deployment and check the build/runtime logs. After the service is live, test account registration, login, profile, deposit, withdrawal, transfer, transaction history, and loan request using test accounts and small dummy amounts.

## Important limitations before real use

- The current login code compares the supplied password directly with the database value. Password hashing and a migration plan are required before real customer use.
- The application stores Aadhaar numbers. Do not use real Aadhaar or banking data in this demo deployment; add encryption, access controls, and data minimization first.
- The schema is a starting schema derived from the SQL statements in the current servlet source. Verify it against the complete application and test every workflow before relying on it.
- This is a student/demo project, not production banking software.
