# FitLifeCoach — Android Fitness Tracker

FitLifeCoach is a full-stack Android fitness tracking application designed to help users manage their workouts, monitor daily activities, track fitness progress and maintain healthy routines.

The application is developed using Kotlin, XML, PHP REST API and MySQL.

## Features

- User registration and login
- OTP-based password recovery
- Personalized fitness dashboard
- Guided workout instructions
- GPS-based outdoor activity tracking
- Manual strength training and weightlifting logs
- Automatic daily step tracking
- Water intake tracking
- Activity history and progress monitoring
- Customizable fitness goals
- Workout and hydration reminders
- Profile and account management
- Light and dark mode support

## Technology Stack

| Component | Technology |
|---|---|
| Mobile Development | Kotlin |
| User Interface | XML |
| Backend | PHP |
| Database | MySQL |
| API Integration | Retrofit, REST API, JSON |
| Local Server | Laragon, Apache |
| Database Management | phpMyAdmin |
| Development Tools | Android Studio, VS Code |
| Version Control | Git, GitHub |

## Application Screenshots

The following presentation mockups are based on the application screenshots, with sensitive information anonymized.

### 1. Onboarding & Authentication

| Welcome Screen | Login | Registration |
|:---:|:---:|:---:|
| <img src="screenshots/welcome-mockup.png" width="220"> | <img src="screenshots/login-mockup.png" width="220"> | <img src="screenshots/register-mockup.png" width="220"> |

- **Welcome Screen:** Introduces the application and guides users to get started.
- **Login:** Allows registered users to access their accounts.
- **Registration:** Allows new users to create an account.

### 2. Password Recovery

| Forgot Password | OTP Verification |
|:---:|:---:|
| <img src="screenshots/forgot-password-mockup.png" width="220"> | <img src="screenshots/verify-otp-mockup.png" width="220"> |

Users can initiate password recovery using their registered email address and verify a six-digit OTP code.

### 3. Dashboard & Workout Management

| Dashboard | Activities | Workout Guide |
|:---:|:---:|:---:|
| <img src="screenshots/dashboard-mockup.png" width="220"> | <img src="screenshots/activities-mockup.png" width="220"> | <img src="screenshots/workout-guide-mockup.png" width="220"> |

- **Dashboard:** Displays daily activity summaries, estimated calories burned, workout duration and water intake.
- **Activities:** Provides access to recommended workouts and manual activity logging.
- **Workout Guide:** Provides illustrated, step-by-step exercise instructions with duration and difficulty information.

### 4. Outdoor Activities & Strength Training

| GPS Activity Tracker | Weightlifting |
|:---:|:---:|
| <img src="screenshots/outdoor-activity-mockup.png" width="220"> | <img src="screenshots/weightlifting-mockup.png" width="220"> |

- **GPS Activity Tracker:** Tracks outdoor activities using location, elapsed time, distance and estimated calories burned.
- **Weightlifting:** Allows users to manually record exercise names, weights, sets, repetitions and workout duration.

### 5. Progress & Activity History

| Progress Dashboard | Activity History |
|:---:|:---:|
| <img src="screenshots/progress-mockup.png" width="220"> | <img src="screenshots/history-mockup.png" width="220"> |

- **Progress Dashboard:** Displays weekly activity charts, daily step counts and progress toward fitness goals.
- **Activity History:** Allows users to view, filter and remove recorded workouts, weight entries and step records.

### 6. Profile & Account Preferences

| User Profile | Account Preferences |
|:---:|:---:|
| <img src="screenshots/profile-mockup.png" width="220"> | <img src="screenshots/account-preferences-mockup.png" width="220"> |

- **User Profile:** Allows users to manage personal information, height, weight and fitness goals.
- **Account Preferences:** Provides access to reminders, notifications, application settings and logout.

### 7. Settings & Dark Mode

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/settings-mockup.png" width="220"> | <img src="screenshots/dark-mode-mockup.png" width="220"> |

Users can customize daily fitness goals, manage notifications, enable hydration reminders and switch between light and dark mode.

## System Architecture

```text
Android Application (Kotlin / XML)
               |
               v
        Retrofit REST API
               |
               v
          PHP Backend
               |
               v
         MySQL Database
```

The Android application communicates with the PHP backend through REST API requests using JSON. The backend processes requests and manages data stored in the MySQL database.

## Project Structure

```text
Fitness-Tracker-Android/
├── app/                      # Android application
├── fitlife_api/              # PHP REST API backend
├── database/                 # MySQL database schema
├── screenshots/              # Application showcase images
├── gradle/                   # Gradle configuration
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## REST API Endpoints

| Category | Endpoints |
|---|---|
| Authentication | register.php, login.php |
| Password Recovery | forgot_password.php, verify_reset_otp.php, reset_password.php |
| Password Management | change_password.php |
| Profile Management | get_profile.php, update_profile.php |
| Workout Management | get_workouts.php, save_workout.php |
| Fitness Tracking | save_steps.php, save_weight.php |
| Activity History | get_history.php, delete_history.php, delete_weight.php |
| Connection Testing | ping.php |

## Database Design

| Table | Description |
|---|---|
| users | Stores user account and fitness profile information |
| password_reset_otps | Stores password recovery verification information |
| step_history | Stores daily step records |
| weight_history | Stores weight measurements |
| workout_sessions | Stores workout and activity records |

The repository includes the database structure without existing personal user data.

## Installation and Setup

### Prerequisites

- Android Studio
- Android SDK
- Laragon or another PHP/MySQL server
- PHP and MySQL
- Android emulator or physical Android device

### 1. Clone the Repository

```bash
git clone https://github.com/Ei359/Fitness-Tracker-Android.git
cd Fitness-Tracker-Android
```

### 2. Configure the Database

1. Start Apache and MySQL in Laragon.
2. Open phpMyAdmin.
3. Import `database/fitlife_coach.sql` into a fresh local MySQL server.

### 3. Configure the Backend

1. Copy the `fitlife_api` folder into `C:\laragon\www\`.
2. Copy `db.local.example.php` to `db.local.php`.
3. Enter your local database credentials.
4. Configure the local mail service if testing password recovery.
5. Start the local server.

### 4. Run the Android Application

1. Open the project in Android Studio.
2. Sync the Gradle dependencies.
3. Configure the Retrofit base URL to match your local server.
4. Connect an Android emulator or physical device.
5. Build and run the application.

## Skills Demonstrated

- Android mobile application development
- Kotlin programming
- XML UI design
- REST API development and integration
- PHP backend development
- MySQL relational database design
- GPS and device sensor integration
- User account management
- Git and GitHub version control

## Future Improvements

- Implement stronger token-based API authentication.
- Expand automated application and API testing.
- Improve fitness analytics and reporting.
- Deploy the backend to an online server after security review.

## Development Notes

This project is developed for educational and portfolio purposes. Database credentials are excluded from version control. The backend requires further authentication, authorization and security review before production deployment.

## Author

**Ei Thazin Khine**

GitHub: https://github.com/Ei359