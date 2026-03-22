# College Time Table & Event Management System

A Java Swing desktop application with MySQL backend for managing college class schedules and events.

## 📋 Prerequisites

1. **JDK 8 or higher** — [Download](https://www.oracle.com/java/technologies/downloads/)
2. **MySQL Server 8.0+** — [Download](https://dev.mysql.com/downloads/mysql/)
3. **MySQL Connector/J (JDBC Driver)** — [Download](https://dev.mysql.com/downloads/connector/j/)
   - Download the **Platform Independent** ZIP
   - Extract and copy `mysql-connector-j-X.X.XX.jar` into the `lib/` folder of this project

## 🗄️ Database Setup

1. Open **MySQL Workbench** (or any MySQL client)
2. Run the `database_schema.sql` file:
   ```sql
   SOURCE C:/Jayesh/Java/CollegeManagementSystem/database_schema.sql;
   ```
   Or open the file in MySQL Workbench and execute it.

3. This creates the `college_mgmt` database with all tables and sample data.

## ⚙️ Configuration

If your MySQL credentials differ from the defaults, edit `src/db/DBConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/college_mgmt";
private static final String USER = "root";
private static final String PASSWORD = "";  // Set your MySQL password here
```

## 🚀 Compile & Run

Open a terminal in the project root directory (`CollegeManagementSystem/`):

### Compile:
```bash
javac -cp "lib/*" -d out src/Main.java src/db/*.java src/model/*.java src/dao/*.java src/ui/*.java src/ui/panels/*.java
```

### Run:
```bash
java -cp "out;lib/*" Main
```

> **Note:** On Linux/Mac, use `:` instead of `;` in the classpath:
> ```bash
> java -cp "out:lib/*" Main
> ```

## 🔐 Default Login Credentials

| Role    | Username  | Password  |
|---------|-----------|-----------|
| Admin   | admin     | admin123  |
| Student | student1  | pass123   |
| Student | student2  | pass123   |
| Faculty | faculty1  | pass123   |
| Faculty | faculty2  | pass123   |

## 📁 Project Structure

```
CollegeManagementSystem/
├── database_schema.sql       # MySQL schema + sample data
├── README.md                 # This file
├── lib/                      # Place mysql-connector-j JAR here
└── src/
    ├── Main.java             # Entry point
    ├── db/
    │   └── DBConnection.java # JDBC connection singleton
    ├── model/                # POJO data classes
    │   ├── User.java
    │   ├── Student.java
    │   ├── Faculty.java
    │   ├── Subject.java
    │   ├── Timetable.java
    │   └── Event.java
    ├── dao/                  # Database access layer
    │   ├── UserDAO.java
    │   ├── StudentDAO.java
    │   ├── FacultyDAO.java
    │   ├── SubjectDAO.java
    │   ├── TimetableDAO.java
    │   └── EventDAO.java
    └── ui/                   # Swing GUI
        ├── LoginFrame.java
        ├── AdminDashboard.java
        ├── StudentDashboard.java
        ├── FacultyDashboard.java
        └── panels/
            ├── ManageStudentsPanel.java
            ├── ManageFacultyPanel.java
            ├── ManageSubjectsPanel.java
            ├── ManageTimetablePanel.java
            ├── ManageEventsPanel.java
            ├── ViewTimetablePanel.java
            └── ViewEventsPanel.java
```

## ✨ Features

- **Role-based Authentication** — Admin, Student, Faculty logins
- **Admin Panel** — Full CRUD for students, faculty, subjects, timetable, and events
- **Timetable Conflict Detection** — Prevents teacher and room overlaps
- **Student Portal** — View class timetable and upcoming events
- **Faculty Portal** — View teaching schedule and events
- **Day/Class Filtering** — Filter timetable by day and class
- **Event Categories** — Academic, Cultural, Sports, Workshop, Seminar
- **Clean UI** — Polished Swing interface with sidebar navigation

## 🛠️ Technologies Used

- Java (JDK 8+)
- Java Swing (GUI)
- MySQL 8.0 (Database)
- JDBC (Database connectivity)
