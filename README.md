# CAR WASH BAY SCHEDULER AND BILLLING SYSTEM

A desktop application built in Java (Swing + JDBC) to manage car wash bookings, bay scheduling, customer records, and billing. Created as an Object-Oriented Programming micro-project

## Features
- **Bay & Booking Management:** Schedule and track bookings across wash bays (`Bay`, `Booking`, `BookingDAO`).
- **Service Types:** Supports multiple wash packages including Basic Wash and Full Detailing (`BasicWash`, `FullDetailing`, `Billable`).
- **Customer & Billing System:** Manages customer details and generates service bills (`Customer`, `Bill`).
- **Database Integration:** Connects to a local MySQL database via JDBC (`DBConnection`).

## Tech Stack
- **Language:** Java
- **UI:** Java Swing
- **Database:** MySQL (JDBC)
- **Tools:** VS Code, Git

## Project Structure
- `DBConnection.java` – Handles MySQL JDBC connection setup
- `Booking.java` / `BookingDAO.java` / `BookingException.java` – Booking logic, database operations, and error handling
- `Bay.java` – Wash bay management
- `Customer.java` – Customer records
- `BasicWash.java` / `FullDetailing.java` / `Billable.java` / `Bill.java` – Service types and billing logic
- `dupefix.sql` – SQL script for database fixes/cleanup
- `CarWash.jar` – Runnable JAR build

## How to Run Locally
1. Make sure **MySQL** is running on `localhost:3306` with a database named `carwash_db`.
2. Update your local database credentials inside `DBConnection.java` (`USER` and `PASS`).
3. Ensure the MySQL Connector/J driver in `lib/` is on your classpath.
4. Run the project in VS Code, or execute the compiled JAR:
   ```bash
   java -jar CarWash.jar
