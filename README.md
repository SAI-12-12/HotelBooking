# 🏨 Hotel Booking Management System

## 📌 Project Overview

The Hotel Booking Management System is a web-based application developed using Java and Spring Boot. It allows customers to explore hotels, view hotel details, book rooms, track reservations, and cancel bookings. Administrators can manage hotels and monitor customer bookings through an admin dashboard.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **Backend:** Spring Boot, Spring MVC
- **ORM:** Hibernate, Spring Data JPA
- **Security:** Spring Security
- **Frontend:** Thymeleaf, HTML, CSS, Bootstrap
- **Database:** MySQL
- **Build Tool:** Maven

## ✨ Features

### Customer Module
- Customer registration and login.
- View available hotels and hotel details.
- Book hotel rooms.
- View booking history.
- Cancel reservations.

### Admin Module
- Admin login with role-based authentication.
- Add, update, delete, and view hotels.
- Manage hotel information.
- Monitor customer bookings.
- View booking statistics through the dashboard.

## 📂 Project Structure

```text
HotelBooking/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/demo/
│   │   │       ├── controller/
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── config/
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       ├── static/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## 🗄️ Database Configuration

This project uses MySQL.

1. Create a database named `hotelbooking`.
2. Configure your database URL, username, and password in `application.properties`.
3. Make sure your MySQL server is running.

Example configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotelbooking
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

## ▶️ How to Run the Project

1. Clone the repository:

```bash
git clone https://github.com/SAI-12-12/HotelBooking.git
```

2. Open the project in Spring Tool Suite or Eclipse.
3. Configure the MySQL database.
4. Update database credentials using environment variables.
5. Wait for Maven dependencies to download.
6. Run the application as a Spring Boot App.
7. Open the application in your browser.

## 🎯 Project Objective

To develop a secure and user-friendly hotel booking application that simplifies hotel management and reservation processes using Spring Boot and MySQL.

## 👨‍💻 Developer

**Sai Kiran Konchada**

GitHub: https://github.com/SAI-12-12
