# Hotel Management System

A comprehensive 3-tier hotel management desktop application built with Java.

## Features

- Guest Management (Add, Search, Update)
- Room Management (Multiple room types and pricing)
- Reservation System (Date-based booking with availability checking)
- Payment Processing (Multiple payment methods, partial payments)
- Dashboard Analytics (Occupancy rates, revenue statistics)

## Technology Stack

- **Language:** Java 17
- **GUI:** Java Swing
- **Database:** SQLite
- **Architecture:** 3-Tier (Presentation, Business Logic, Data Access)
- **Design Patterns:** DAO, Singleton

## Prerequisites

- Java JDK 8 or higher
- SQLite JDBC Driver (included in `lib/`)

## Installation

1. Clone the repository:
```bash
git clone https://github.com/YOUR_USERNAME/HotelManagementSystem.git
cd HotelManagementSystem
```

2. Compile the project:
```bash
javac -cp "lib/*" -d bin src/model/*.java src/dao/*.java src/service/*.java src/util/*.java src/ui/*.java src/Main.java
```

3. Run the application:
```bash
java -cp "bin;lib/*" Main
```

**Note:** On Windows, use `;` as classpath separator. On macOS/Linux, use `:` instead.

## Project Structure
```
HotelManagementSystem/
├── src/
│   ├── model/          # Entity classes
│   ├── dao/            # Data Access Objects
│   ├── service/        # Business Logic
│   ├── ui/             # Swing GUI
│   ├── util/           # Utilities
│   └── Main.java       # Entry point
├── lib/                # External JAR files
└── README.md
```

## Database Schema

The system uses 4 main tables:
- **guests**: Guest information
- **rooms**: Room inventory
- **reservations**: Booking records
- **payments**: Payment transactions

## Authors

Saarthak Manocha 

## License

This project is developed as part of academic coursework.

## Acknowledgments

- Built as Assignment 2 for Java Programming course
- SQLite for lightweight database solution