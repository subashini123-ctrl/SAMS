# Attendance Management System

A **Java Spring Boot** web application for managing student attendance in colleges. Teachers can manage students, courses, and mark attendance. Students can log in and view their attendance in a calendar view.

---

## How to Run

### Prerequisites (install these first)

1. **Java 17 or higher** - [Download here](https://adoptium.net/)
2. **Maven** - [Download here](https://maven.apache.org/download.cgi)
3. **Git** (optional) - [Download here](https://git-scm.com/)

### Steps

```bash
# 1. Open a terminal/command prompt in the project folder
cd attendance-management

# 2. Build and run the project
mvn spring-boot:run
```

Wait for the output to show "Started AttendanceManagementApplication". Then open your browser and go to:

**http://localhost:8080**

### Demo Login Credentials

| Role    | Username | Password     |
|---------|----------|--------------|
| Teacher | teacher  | teacher123   |
| Student | alice    | student123   |
| Student | bob      | student123   |
| Student | charlie  | student123   |

---

## What This Project Does

This is a **college attendance management system** with two user roles:

### Teacher Role
- **Dashboard** - See total students, courses, attendance records at a glance
- **Manage Students** - Add, edit, delete student profiles (name, roll number, email, department)
- **Manage Courses** - Add, edit, delete courses (course code, name, instructor)
- **Mark Attendance** - Select a student + course and mark them Present/Absent
- **View Attendance** - Filter attendance records by course and date
- **Student Reports** - Click "Report" on any student to see all their attendance records

### Student Role
- **Dashboard with Calendar** - See your attendance as a color-coded calendar
  - Green = Present
  - Red = Absent
  - Gray = No record
- **Stats** - See your present count, absent count, and attendance percentage for the current month
- **Navigation** - Use Prev/Next buttons to browse different months
- **Records Table** - See all attendance entries for the selected month

### Tech Stack

| Technology       | Purpose                           |
|------------------|-----------------------------------|
| Java 17          | Programming language              |
| Spring Boot 3.2  | Web framework                     |
| Spring MVC       | Handles web pages (Controllers)   |
| Spring Data JPA  | Database access (Repositories)    |
| Spring Security  | Login/authentication              |
| Thymeleaf        | HTML template engine              |
| H2 Database      | In-memory database (auto-resets)  |
| Bootstrap 5      | CSS styling for the UI            |

---

## File Structure and Explanation

Below is every file in the project, explained simply so students can understand the purpose of each one.

```
attendance-management/
|
|-- pom.xml                          # Maven config file - lists all dependencies (Spring Boot, JPA, etc.)
|
|-- src/
    |
    |-- main/
        |
        |-- java/com/attendance/
        |   |
        |   |-- AttendanceManagementApplication.java
        |   |       # Main class - this is the entry point. Run this to start the app.
        |   |
        |   |-- config/
        |   |   |-- DataInitializer.java
        |   |   |       # Runs at startup. Creates demo data (3 students, 3 courses, 4 users).
        |   |   |       # Without this, the database would be empty.
        |   |   |
        |   |   |-- SecurityConfig.java
        |   |           # Security settings. Defines:
        |   |           # - Which pages need login (most pages)
        |   |           # - Teacher-only pages (students, courses, attendance)
        |   |           # - Student-only pages (student dashboard)
        |   |           # - Password encryption
        |   |
        |   |-- model/
        |   |   |-- Student.java
        |   |   |       # Student entity (database table: students).
        |   |   |       # Fields: id, name, email, rollNumber, department.
        |   |   |       # Has a list of Attendance records (one student has MANY attendances).
        |   |   |
        |   |   |-- Course.java
        |   |   |       # Course entity (database table: courses).
        |   |   |       # Fields: id, code, name, instructor.
        |   |   |       # Has a list of Attendance records (one course has MANY attendances).
        |   |   |
        |   |   |-- Attendance.java
        |   |   |       # Attendance entity (database table: attendances).
        |   |   |       # Fields: id, student (link), course (link), date, present, checkInTime.
        |   |   |       # Links to both Student and Course (Many-to-One relationship).
        |   |   |
        |   |   |-- User.java
        |   |           # User entity (database table: users) - for login.
        |   |           # Fields: id, username, password, role (TEACHER/STUDENT).
        |   |           # Students have a link to their Student profile.
        |   |
        |   |-- repository/
        |   |   |-- StudentRepository.java
        |   |   |       # Interface that talks to the "students" database table.
        |   |   |       # Provides methods like findAll(), findById(), save(), delete().
        |   |   |
        |   |   |-- CourseRepository.java
        |   |   |       # Interface that talks to the "courses" database table.
        |   |   |
        |   |   |-- AttendanceRepository.java
        |   |   |       # Interface that talks to the "attendances" database table.
        |   |   |       # Has custom queries: findByStudent, findByCourse, findByDateBetween, etc.
        |   |   |
        |   |   |-- UserRepository.java
        |   |           # Interface that talks to the "users" database table.
        |   |           # Has custom query: findByUsername() for login.
        |   |
        |   |-- service/
        |   |   |-- StudentService.java
        |   |   |       # Business logic layer for students.
        |   |   |       # Calls StudentRepository methods. Controllers call this, not the repo directly.
        |   |   |
        |   |   |-- CourseService.java
        |   |   |       # Business logic layer for courses.
        |   |   |
        |   |   |-- AttendanceService.java
        |   |   |       # Business logic layer for attendance.
        |   |   |       # Has methods: markAttendance(), getAttendanceByMonth(), getPercentage(), etc.
        |   |   |
        |   |   |-- CustomUserDetailsService.java
        |   |           # Handles login - Spring Security calls this to load user from database
        |   |           # and verify the password.
        |   |
        |   |-- controller/
        |       |-- HomeController.java
        |       |       # Handles "/" (home page) and "/dashboard" redirect.
        |       |       # After login, redirects teachers/students to their respective dashboards.
        |       |
        |       |-- StudentController.java
        |       |       # Handles "/students" pages (list, add, edit, delete students).
        |       |       # Only TEACHER role can access these.
        |       |
        |       |-- CourseController.java
        |       |       # Handles "/courses" pages (list, add, edit, delete courses).
        |       |       # Only TEACHER role can access these.
        |       |
        |       |-- AttendanceController.java
        |       |       # Handles "/attendance" pages (mark attendance, view attendance, student reports).
        |       |       # Only TEACHER role can access these.
        |       |
        |       |-- TeacherController.java
        |       |       # Handles "/teacher/dashboard" - the teacher's main page after login.
        |       |       # Shows total students, courses, records + lists all students and courses.
        |       |
        |       |-- StudentDashboardController.java
        |               # Handles "/student/dashboard" - the student's main page after login.
        |               # Calculates calendar data (which days were present/absent) and shows stats.
        |
        |-- resources/
            |
            |-- application.properties
            |       # Configuration file: sets port (8080), database (H2 in-memory),
            |       # JPA settings, Thymeleaf settings.
            |
            |-- static/css/
            |   |-- style.css
            |           # Custom CSS styles for the whole application.
            |           # Includes card styles, calendar grid styles, and button styles.
            |
            |-- templates/
                |-- index.html
                |       # Landing/home page. Shows a welcome message and a "Sign In" button.
                |
                |-- login.html
                |       # Login page. Has username/password form. Shows demo credentials.
                |
                |-- teacher-dashboard.html
                |       # Teacher dashboard. Shows stats cards + tables with all students and courses.
                |
                |-- student-dashboard.html
                |       # Student dashboard. Shows:
                |       # - Attendance stats (present, absent, percentage)
                |       # - Calendar view (green = present, red = absent, gray = no class)
                |       # - Month navigation (prev/next)
                |       # - Table of attendance records for the month
                |
                |-- students.html
                |       # List of all students in a table (teacher only).
                |
                |-- add-student.html
                |       # Form to add or edit a student.
                |
                |-- courses.html
                |       # List of all courses in a table (teacher only).
                |
                |-- add-course.html
                |       # Form to add or edit a course.
                |
                |-- attendance.html
                |       # Form for teacher to mark a student Present/Absent for a course.
                |
                |-- view-attendance.html
                |       # Page to filter and view attendance records by course and date.
                |
                |-- student-report.html
                |       # Shows all attendance records for a single student (teacher views this).
```

---

## How It All Works Together (Flow)

### Login Flow
```
Browser -> Home Page (/)
        -> Click "Sign In" -> Login Page (/login)
        -> Enter credentials -> Spring Security checks username/password
        -> Redirects to /dashboard
        -> HomeController checks role:
           - TEACHER -> redirect to /teacher/dashboard
           - STUDENT -> redirect to /student/dashboard
```

### Mark Attendance Flow (Teacher)
```
Teacher clicks "Mark Attendance" -> /attendance (AttendanceController)
        -> Selects student, course, and status (Present/Absent)
        -> Form submits to /attendance/mark (POST)
        -> AttendanceService.markAttendance() creates a new Attendance record
        -> Saved to the H2 database
        -> Redirects back to the attendance page
```

### Student Calendar Flow
```
Student logs in -> /student/dashboard (StudentDashboardController)
        -> Controller finds the logged-in user's Student profile
        -> Calls AttendanceService.getStudentAttendanceByMonth(studentId, year, month)
        -> Gets all attendance records for that month
        -> Creates a map: dayOfMonth -> isPresent (for the calendar)
        -> Calculates stats: present count, absent count, percentage
        -> Renders student-dashboard.html with calendar grid
```

---

## Database

The app uses **H2 in-memory database**. This means:

- Data is stored in RAM, not on disk
- **Every time you restart the app, all data is reset** to the demo data
- You can access the H2 console at: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:attendancedb`
  - Username: `sa`
  - Password: (leave blank)

To switch to MySQL/PostgreSQL, change `application.properties` datasource settings.

---

## Common Commands

| Command                  | What It Does                          |
|--------------------------|---------------------------------------|
| `mvn spring-boot:run`    | Build and run the application         |
| `mvn clean`              | Delete compiled files and start fresh |
| `mvn test`               | Run tests                             |
| `mvn package`            | Create a .jar file to deploy          |

---

## Project Architecture (MVC Pattern)

This project follows the **Model-View-Controller (MVC)** design pattern:

```
Browser (User)
    |
    v
[Controller]  <--> [Service]  <--> [Repository]  <--> [Database (H2)]
    |
    v
[View (Thymeleaf HTML)]
```

- **Model** (`model/` folder) - Java classes that represent database tables
- **View** (`templates/` folder) - HTML pages that the user sees
- **Controller** (`controller/` folder) - Handles requests, talks to Service, returns Views
- **Service** (`service/` folder) - Business logic between Controller and Repository
- **Repository** (`repository/` folder) - Direct database operations

---

## Need Help?

If you get stuck:

1. Make sure Java 17+ is installed: `java -version`
2. Make sure Maven is installed: `mvn -version`
3. Try `mvn clean` then `mvn spring-boot:run` again
4. Check the terminal for error messages
5. Make sure no other program is using port 8080
