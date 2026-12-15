# Persistence Entity-Relationship Diagram

```mermaid

erDiagram
    Course {
        integer id PK
        text code
        integer number
        text name
        text description
        real credit_hours
    }

    Section {
        integer id PK
        integer crn
        text code
        text start_date
        text end_date
        text days_of_week
        text start_time
        text end_time
        integer course_id FK
        integer semester_id FK
        integer instructor_id FK
        integer campus_id FK
    }

    Semester {
        integer id PK
        integer year
        text season
    }

    Instructor {
        integer id PK
        text first_name
        text last_name
    }

    Campus {
        integer id PK
        text code
        text name
    }

    Registration {
        integer id PK
        integer crn
        integer user_id FK
    }

    User {
        integer id PK
        text username
        text password_hash
        text first_name
        text last_name
        text email
    }

    Instructor |o--o{ Section : teaches
    Course ||--|{ Section : has
    Section }o--o| Campus: "taught at" 
    Registration }o--|| Section: includes
    Section }o--|| Semester: "taught in" 
    User ||--o{ Registration: "registered in"


```

## Note about time strings
These will be implemented as [ISO formatted](https://en.wikipedia.org/wiki/ISO_8601) time strings. The formats for these are:

Dates:  `YYYY-MM-DD` (example: `2026-01-01`) \
Times:  `HH:MM:SS` (example: `14:30:05`)

All times will be in the now-permanent Central Daylight Time (CDT).

## Term-spanning courses
Aurora treats courses that span 2 semesters as 2 different sections with 2 different CRNs.
