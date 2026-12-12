# Campus-Placement-Management-System
Java JDBC based Campus Placement Management System using MySQL


## 1. Project Overview

The Campus Placement Management System is a console-based Java application developed to simplify and manage campus placement activities.

The application uses Java, JDBC, and MySQL to manage student registration, academic details, skills, job postings, placement applications, and application statuses.

## 2. Key Features

### Student Module
- Register student details.
- Store semester-wise academic marks.
- Store student skills.
- View personal profile.
- View available job opportunities.
- Apply for eligible jobs.
- Track application status.

### Admin Module
- View registered students.
- Add new job opportunities.
- View available jobs.
- View all student applications.
- Update application status.
- Generate placement reports.

### Additional Features
- Job eligibility checking based on academic average.
- Duplicate application prevention.
- Application status management.
- JDBC transaction management.
- Database validation and constraints.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| JDBC | Database connectivity |
| MySQL 8.x | Database management |
| MySQL Connector/J | JDBC driver |
| IntelliJ IDEA | Development environment |
| Git | Version control |
| GitHub | Source code hosting |

## 4. Database Design

Database Name: `campus_placement_db`

The project uses the following tables:

1. `students` – Stores student personal and academic information.
2. `student_semester_marks` – Stores semester-wise marks.
3. `student_skills` – Stores student technical skills.
4. `jobs` – Stores job opportunities and eligibility criteria.
5. `job_applications` – Stores student job applications and their statuses.

## 5. Project Setup and Execution

### Prerequisites
- Install JDK 21.
- Install MySQL 8.x.
- Install IntelliJ IDEA.
- Add MySQL Connector/J to the project libraries.

### Database Setup
1. Start the MySQL server.
2. Create the database named `campus_placement_db`.
3. Create the required tables using the project's SQL schema.
4. Configure the database connection in `Main.java`.

### Environment Variable

Set the following environment variable in IntelliJ Run Configuration:

`DB_PASSWORD=your_mysql_password`

Replace `your_mysql_password` with your actual MySQL password.

Do not upload database passwords or other secrets to GitHub.

### Run the Application

1. Open the project in IntelliJ IDEA.
2. Open `Main.java` inside `com.codegnan.app.cpms`.
3. Verify the MySQL Connector/J library is configured.
4. Set the `DB_PASSWORD` environment variable.
5. Run the `Main` class.

The Campus Placement Management System main menu will appear in the console.

## 6. JDBC and Database Concepts Used

- JDBC Connection
- DriverManager
- PreparedStatement
- ResultSet
- Generated Keys
- Batch Processing
- Transactions
- Commit and Rollback
- Try-with-resources
- Primary Keys and Foreign Keys
- Unique and Check Constraints

## 7. Application Workflow

1. Start the application.
2. Register student details.
3. Admin views registered students.
4. Admin adds job opportunities.
5. Students view available jobs.
6. Students apply for eligible jobs.
7. Admin reviews applications and updates statuses.
8. Students track their application status.

## 8. Team Member Contributions

**Project Type:** Individual Project

**Contributor:** Mahalakshmi Chadalawada

**Contribution:**
- Project design and implementation.
- Java application development.
- JDBC database connectivity.
- MySQL database design.
- Student and admin module implementation.
- Testing and GitHub repository management.

## 9. Future Enhancements

- Web-based user interface.
- Secure user authentication.
- Email notifications.
- Placement analytics dashboard.
- Resume upload and management.

---

**Project:** Campus Placement Management System  
**Domain:** Java Full Stack / Database Management  
**Repository:** GitHub
