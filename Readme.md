# Chicken Display Server

Android application developed in Java for managing Chicken Display systems using Firebase Authentication, cloud-based data synchronization, and ESP32 display communication.

---

## Overview

Chicken Display Server is an Android-based display management solution designed to update and control pricing or information displays in real time.

The application allows operators to manage multiple display values, synchronize data through Firebase services, configure visible display rows, and communicate with ESP32-based display hardware.

---

## Features

### User Authentication

* Secure login interface
* Restricted access to display management
* Splash screen initialization

### Display Data Management

* Manage multiple display values
* Supports configurable display rows
* Real-time data updates
* Numeric input validation

### Dynamic Row Configuration

* Enable or disable visible display rows
* Configure display count dynamically
* Save row visibility preferences

### Local Data Persistence

* SharedPreferences integration
* Automatic data restoration
* Persistent user configurations

### Firebase Integration

* Firebase Authentication
* Cloud-based data synchronization
* Remote data management

### ESP32 Communication

* HTTP-based communication
* Real-time display updates
* Device interaction through Wi-Fi

### Network Management

* Quick access to Wi-Fi settings
* Connection monitoring
* Reliable network communication using OkHttp

---

## Technology Stack

### Frontend

* Android XML Layouts
* Material Design Components

### Backend Logic

* Java

### Cloud Services

* Firebase Authentication
* Firebase Realtime Database / Cloud Integration

### Networking

* OkHttp

### Local Storage

* SharedPreferences

### Device Communication

* ESP32 Controller

---

## Project Structure

```text
app/
├── src/main/java
│   ├── LoginActivity.java
│   ├── SplashActivity.java
│   └── MainActivity.java
├── src/main/res
│   ├── layout
│   ├── drawable
│   ├── mipmap
│   └── values
├── google-services.json
├── AndroidManifest.xml
└── build.gradle.kts
```

---

## Requirements

* Android Studio
* Android SDK 24+
* Java 8+
* Firebase Project
* ESP32 Device
* Wi-Fi Connection

---

## Installation

### Clone Repository

```bash
git clone <repository-url>
```

### Open Project

1. Open Android Studio
2. Select **Open Existing Project**
3. Choose the project folder

### Configure Firebase

1. Create a Firebase project
2. Download `google-services.json`
3. Place it inside the app module
4. Sync Gradle files

### Build Project

```bash
./gradlew build
```

### Run Application

1. Connect an Android device or emulator
2. Click **Run** in Android Studio

---

## Usage

### Step 1

Launch the application.

### Step 2

Login using authorized credentials.

### Step 3

Wait for the splash screen initialization.

### Step 4

Configure the number of visible display rows.

### Step 5

Enter display values in the available fields.

### Step 6

Save the entered data locally.

### Step 7

Send the data to the display server.

### Step 8

Verify updates on the connected display device.

---

## Permissions Used

* INTERNET
* ACCESS_NETWORK_STATE
* ACCESS_WIFI_STATE

---

## Key Functionalities

* User authentication
* Firebase cloud integration
* Real-time display management
* ESP32 communication
* Dynamic row configuration
* Local data persistence
* Wi-Fi settings integration

---

## Future Enhancements

* Multi-device management
* User role management
* Cloud backup and restore
* Analytics dashboard
* Scheduled display updates
* Remote device monitoring

---

## Security Notes

* Store Firebase API credentials securely.
* Avoid committing production credentials to public repositories.
* Use Firebase Security Rules for data protection.

---

## Author

Developed for Chicken Display Management System.
