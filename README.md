# 📚 Library Management System (Java + MySQL)

A modern, desktop-based **Library Management System** built using **Java Swing**, **JDBC**, and **MySQL**.  
This application allows hosts to manage books and users to browse, search, and book them with an interactive and user-friendly interface.

---

## 🚀 Features

### 👤 User
- Login and Signup authentication system  
- View all available books in the library  
- Search books by name or author  
- Book a selected book with booking and return dates (max 30 days)  
- Full-screen UI with responsive design  
- Option to go back to main menu anytime  

### 🧑‍💼 Host
- Secure login and signup  
- Add new books to the library  
- View all books with their booking status  
- Mark books as returned  
- Delete books from the system  
- Refresh data instantly  
- Option to go back to main menu anytime  

🛠️ Tech Stack
Language: Java

GUI: Swing (JFrame, JPanel, JTable, JButton, etc.)

Database: MySQL

Libraries Used:

mysql-connector-j-9.3.0.jar → MySQL connection

rs2xml.jar → DbUtils for JTable integration

jcalendar.jar → For date picker (JDateChooser)
---

## 💾 Database Structure (MySQL)

### Database: `library_db`

#### Tables:

### 1️⃣ user
```sql
CREATE TABLE user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  age INT,
  address VARCHAR(255),
  username VARCHAR(50),
  password VARCHAR(50),
  contact VARCHAR(50)
);
CREATE TABLE host (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  age INT,
  address VARCHAR(255),
  username VARCHAR(50),
  password VARCHAR(50),
  contact VARCHAR(50)
);
CREATE TABLE books (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  author VARCHAR(100),
  price DECIMAL(10,2),
  category VARCHAR(100),
  theme VARCHAR(100),
  language VARCHAR(50),
  booked_status VARCHAR(20) DEFAULT 'Not Booked'
);
CREATE TABLE bookings (
  booking_id INT PRIMARY KEY AUTO_INCREMENT,
  book_id INT,
  user_id INT,
  booking_date DATE,
  return_date DATE,
  FOREIGN KEY (book_id) REFERENCES books(id),
  FOREIGN KEY (user_id) REFERENCES user(id)
);
