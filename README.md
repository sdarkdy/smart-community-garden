# Smart Community Garden Management System

![Java](https://img.shields.io/badge/Java-26-ED8B00?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-GUI-007396?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![OOP](https://img.shields.io/badge/OOP-00599C?style=for-the-badge)
![Sustainability](https://img.shields.io/badge/Sustainability-228B22?style=for-the-badge)

## Overview

Smart Community Garden Management System is a Java-based
desktop application designed to manage community garden
operations through an integrated graphical interface
and relational database.

The application combines object-oriented programming,
database management, resource allocation, sustainability
monitoring, and structured software architecture.

## Key Features

- Member management
- Garden plot management
- Gardening tool management
- Garden plot reservations
- Equipment loan management
- Maintenance record management
- Water consumption tracking
- Sustainability monitoring
- CSV data import and export
- Centralized graphical dashboard
- Console-based management interface
- Database connectivity through JDBC
- Dedicated service and data access test classes

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 26 |
| Graphical Interface | Java Swing |
| Database | MySQL |
| Database Connectivity | JDBC |
| Database Driver | MySQL Connector/J 9.6.0 |
| Build Management | Apache Maven |
| Programming Paradigm | Object-Oriented Programming |
| Data Exchange | CSV |
| Development Environment | Apache NetBeans |
| Version Control | Git and GitHub |

## System Architecture

```mermaid
flowchart TD
    A[User] --> B[Java Swing Interface]
    B --> C[Business Logic Services]
    C --> D[Data Access Objects]
    D --> E[JDBC Database Connection]
    E --> F[(MySQL Database)]
    C --> G[CSV Import and Export]
    C --> H[Sustainability Monitoring]
```

## Object-Oriented Design

The project applies core object-oriented programming
principles through structured domain models, service
classes, interfaces, and reusable resource abstractions.

| Principle | Implementation |
|---|---|
| Encapsulation | Structured domain model classes |
| Inheritance | GardenResource abstraction |
| Polymorphism | Resource management architecture |
| Abstraction | Interfaces and service layers |
| Modularity | Separate UI, service and DAO classes |
| Extensibility | Extensibility demonstration classes |

## Database Architecture

The application uses seven relational database tables
with five declared foreign key relationships.

```mermaid
erDiagram
    MEMBERS ||--o{ LOANS : borrows
    GARDENINGTOOLS ||--o{ LOANS : assigned
    MEMBERS ||--o{ RESERVATIONS : makes
    GARDENPLOTS ||--o{ RESERVATIONS : reserved
    GARDENPLOTS ||--o{ WATERUSAGE : records
    MAINTENANCE {
        string record_type
    }
```

### Database Tables

| Table | Purpose |
|---|---|
| members | Community member information |
| gardenplots | Garden plot information |
| gardeningtools | Gardening equipment inventory |
| loans | Equipment borrowing records |
| reservations | Garden plot reservations |
| maintenance | Maintenance records |
| waterusage | Water consumption records |

## Sustainability

The system supports sustainable community gardening
through resource sharing, water consumption monitoring,
maintenance management, and efficient resource allocation.

The project supports the objectives of:

- SDG 6: Clean Water and Sanitation
- SDG 11: Sustainable Cities and Communities
- SDG 12: Responsible Consumption and Production

## Project Structure

```text
smart-community-garden/
├── database/
│   └── schema.sql
├── src/
│   └── main/
│       └── java/
│           └── com/smartcommunitygarden/
├── pom.xml
├── .gitignore
└── README.md
```

## Software Testing

The project includes dedicated test classes for:

- Member data access
- Resource data access
- Reservation services
- Loan services
- Maintenance services
- Sustainability services
- CSV services

These classes support development-time functional testing.

## Getting Started

### Prerequisites

- JDK 26 or later
- Apache Maven
- MySQL 8 or later
- Apache NetBeans (recommended)

### Clone the Repository

```bash
git clone https://github.com/sdarkdy/smart-community-garden.git
cd smart-community-garden
```

### Database Setup

1. Start your local MySQL server.
2. Import database/schema.sql into MySQL.
3. Create a local MySQL application user with appropriate
   permissions for the smart_community_garden database.
4. Configure DatabaseConnection.java with your local
   database username and password.

The included schema is intended for a fresh database setup.
Review it before importing into an existing database.

### Build the Application

```bash
mvn clean package
```

### Run the Application

Open the project in Apache NetBeans, resolve the Maven
dependencies, and run the SmartCommunityGarden main class.

## Future Improvements

- Role-based authentication
- Automated testing with JUnit
- Environment-based database configuration
- Advanced sustainability analytics
- Interactive reporting dashboards
- IoT-based water consumption monitoring
- Cloud database integration

## Developer

**Yousef Alhosani**

Application Developer | Data Science & AI Engineering Student

[GitHub Profile](https://github.com/sdarkdy)
