# ILIFE ACADEMY – Student Management Website

Spring Boot 3 · Thymeleaf · Bootstrap 5 · MySQL · Java 17

## Run it
1. Install Java 17+, Maven and MySQL.
2. Open `src/main/resources/application.properties` and set your MySQL `username` and `password`.
   The `student_db` database is created automatically.
3. Set your college name, tagline, address, phone and email in the `college.*` lines of the same file.
   Replace `static/images/logo.svg` with your own logo (keep the file name).
4. From this folder run:
   ```
   mvn spring-boot:run
   ```
5. Open http://localhost:8080

## Security
- Sign-in uses Spring Security with BCrypt-hashed passwords and CSRF protection on every form.
- The first admin is created on first run from `app.admin.email` and `app.admin.password` in
  `application.properties`. Sign in with them, then change the password there before going live.
- `/register` creates a **Staff** account that stays pending until an admin approves it under **Admin**.
- Public: Home, course, Admission, Contact us, Login, Register.
  Staff and admin: Dashboard, Students, Departments, Messages. Admin only: `/admin`.
- 5 wrong passwords lock that email for 15 minutes. Disabling an account signs the person out at once.

## Contact form email
Set `spring.mail.username`, `spring.mail.password` and `college.admin-email` in `application.properties`.
For Gmail use an App password (needs 2-step verification), not your normal password.
Every message is also saved to MySQL and shown under **Messages** in the staff portal, so nothing is lost if email fails.

Sample departments and six students are added on the first run only (`config/DataSeeder.java`).
Delete that class if you want to start with an empty database.

## Pages
| URL | What it does |
|-----|--------------|
| `/` | Home: carousel under the navbar, quick links, enrolment numbers |
| `/course` | Sample timetable and notices (edit the template rows) |
| `/admission` | Admission steps, eligibility, documents |
| `/contact` | Address, phone, email, map and a message form that emails the admin |
| `/dashboard` | Staff dashboard: totals, department bars, latest admissions |
| `/students` | Search, filter by department, paginate, view, edit, delete |
| `/students/new` | Add a student with validation |
| `/students/{id}` | Student profile |
| `/departments` | Add and delete departments |
| `/login`, `/register` | Sign in; request an account (needs admin approval) |
| `/admin` | Admin only: approve, disable, promote and delete accounts |
| `/messages` | Staff list of Contact us messages, with a Reply button |

## Structure
```
src/main/java/com/campus/studentmanagement
  entity/        Student, Department
  repository/    StudentRepository, DepartmentRepository
  controller/    DashboardController, StudentController, DepartmentController
  config/        DataSeeder
src/main/resources
  templates/     fragments/layout.html, dashboard, students/*, departments/*
  static/        css/style.css, js/app.js
```

## Local secrets
`application.properties` holds placeholders only. Create `src/main/resources/application-local.properties`
(ignored by Git) with your real values:
```
spring.datasource.password=...
spring.mail.password=...
app.admin.password=...
```
