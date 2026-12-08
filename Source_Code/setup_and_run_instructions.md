# Setup & Execution Guide: Student Management System

## Software Requirements
1. **Java Development Kit (JDK) 17 or higher (JDK 21 LTS recommended)**
   * Download: Oracle JDK or Eclipse Temurin (OpenJDK) - https://adoptium.net/
   * Verify in terminal / command prompt:
     `java -version` and `javac -version`
2. **JavaFX SDK (Version 17 or 21, matching your JDK version)**
   * Since Java 11, JavaFX must be downloaded separately: https://gluonhq.com/products/javafx/
   * Extract the .zip to a permanent folder (e.g., `C:\javafx-sdk-21` on Windows or `/usr/local/javafx-sdk-21` on Linux/macOS).
3. **Code Editor or IDE (choose one)**
   * IntelliJ IDEA Community Edition (recommended), Eclipse IDE for Java Developers, or Visual Studio Code with Extension Pack for Java.

## Project Directory Setup
Create a folder named `StudentManagement` with the two Java source files:

```
StudentManagement/
├── Student.java
└── StudentManagementApp.java
```
*(`students.csv` is created automatically in this folder the first time you add a student. A sample `students.csv` is provided for demonstration; delete it to start with an empty list.)*

## Running the Project (Method A: Command Line / Terminal)
**Step 1:** Open Terminal / Command Prompt and go to the project folder:
`cd path/to/StudentManagement`

**Step 2: Compile** (replace the path with the `lib` folder of your JavaFX SDK)

Windows (Command Prompt / PowerShell):
```
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls Student.java StudentManagementApp.java
```
Linux / macOS:
```
javac --module-path /usr/local/javafx-sdk-21/lib --add-modules javafx.controls Student.java StudentManagementApp.java
```

**Step 3: Run**

Windows:
```
java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls StudentManagementApp
```
Linux / macOS:
```
java --module-path /usr/local/javafx-sdk-21/lib --add-modules javafx.controls StudentManagementApp
```

## Running the Project (Using IntelliJ IDEA)
1. Click **New Project** -> select **Java** (do not select the Maven/Gradle JavaFX template).
2. Copy `Student.java` and `StudentManagementApp.java` into the `src` folder.
3. Add the JavaFX library: **File -> Project Structure -> Libraries -> + (Add) -> Java**, browse to the JavaFX SDK `lib` folder and click **OK**.
4. Configure VM options: **Run -> Edit Configurations -> Modify options -> Add VM options**, then paste (update the path):
   `--module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls`
5. Click **Apply -> OK**, then press the green **Run** button on `StudentManagementApp.java`.
   *(Note: students.csv is created in the project root folder when you run from IntelliJ.)*
