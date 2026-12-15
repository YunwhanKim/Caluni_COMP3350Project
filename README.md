# Caluni

Caluni is an Android app that helps University students plan their class schedules. Students can create an account, search the current semester’s course catalog, and add or remove sections from a personal calendar. The app checks for scheduling conflicts and displays the schedule in day, week, month, and semester views. Accounts and schedules are saved locally in SQLite.

## Android Studio + SDK requirements
* Android Studio with support for Android Gradle Plugin 9.4.1
* Android SDK Platform 34 
* JDK 25 for Gradle. App source targets Java 17
* An emulator or compatible Android using a Pixel 9, Android 15 (API level 35)


## Grader Instructions

Current Submission Commit: 2ec854d72f2d9786eb904266401d6aca0558a448

See Directory section below for locations of file :)

## Team

| name                | email                                                     |
| ------------------- | --------------------------------------------------------- |
| Jascha Petersen     | [peter132@myumanitoba.ca](mailto:peter132@myumanitoba.ca) |
| Ayomide Ayoola      | [ayoolaa1@myumanitoba.ca](mailto:ayoolaa1@myumanitoba.ca) |
| Yunwhan Kim         | [kimy10@myumanitoba.ca](mailto:kimy10@myumanitoba.ca)     |
| Jahan Bajwa         | [mudassaj@myumanitoba.ca](mailto:mudassaj@myumanitoba.ca) |
| Patrick Chauhari    | [chauharp@myumanitoba.ca](mailto:chauharp@myumanitoba.ca) |
| Sasha Morton-Salmon | [mortonss@myumanitoba.ca](mailto:mortonss@myumanitoba.ca) |

[click here to email Zach](mailto:zach.havens@umanitoba.ca?cc=peter132@myumanitoba.ca,ayoolaa1@myumanitoba.ca,kimy10@myumanitoba.ca,mudassaj@myumanitoba.ca,chauharp@myumanitoba.ca,mortonss@myumanitoba.ca)

## Getting Started

for running the app:

* make sure all requirements are met
* clone the project repo
* let gradle sync all dependencies 
* click the run 'app' button in the Android Studio

for build:

* from the menus
* click `Build > Assemble Project`
* The `.apk` file will be under `app/build/outputs/apk` in your project folder

## testing

### running unit test

* Find `UnitTestSuite` in `src/test/java/unitTest`
* Run the test suit class to run all the unit tests

for running test with coverage, right click `UnitTestSuite` and select `Run With Coverage`

### running integration and e2e test
for a normal run

* find the test folders inside `app/src/androidTest`
* righ click and run each folder

or run this line in the terminal
```
.\gradlew.bat :app:connectedDebugAndroidTest
```
for a run with coverage
```
.\gradlew.bat :app:createDebugAndroidTestCoverageReport
```
note: the coverage report will be generated in the build folder

`app/build/reports/coverage/androidTest/debug/connected/index.html`

## Default user account

`username = student`
`password = password123`

## Directory

| path                                          | contents                                             |
| --------------------------------------------- | ---------------------------------------------------- |
| [Final Presentation](/docs/site/index.html)   | html page containing content of final presentation   |
| [Retrospective](/docs/RETROSPECTIVE.md)       | Retrospective                                        |
| [Architecture Diagram](/docs/ARCHITECTURE.md) | Architecture Diagram                                 |
| [/docs](/docs/)                               | architecture, group contract, vision statement, etc. |
| [/app](/app/)                                 | the project file for the application                 |

## Openning the website

* find the `index.html` inside `docs/site` in android studio
* open it and there's should be some icon on the right top corner.
* click one of the icon to open the website in the chosen web browser

or

* drag `index.html` directly into your opened web browser tabs

## Convention

- Branch naming: `feature/<short-name>`
- Commit messages: short and in present tense: i.e. "add README"
