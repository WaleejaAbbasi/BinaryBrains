# SmartQuizApp (BinaryBrains)

## Overview
SmartQuizApp is an Android-based quiz application developed using Java. The application provides user authentication features along with a structured dashboard and quiz flow. It follows modern Android development practices and Material Design guidelines.

**Project Name:** SmartQuizApp  
**App Label:** BinaryBrains  
**Application ID:** com.example.smartquizapp

---

## Description
SmartQuizApp is designed to deliver an interactive and user-friendly quiz experience. The application includes a splash screen, login and signup functionality, password recovery, a dashboard, and quiz screens. The project is configured with the latest Android SDK settings and follows a clean, maintainable architecture suitable for academic and learning purposes.

---

## Key Features
- Splash screen for app launch
- User authentication (Login, Signup, Reset Password)
- Dashboard for navigation
- Quiz screen with multiple questions
- Material UI components
- ConstraintLayout-based responsive layouts
- Java 11 compatibility

---

## Why This Project Is Needed
SmartQuizApp demonstrates the practical implementation of core Android concepts such as activity navigation, user authentication flows, UI design using Material Components, and project configuration using modern Gradle practices. It serves as a strong foundation for students to understand real-world Android application development.

---

## Requirements
- Android Studio Arctic Fox or newer
- Java Development Kit (JDK) 11
- Android SDK:
  - compileSdk 36
  - targetSdk 36
  - minSdk 23
- Gradle Wrapper (included in the project)

---

## Quick Start
1. Clone the repository from GitHub.
2. Open the project root directory in Android Studio.
3. Allow Gradle to sync and download required dependencies using the version catalog.
4. Build and run the application on an emulator or physical device.


---

## App Information
- Application ID: com.example.smartquizapp
- Compile SDK: 36
- Minimum SDK: 23
- Target SDK: 36
- Java Compatibility: 11
- Version Name: 1.0
- Version Code: 1

---

## Important Files
- `build.gradle.kts` – Module configuration, SDK versions, and dependencies
- `AndroidManifest.xml` – Application components and launcher activity (`SplashActivity`)
- `proguard-rules.pro` – ProGuard rules for release builds
- `settings.gradle.kts` – Root project configuration

---

## Dependencies
The project uses Gradle Version Catalogs (`libs`) for dependency management, including:
- AndroidX AppCompat
- Material Components
- Activity KTX
- ConstraintLayout
- JUnit
- Espresso
- AndroidX testing libraries

---

## Testing
- Unit Tests: Run using `gradlew test`
- Instrumented Tests: Run using `gradlew connectedAndroidTest` on an emulator or physical device

---

## Author
This project was developed as part of an academic Android application project under the **BinaryBrains** label.



