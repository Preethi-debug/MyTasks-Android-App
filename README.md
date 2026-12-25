\# MyTasks – Android Task Management App



MyTasks is a simple Android application developed using Java and Android Studio. It helps users organize their daily activities by adding tasks and receiving reminder notifications.



\## Features



\- Add new tasks.

\- View tasks in a simple, organized interface.

\- Receive task reminder notifications.

\- Integration with REST APIs using Retrofit.

\- JSON data handling using Gson.

\- Unit testing for task-related functionality.



\## Technologies Used



\- \*\*Language:\*\* Java

\- \*\*IDE:\*\* Android Studio

\- \*\*UI:\*\* XML

\- \*\*API Integration:\*\* Retrofit

\- \*\*JSON Parsing:\*\* Gson

\- \*\*Local Storage:\*\* SharedPreferences implementation

\- \*\*Testing:\*\* JUnit

\- \*\*Notifications:\*\* AlarmManager and BroadcastReceiver



\## Project Structure



```text

MyTasks/

├── app/

│   └── src/

│       ├── main/

│       │   ├── java/com/example/mytasks/

│       │   ├── res/layout/

│       │   └── AndroidManifest.xml

│       └── test/

│           └── java/com/example/mytasks/

├── build.gradle.kts

└── settings.gradle.kts

```



\## How to Run



1\. Clone this repository.

2\. Open the project in Android Studio.

3\. Allow Gradle to sync.

4\. Connect an Android device or start an emulator.

5\. Run the application.



\## Testing



Unit tests were written using JUnit to verify task-related functionality.



\## Internship



Developed as part of the Android Development Internship at Apex Planet Software.



\## Developer



\*\*Preethi Atluri\*\*



GitHub: \[Preethi-debug](https://github.com/Preethi-debug)



\## APK Build



A debug APK can be generated through Android Studio:



\*\*Build → Build Bundle(s) / APK(s) → Build APK(s)\*\*



Output location:



`app/build/outputs/apk/debug/app-debug.apk`



The APK can be installed on a compatible Android device for testing.



\## Screenshots



\### Home Screen

!\[Home Screen](screenshots/Screenshot%202026-12-25%20101933.png)



\### Task Management

!\[Task Management](screenshots/Screenshot%202026-12-25%20102012.png)



\### Notification

!\[Notification](screenshots/Screenshot%202026-12-25%20102203.png)





\## Deployment Preparation



\- Debug APK generated for application testing.

\- Signed release Android App Bundle (AAB) generated.

\- App prepared for future Google Play Store submission.



Note: The application has not yet been published on Google Play Store.

