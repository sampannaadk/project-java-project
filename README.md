# Office EMS Fresh (SQLite)

Project path:
`/Users/sampanna/Documents/office-ems-fresh`

## Stack
- Backend: Java (Jakarta Servlets) + Maven + Tomcat 11
- Frontend: HTML/CSS/JS
- Database: SQLite

## Current behavior
- Signup checks `@gmail.com`
- Better duplicate messaging for email/empId
- Retrieve page uses only `empId` search + `Show All Records` table

## Build and deploy
```bash
cd /Users/sampanna/Documents/office-ems-fresh
mvn clean package

pkill -f "org.apache.catalina.startup.Bootstrap" || true
pkill -f "catalina" || true

sudo rm -rf /opt/homebrew/opt/tomcat/libexec/webapps/officefresh
sudo rm -f /opt/homebrew/opt/tomcat/libexec/webapps/officefresh.war
sudo cp /Users/sampanna/Documents/office-ems-fresh/target/officefresh.war /opt/homebrew/opt/tomcat/libexec/webapps/

catalina run
```

Open:
- `http://localhost:8080/officefresh/signup.html`

## SQLite file
The app writes to:
`/Users/sampanna/Documents/office-ems-fresh/office_ems_fresh.db`

Check data:
```bash
sqlite3 /Users/sampanna/Documents/office-ems-fresh/office_ems_fresh.db
```

Then:
```sql
.tables
.mode column
.headers on
SELECT * FROM user_accounts;
SELECT * FROM signin_logs;
SELECT * FROM employee_records;
```
