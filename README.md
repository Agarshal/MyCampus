# 🎓 MyCampus – Smart Academic Reminder System

**A centralized Android application that helps students and faculty stay updated with academic events through automated email and push notifications.**

\<p align="center">
&#x20; \<img src="screenshots/mycampus-banner.png" alt="MyCampus Banner" width="100%"/>
\</p>

\<p align="center">
&#x20; \<img src="[https://img.shields.io/badge/Platform-Android-green?logo=android](https://img.shields.io/badge/Platform-Android-green?logo=android)" />
&#x20; \<img src="[https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)" />
&#x20; \<img src="[https://img.shields.io/badge/Backend-Node.js-green?logo=node.js](https://img.shields.io/badge/Backend-Node.js-green?logo=node.js)" />
&#x20; \<img src="[https://img.shields.io/badge/Database-Firebase%20Firestore-orange?logo=firebase](https://img.shields.io/badge/Database-Firebase%20Firestore-orange?logo=firebase)" />
&#x20; \<img src="[https://img.shields.io/badge/Notifications-FCM-blue?logo=firebase](https://img.shields.io/badge/Notifications-FCM-blue?logo=firebase)" />
&#x20; \<img src="[https://img.shields.io/badge/Status-Active-success](https://img.shields.io/badge/Status-Active-success)" />
\</p>

---

## 📌 Overview

**MyCampus** is an Android-based academic event management and reminder application designed to simplify communication between students and faculty.

In educational institutions, important academic information such as examinations, assignments, submissions, seminars, and institutional events is often communicated through multiple channels. This can lead to missed deadlines and ineffective communication.

MyCampus addresses this problem by providing a centralized platform where academic events can be managed, viewed, and automatically communicated to the appropriate users.

The application integrates Firebase services with a Node.js backend to automate scheduled reminders through email and Firebase Cloud Messaging (FCM) push notifications.

## 🎯 Objectives

- Provide a centralized platform for academic event management.
- Automate reminders for important academic activities.
- Implement role-based event visibility for students and faculty.
- Deliver notifications through email and mobile push notifications.
- Reduce manual communication and missed academic deadlines.

## ✨ Key Features

### 🔐 1. User Authentication

- User login and authentication using Firebase.
- Separate user roles for Students and Faculty.
- User profile management.
- Role information stored in Cloud Firestore.

### 📅 2. Academic Event Management

- Calendar-based event visualization.
- View upcoming academic events.
- Display event titles, descriptions, dates, and categories.
- Faculty can manage academic events.
- Track event completion status.

### 👥 3. Role-Based Event Visibility

The application implements role-based event distribution.

Each event contains a `visibleTo` field that determines which users can access the event.

| Event Type    | Target Users              |
| ------------- | ------------------------- |
| Student-only  | Students                  |
| Faculty-only  | Faculty                   |
| Common events | Both Students and Faculty |

This ensures users receive relevant academic information without unnecessary notifications.

### 📧 4. Automated Email Reminders

Integrated Nodemailer with Gmail SMTP to deliver automated email reminders.

**Reminder Schedule (IST):**

| Reminder            | Scheduled Time | Purpose                             |
| ------------------- | -------------- | ----------------------------------- |
| Day-before reminder | 5:00 PM        | Notify users about tomorrow's event |
| Event-day reminder  | 8:00 AM        | Notify users about today's event    |

The backend automatically checks upcoming events and sends reminders to eligible users.

### 🔔 5. Push Notifications

Integrated Firebase Cloud Messaging (FCM) to deliver push notifications directly to Android devices.

Features include:

- Device-specific FCM token generation.
- Token storage in Firebase.
- Automated push notification delivery.
- Foreground notification handling.
- Android notification channels.
- Android 13+ notification permission support.

### ⚙️ 6. Automated Backend Scheduling

Firebase Cloud Functions handles scheduled reminder processing.

- Node.js-based backend.
- Scheduled execution every five minutes.
- Timezone-aware scheduling using Asia/Kolkata.
- Automatic event checking.
- Role-based recipient filtering.
- Reminder status tracking to prevent repeated notifications.

---

## 🏗️ System Architecture

The application follows a cloud-based architecture.

```text
              ┌──────────────────────┐
              │    Android App       │
              │    Kotlin / XML      │
              └──────────┬───────────┘
                         │
             ┌───────────┴───────────┐
             │                      │
             ▼                      ▼
    ┌─────────────────┐    ┌─────────────────┐
    │ Firebase Auth   │    │ Cloud Firestore │
    │ Authentication  │    │ User & Events   │
    └─────────────────┘    └────────┬────────┘
                                    │
                                    ▼
                         ┌────────────────────┐
                         │ Firebase Cloud     │
                         │ Functions          │
                         │ Node.js            │
                         └─────────┬──────────┘
                                   │
                     ┌─────────────┴─────────────┐
                     │                           │
                     ▼                           ▼
            ┌─────────────────┐        ┌─────────────────┐
            │ Email Service   │        │ Firebase Cloud  │
            │ Nodemailer      │        │ Messaging (FCM) │
            └────────┬────────┘        └────────┬────────┘
                     │                          │
                     ▼                          ▼
               Email Users                 Mobile Users
```

### Architecture Explanation

1. Users interact with the Android application.
2. Firebase Authentication manages user authentication.
3. Cloud Firestore stores user profiles and academic events.
4. Firebase Cloud Functions periodically checks upcoming events.
5. The backend identifies eligible users based on event visibility.
6. Nodemailer sends email reminders.
7. Firebase Cloud Messaging delivers push notifications to registered devices.

---

## 🛠️ Technology Stack

| Category             | Technologies                         |
| -------------------- | ------------------------------------ |
| Frontend             | Android Development, Kotlin          |
| UI                   | XML Layouts, Material Design         |
| Authentication       | Firebase Authentication              |
| Database             | Cloud Firestore                      |
| Backend              | Node.js                              |
| Serverless Computing | Firebase Cloud Functions             |
| Email Service        | Nodemailer, Gmail SMTP               |
| Push Notifications   | Firebase Cloud Messaging             |
| Scheduling           | Firebase Scheduler / Cloud Scheduler |
| IDE                  | Android Studio                       |
| Backend Tools        | Visual Studio Code, Firebase CLI     |
| Version Control      | Git, GitHub                          |

---

## 🗄️ Database Structure

The application primarily uses two Firestore collections.

### 1. Users Collection

Collection: `users`

| Field       | Description               |
| ----------- | ------------------------- |
| userId      | Unique user identifier    |
| name        | User's name               |
| email       | User's email address      |
| phoneNumber | Contact number            |
| department  | Academic department       |
| year        | Academic year             |
| semester    | Current semester          |
| role        | Student or Faculty        |
| fcmToken    | Device notification token |

### 2. Events Collection

Collection: `events`

| Field               | Description                 |
| ------------------- | --------------------------- |
| title               | Event title                 |
| description         | Event description           |
| date                | Event date (yyyy-MM-dd)     |
| category            | Event category              |
| visibleTo           | List of eligible user roles |
| isCompleted         | Event completion status     |
| dayReminderSent     | Day-before reminder status  |
| morningReminderSent | Event-day reminder status   |

The reminder status fields help prevent duplicate notifications during scheduled executions.

---

## ⏰ Automated Reminder Workflow

The backend uses Firebase Cloud Functions with a scheduled trigger.

**Workflow:**

1. The scheduled function executes every five minutes.
2. It retrieves academic events from Firestore.
3. It identifies events scheduled for tomorrow or today.
4. It checks the corresponding reminder status.
5. It retrieves users whose roles match the event's `visibleTo` configuration.
6. It sends email and push notifications.
7. It updates the reminder status to avoid repeated processing.

**Scheduled reminders:**

- 5:00 PM IST – Day-before reminder.
- 8:00 AM IST – Event-day reminder.

---

## 📱 Application Screenshots

Add your actual application screenshots inside the `screenshots/` directory.

| Login Screen              | Calendar Screen              |
| ------------------------- | ---------------------------- |
| Add login screenshot here | Add calendar screenshot here |

| Event Management          | Push Notification                |
| ------------------------- | -------------------------------- |
| Add event screenshot here | Add notification screenshot here |

---

## 🚀 Installation and Setup

### Prerequisites

- Android Studio
- JDK compatible with your Android Gradle Plugin
- Node.js (compatible with your Firebase Functions runtime)
- Firebase account
- Firebase CLI
- Gmail account with an App Password for SMTP, if using Gmail

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/MyCampus.git
```

```bash
cd MyCampus
```

### 2. Open in Android Studio

1. Open Android Studio.
2. Select Open Project.
3. Choose the cloned MyCampus directory.
4. Allow Gradle synchronization to complete.

### 3. Configure Firebase

1. Create a Firebase project.
2. Register your Android application.
3. Download `google-services.json`.
4. Place it inside the Android app module.
5. Enable Firebase Authentication.
6. Configure Cloud Firestore.
7. Enable Firebase Cloud Messaging.

### 4. Configure Firebase Cloud Functions

Navigate to the functions directory:

```bash
cd functions
```

Install dependencies:

```bash
npm install
```

Configure email credentials securely using environment configuration or Firebase Secret Manager. Never commit passwords, API keys, or private credentials to GitHub.

### 5. Deploy Cloud Functions

From the project directory:

```bash
firebase login
```

```bash
firebase deploy --only functions
```

### 6. Run the Application

Connect an Android device or start an emulator, synchronize Gradle, and run the application from Android Studio.

---

## 🧪 Testing

The application has been tested for the following functionalities:

- User authentication.
- Role-based event visibility.
- Event retrieval from Firestore.
- Automated email delivery.
- Firebase push notification delivery.
- Foreground and background notification handling.
- Scheduled reminder execution.
- Timezone handling for India Standard Time.
- Duplicate reminder prevention.

---

## ⚠️ Security Considerations

- Never upload Gmail App Passwords or private credentials.
- Keep Firebase configuration and deployment secrets appropriately protected.
- Configure Firestore Security Rules according to user roles and authorization requirements.
- Validate user permissions before allowing event modifications.
- Avoid exposing sensitive user information in public repositories.

---

## 🔮 Future Enhancements

- WhatsApp notification integration as an additional reminder channel.
- Reminder history and delivery tracking.
- Administrative dashboard for managing academic events.
- Improved notification analytics.
- Multi-device notification management.
- Enhanced event management and filtering.
- Additional scheduling and customization options.

---

## 🎓 Project Information

| Detail        | Information                                        |
| ------------- | -------------------------------------------------- |
| Project Name  | MyCampus – Smart Academic Reminder System          |
| Domain        | Android Application Development                    |
| Platform      | Android                                            |
| Language      | Kotlin                                             |
| Backend       | Node.js / Firebase Cloud Functions                 |
| Database      | Firebase Cloud Firestore                           |
| Institution   | SRM Madurai College for Engineering and Technology |
| Department    | Artificial Intelligence and Data Science           |
| Academic Year | 2026–2027                                          |

---


---

## 📄 License

This project is currently maintained as an academic project. Licensing and redistribution permissions should be established before public reuse.

---

\<p align="center">   \<b>MyCampus – Never Miss an Academic Event!\</b>   \<br/>   Built to make academic communication smarter and more efficient. 🎓 \</p>
