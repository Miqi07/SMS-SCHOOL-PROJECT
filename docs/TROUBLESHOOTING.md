# Maven & Spring Boot Troubleshooting Guide (Windows PowerShell)

A quick reference guide for resolving Maven Wrapper (`mvnw.cmd`) and `JAVA_HOME` errors in Windows PowerShell, along with everyday Spring Boot commands.

---

## 1. Error: `The term 'mvn' is not recognized...`

### Cause
Windows cannot find a global Maven installation in your system `PATH`.

### Solution
Always use the project's built-in **Maven Wrapper (`.\mvnw.cmd`)** instead of `mvn` when working inside a Java project directory:

```powershell
.\mvnw.cmd clean compile
```

> **Tip:** Type `.\mvnw` and press **Tab** in PowerShell to auto-complete the command.

---

## 2. Error: `The JAVA_HOME environment variable is not defined correctly...`

### Cause
`JAVA_HOME` is either missing or pointing to the wrong Java version for your project.

### Solution

#### Step 1: Check what Java version the project needs
Run this in your project root folder to inspect `pom.xml`:

```powershell
Select-String -Path .\pom.xml -Pattern "java.version|source|target"
```

#### Step 2: Find installed JDK folders on your machine
Run this in PowerShell to list available JDKs (ignore folders starting with a dot `.` or ending in `.intellij`):

```powershell
Get-ChildItem -Path "\$env:USERPROFILE\.jdks", "C:\Program Files\Java", "C:\Program Files\Eclipse Adoptium" -ErrorAction SilentlyContinue | Select-Object FullName
```

#### Step 3: Set `JAVA_HOME` (Temporarily & Permanently)
Copy the matching JDK folder path (do **not** include `\bin` at the end) and run:

```powershell
# 1. Apply to the current PowerShell session immediately
\$env:JAVA_HOME = "C:\Users\DELL\.jdks\temurin-21.0.12.1-1"

# 2. Save permanently to Windows User environment variables
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Users\DELL\.jdks\temurin-21.0.12.1-1", "User")
```

> **Note:** Replace the path above if your `pom.xml` requires a different version (such as Java 17 or Java 25).

#### Step 4: Verify and Build
Run the Maven Wrapper again:

```powershell
.\mvnw.cmd clean compile
```

> **Important:** Restart any open terminals or IntelliJ IDEA windows so they pick up the new permanent `JAVA_HOME` setting.

---

## 3. Common Maven & Spring Boot Cheat Sheet

| Task | PowerShell Command | Description |
| :--- | :--- | :--- |
| **Clean & Compile** | `.\mvnw.cmd clean compile` | Deletes old build files (`target/`) and compiles the source code. |
| **Run Spring Boot App** | `.\mvnw.cmd spring-boot:run` | Starts your Spring Boot application directly from the terminal. |
| **Run Unit Tests** | `.\mvnw.cmd test` | Executes all unit tests in `src/test/java`. |
| **Package JAR/WAR** | `.\mvnw.cmd clean package` | Builds an executable `.jar` or `.war` file inside `target/`. |
| **Build Without Tests** | `.\mvnw.cmd clean package -DskipTests` | Packages the application while skipping test execution. |
| **Check Maven & Java Version** | `.\mvnw.cmd -v` | Confirms which Maven and JDK version the wrapper is using. |
