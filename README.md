# 🎓 Student Management System (Java + JavaFX)

A desktop application to manage student records, built with **Java** and **JavaFX**. All data is stored with **Java File I/O** in a CSV file, so **no database is needed**.

> Micro Project – *Object Oriented Programming in Java* | II Year B.Tech, I Semester | Vasireddy Venkatadri International Technological University | 2026-27

---

## ✨ Features

- **Add students:** roll number, name, department, year, email and CGPA
- **View records** in a sortable table (click any column header to sort)
- **Update** a record by selecting its row, editing the form and clicking *Update Selected*
- **Delete** a record, with a Yes/No confirmation dialog
- **Live search** by name or roll number
- **Department filter** to show only one department
- **Input validation:** empty fields, wrong email format, CGPA outside 0–10, non-numeric CGPA and duplicate roll numbers
- **Academic summary bar:** total students, average CGPA and topper
- **Low-CGPA alert:** the summary turns red when any student's CGPA is below 5.0
- **Export report** to `student_report.txt`
- **Permanent storage** in `students.csv` (created automatically)

## 🛠️ Technologies Used

| Item | Details |
|------|---------|
| Language | Java (JDK 17 or higher, JDK 21 recommended) |
| GUI | JavaFX (`javafx.controls`) |
| Storage | Java File I/O (`java.nio.file`, `BufferedReader`, `BufferedWriter`) – CSV file |
| Database | None |

## 📁 Repository Structure

```
├── Source_Code/
│   ├── Student.java                  # Data model + CSV conversion
│   ├── StudentManagementApp.java     # JavaFX UI, validation, file handling
│   ├── students.csv                  # Sample data (6 records)
│   └── setup_and_run_instructions.md # Detailed setup guide
├── Report/
│   └── Student_Management_System_Project_Report.pdf
├── PPT/
│   └── JavaFX_Student Management System.pptx
├── Screenshots/                      # Application screenshots
└── README.md
```

## 🚀 How to Run

### 1. Requirements
- **JDK 17 or higher** – check with `java -version` and `javac -version`
- **JavaFX SDK 17 or 21** – download from <https://gluonhq.com/products/javafx/> and extract it (for example to `C:\javafx-sdk-21`)

### 2. Download the code
Download this repository (**Code ▸ Download ZIP**) and extract it, or clone it:
```bash
git clone <this-repository-url>
cd <repository-folder>/Source_Code
```

### 3. Compile and run
Open a terminal inside the `Source_Code` folder (so `students.csv` is found).

**Windows**
```bash
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls Student.java StudentManagementApp.java
java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls StudentManagementApp
```

**Linux / macOS**
```bash
javac --module-path /usr/local/javafx-sdk-21/lib --add-modules javafx.controls Student.java StudentManagementApp.java
java --module-path /usr/local/javafx-sdk-21/lib --add-modules javafx.controls StudentManagementApp
```

> **IntelliJ IDEA:** create a Java project, copy both `.java` files into `src`, add the JavaFX `lib` folder under *File ▸ Project Structure ▸ Libraries*, then add `--module-path "<path>\lib" --add-modules javafx.controls` as VM options and run `StudentManagementApp`. Full steps are in [`setup_and_run_instructions.md`](Source_Code/setup_and_run_instructions.md).

## 💾 Data File Format

Each line of `students.csv` stores one student:

```
rollNo,name,department,year,email,cgpa
24A91A0501,Arjun Mehta,CSE,II,arjun.mehta@example.com,8.6
```

The sample file is only for demonstration. Delete it to start with an empty list; the app creates a new one when you add a student.

## 🖼️ Screenshots

| | |
|---|---|
| **Main window** – records loaded, low-CGPA alert | **Adding a student** |
| ![Main window](Screenshots/01_main_window.png) | ![Add student](Screenshots/02_add_student.png) |
| **Selecting a record to update** | **Filter by department** |
| ![Select for update](Screenshots/03_select_for_update.png) | ![Department filter](Screenshots/04_department_filter.png) |
| **Validation error** | **Delete confirmation** |
| ![Validation error](Screenshots/05_validation_error.png) | ![Delete confirmation](Screenshots/06_delete_confirmation.png) |

**Summary bar after deleting the low-CGPA student (alert clears):**

![Summary after delete](Screenshots/07_summary_after_delete.png)

## ✅ Testing

15 functional test cases were executed on the running application, covering startup loading, input validation (empty fields, invalid email, invalid and out-of-range CGPA, duplicate roll number), add, search, filter, update, delete, the low-CGPA alert and report export. The full table is in the project report.

## 📄 Documentation

- 📘 [Project Report (PDF)](Report/Student_Management_System_Project_Report.pdf) – certificate, index, abstract, implementation, source code, screenshots and test cases
- 📊 [Project Presentation (PPT)](PPT/JavaFX_Student%20Management%20System.pptx)

## 👥 Team

| Name | Roll Number |
|------|-------------|
| Daggubati Mani Venkata Vinay Kumar | 2025DCSBT10230 |
| Dandamudi Sandeep Daniel | 2025DCSBT10237 |
| Dhulipalla Renu Babu | 2025DCSBT10240 |
| Shaik Asif Ahmed | 2025DCSBT10241 |
| Shaik Chand Basha | 2025DCSBT10244 |

**Under the guidance of:** Mr. K. Mohan Krishna

## 🔮 Future Scope

- Attendance and marks modules
- Login authentication
- Import of student records from an existing CSV file
- Charts of department-wise performance
