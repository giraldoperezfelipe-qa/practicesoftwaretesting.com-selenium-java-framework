# Practice Software Testing – Selenium Java Framework

An end-to-end test automation framework built with **Java**, **Selenium WebDriver**, **JUnit**, and **Maven** targeting the [Practice Software Testing](https://practicesoftwaretesting.com/) demo e-commerce application.

Note: Two falling scenarios exist in purpose. These scenarios are indeed bugs! 
<img width="1816" height="468" alt="image" src="https://github.com/user-attachments/assets/6906b737-7b9b-4b50-b1bd-9c018933eda7" />
<img width="1916" height="871" alt="image" src="https://github.com/user-attachments/assets/77c5214d-8293-43ca-b0ee-3bf906a138eb" />


## 🚀 Features

1. **Page Object Model (POM):** Modular, maintainable page classes with centralized element locators and reusable actions.
2. **Data-Driven Testing:** Externalized test data handling and parameterized test execution.
3. **API-Assisted Setup:** Session/token handling to speed up test execution and isolate UI test scenarios.
4. **Allure Reporting:** Rich test execution reports with automated failure screenshots.

## 🛠️ Prerequisites

Make sure the following tools are installed and configured on your machine:

1. **Java JDK (version 17 or higher — e.g., Java 21 / 25):**
   - Download and install the JDK.
   - Set the `JAVA_HOME` environment variable pointing to your JDK installation directory (e.g., `C:\Program Files\Java\jdk-25`) and add `%JAVA_HOME%\bin` to your `Path`.

2. **Apache Maven:**
   - Download and extract Apache Maven (e.g., to `C:\Tools\apache-maven-3.10.2`).
   - Configure `MAVEN_HOME` and add it to your user `Path` in **PowerShell**:

     ```powershell
     [Environment]::SetEnvironmentVariable("MAVEN_HOME", "C:\Tools\apache-maven-3.10.2", "User")
     $currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
     [Environment]::SetEnvironmentVariable("Path", "$currentPath;%MAVEN_HOME%\bin", "User")
     ```

   - Restart your terminal and verify both installations:

     ```powershell
     java -version
     mvn -version
     ```

3. **Java-Compatible IDE:**
   - **IntelliJ IDEA** (recommended)
   - **Eclipse**
   - **Visual Studio Code** with the **Extension Pack for Java**

4. **Allure Commandline** *(required to view HTML reports)*:
   - Install via Node.js/npm (or Scoop/Homebrew):

     ```bash
     npm install -g allure-commandline
     ```

## 📦 Installation & Setup

1. **Clone the repository:**

   ```bash
   git clone <REPO_LINK>
   cd practicesoftwaretesting-selenium-java-framework

## 🏃‍♂️ Running Tests 
**1. Run all tests:**

**1.a. Headed:** 
```bash
mvn clean verify -Dheadless=false
```
**1.b. Headless: TAKE INTO ACCOUNT THAT IT WILL TRIGGER THE CLOUDFARE VALIDATION. SO IT WON'T WORK**
```bash
mvn clean verify -Dheadless=true
```
<img width="1902" height="871" alt="-20261227-011559-292" src="https://github.com/user-attachments/assets/6716543d-fc6f-4534-975a-8d1aef71b79f" />


2. **Run a specific test class**
```bash
mvn clean verify -Dheadless=false -Dtest=LoginTest
```

## 📊 Allure Reporting
**Generate and open the Allure report**

This report includes screenshots on failure!
```bash
allure serve target/allure-results
```
<img width="1917" height="875" alt="image" src="https://github.com/user-attachments/assets/4286d211-99e0-45c0-be5a-323eac0be3ca" />

