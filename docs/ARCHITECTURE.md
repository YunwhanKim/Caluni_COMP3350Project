![Caluni architecture diagram](architectureDiagram.jpg)

## Overview

The application follows a 3-layer architecture, with separation of concerns between persistent storage, application logic, and user interface.

## Layer Responsibilities

### Persistence
The persistence layer has 3 major fields of responsibility:
- Storing Sections
- Storing Users
- Storing user Registrations

It achieves this with the `SectionPersistence`, `UserPersistence`, and `RegistrationPersistence` interfaces respectively. Both implementation of fake and real are implemented where each class is differentiated with either `fake` or `sql` at the end of the class name.

U of M course data is loaded into a `SectionPersistence` via a `DataSource` which provides a pre-compiled list of courses (and their sections) available from the U of M. The `DataSourceLocal` implementation takes this data from a .csv file shipped with the app.

### Logic
The logic layer handles all program logic using `AuthManager` (for user authentication), `RegistrationManager` (for managing user registrations), and `SearchManager` (for searching for courses). Instances of these managers are handled and accesible through the `Services` class, which contain `static` getters for these managers.

### UI
User interface code classes. Four main pages are currently implemented:
- Login page
- Account registration page
- Registered course page
- Search page
- Calendar page

### DSOs
Custom data wrappers are implemented for the following objects:
- `Campus`es
- `Course`s
- `Instructor`s
- `Section`s
- `Semester`s
- `User`s

## Exceptions
Custom exception classes are implemented for DSO data verification:
- `AlreadyRegisteredException`
- `AuthenticationException`
- `EmailTakenException`
- `InvalidEmailException`
- `InvalidPasswordException`
- `InvalidUserException`
- `ScheduleConflictException`
- `UsernameTakenException`