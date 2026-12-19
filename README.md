# 🚗 Car Wash & Detailing Bay Scheduler

A desktop application built with **Java Swing**, **JDBC** and **MySQL** that manages a car wash and detailing centre: customer and vehicle records, service/package selection, bay availability, daily wash queueing, and automatic bill generation.

---

## ✨ Features

- **Customer & vehicle management** – register customers and their vehicles
- **Service / package selection** – choose from packages such as Basic Wash and Interior Polish
- **Bay scheduling** – track which wash/detailing bays are free or occupied
- **Daily queue management** – book and queue washes through the day
- **Billing** – bill is generated automatically from the selected service
- **Persistent storage** – all customer, vehicle, service and booking records are stored in MySQL via JDBC

## 🛠️ Tech Stack

| Layer      | Technology            |
|------------|-----------------------|
| Language   | Java (JDK [version])  |
| GUI        | Java Swing            |
| Database   | MySQL                 |
| Connectivity | JDBC (MySQL Connector/J) |
| IDE        | VS Code               |
| DB Tool    | MySQL Workbench       |

## 🧩 OOP Concepts Demonstrated

- **Classes & Objects** – Customer, Vehicle, Service, Booking, Bay, etc.
- **Encapsulation** – private fields with getters/setters
- **Inheritance** – shared base classes extended by specific service/package types
- **Polymorphism** – overridden methods for pricing/billing per service type
- **Abstraction** – abstract classes defining common behaviour
- **Interfaces** – contracts for database operations / billing
- **Exception Handling** – validation and SQL/JDBC error handling
- **Event Handling** – Swing listeners for buttons, forms and tables

## 📁 Project Structure

```
CarWashScheduler/
├── src/
│   ├── model/        # Entity classes (Customer, Vehicle, Service, Booking...)
│   ├── dao/          # JDBC database access classes
│   ├── ui/           # Swing frames and panels
│   └── util/         # DB connection, helpers
├── sql/
│   └── schema.sql    # Database schema
├── lib/              # MySQL Connector/J jar
└── README.md
```
*(Adjust to match your actual folders.)*

## ⚙️ Setup & Installation

### Prerequisites
- JDK 8 or higher
- MySQL Server and MySQL Workbench
- MySQL Connector/J (JDBC driver)
- VS Code with the *Extension Pack for Java*

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/[your-username]/[repo-name].git
   cd [repo-name]
   ```

2. **Create the database**
   - Open MySQL Workbench
   - Run the script in `sql/schema.sql` to create the database and tables

3. **Configure the database connection**
   
   Set your credentials as environment variables (recommended, so passwords are never committed):
   ```bash
   DB_URL=jdbc:mysql://localhost:3306/[database_name]
   DB_USER=[your_mysql_user]
   DB_PASSWORD=[your_mysql_password]
   ```

4. **Add the JDBC driver**
   - Place the MySQL Connector/J `.jar` in `lib/` and add it to the project's referenced libraries in VS Code

5. **Run the application**
   - Open the project in VS Code and run `Main.java`

## 🖥️ Usage

1. Launch the application
2. Add or select a customer and enter vehicle details
3. Choose a wash/service package
4. Pick an available bay and confirm the booking
5. View the generated bill


## 🔮 Future Improvements

- Online payment integration
- Admin login with role-based access
- Reports (daily revenue, popular packages)
- SMS/email booking reminders

## 👥 Team

- [Your Name]
- [Teammate 1]
- [Teammate 2]
- [Teammate 3]

## 📄 License

This project is for educational purposes. Licensed under the [MIT License](LICENSE).
