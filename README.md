# 🎓 QuizMaster — Quiz Management System

A robust, modern **Java OOP Quiz Management System** built with a custom-themed dark Swing GUI. The project is designed with strict adherence to Object-Oriented Programming principles and persists data using file-based storage.

**GitHub Repository:** [https://github.com/muhammadzain-nu/Quiz-Management-System](https://github.com/muhammadzain-nu/Quiz-Management-System)

---

## ✨ Features

### 🔐 Authentication & Roles
- **Dual-role Authentication**: Supports both **Administrators** and **Students** with specific view access.
- **Student Registration**: In-app registration for new student accounts.
- **Input Validation**: Custom exceptions and validation logic for credentials.

### 🛡️ Admin Portal
- **Manage Questions**: CRUD operations (Add, Edit, Delete, View) for questions with custom dialog configs.
- **Manage Students**: View registered students and delete student records along with their history.
- **Real-Time Analytics**: Visual cards tracking total quiz attempts, overall student average, and top scores.
- **Results Ledger**: View all quiz logs in a sortable JTable showing student IDs, percentages, dates, and color-coded letter grades.

### 📖 Student Portal
- **Dashboard Overview**: Access personal stats cards (Best Score, Total Quizzes Taken, Running Average).
- **Configure Quiz**: Dialog to select the number of questions and filter by categories.
- **Quiz Interface**: A premium layout displaying one question at a time, a progress bar, navigation buttons, and a confirm-submit dialogue.
- **Detailed Review**: Post-quiz breakdown in a tabular format showing question texts, selected answers, correct answers, and highlighted results (Correct/Wrong).

---

## 🛠️ System Architecture & OOP Principles

This project serves as a showcase of core **Object-Oriented Programming (OOP)** pillars:

1. **Encapsulation**: Private fields protected with public getter/setter accessors across all model classes (`User`, `Question`, `QuizResult`).
2. **Inheritance**: 
   - Abstract base class `User` is extended by `Admin` and `Student` to inherit profile details.
3. **Abstraction & Polymorphism**: 
   - `Manageable` interface dictates standard CRUD operations (`add()`, `update()`, `delete()`, `viewAll()`).
   - Implemented differently by `QuestionManager`, `UserManager`, and `ResultManager` to support polymorphism.
4. **File Persistence**: Delegated to `FileManager` for text-based storage (`users.txt`, `questions.txt`, `results.txt`).

---

## 📁 Project Structure

```
"quiz management system"/
│
├── Main.java                        # Application entry point & seeds data
├── data/                            # Text file database files
│   ├── users.txt
│   ├── questions.txt
│   └── results.txt
│
├── exceptions/                      # Custom application exceptions
│   ├── InvalidLoginException.java
│   └── QuestionNotFoundException.java
│
├── interfaces/
│   └── Manageable.java              # CRUD behavior interface contract
│
├── model/                           # Encapsulated data models
│   ├── User.java (Abstract)
│   ├── Admin.java
│   ├── Student.java
│   ├── Question.java
│   └── QuizResult.java
│
├── manager/                         # Business logic and file CRUD delegation
│   ├── UserManager.java
│   ├── QuestionManager.java
│   └── ResultManager.java
│
├── engine/
│   └── QuizEngine.java              # Logic controller for quiz flows
│
├── gui/                             # Premium dark-themed Swing components
│   ├── UITheme.java                 # Centralized design system (Colors, Buttons, Cards)
│   ├── LoginFrame.java              # Authentication gateway
│   ├── RegisterFrame.java           # Student registration JDialog
│   ├── AdminDashboard.java          # Tabbed admin workspace
│   ├── StudentDashboard.java        # Student portal, stats & history
│   └── QuizFrame.java               # Active quiz session & review
│
└── out/                             # Compiled Java class binaries
```

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)**: Version 17 or higher is recommended.

### Compilation
Compile the entire project from the root folder of the project using:
```bash
javac -d out -sourcepath . model\*.java interfaces\*.java exceptions\*.java util\*.java manager\*.java engine\*.java gui\*.java Main.java
```

### Execution
Run the compiled byte-code with:
```bash
java -cp out Main
```

---

## 🔑 Test Credentials

The system seeds demo data automatically on first launch if the database files are empty:

* **Administrator**:
  * **Username**: `admin`
  * **Password**: `admin123`

* **Students**:
  * **Username**: `alice` | **Password**: `pass1`
  * **Username**: `bob`   | **Password**: `pass2`
