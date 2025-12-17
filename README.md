🛒 E-COMMERCE ORDER MANAGEMENT SYSTEM

A backend application built using Spring Boot and MySQL that handles core e-commerce operations such as user management, product catalog, cart, order processing, and payment handling. The project follows clean layered architecture and REST API best practices.

🚀 Features

Role-based User Management (Admin & User)

Product Management (Create, Update, Delete, View)

Cart Operations (Add, Update, Remove Items)

Order Placement & Order History

Dummy Payment Processing

Order & Payment Status Tracking

Global Exception Handling

Clean RESTful APIs with JSON responses

🛠️ Tech Stack

Java

Spring Boot

Spring Data JPA

REST APIs

MySQL

Hibernate

Maven

🏗️ Project Architecture

The project follows a clean layered architecture:

Controller Layer – Handles HTTP requests and responses

Service Layer – Contains business logic

Repository Layer – Handles database operations using JPA

DTO Layer – Request and Response data transfer

Exception Layer – Centralized exception handling

📦 Modules Implemented

User & Role Module

Product Module

Cart Module

Order Module

Payment Module

Exception Handling Module

🔗 REST API Overview
Module	Endpoint Example
Product	/api/products
Cart	/api/cart
Order	/api/orders
Payment	/api/payments/process
🗄️ Database

MySQL database with properly defined relationships

Entity relationships include:

User ↔ Role

Order ↔ OrderItems

Order ↔ Payment

▶️ How to Run the Project

Clone the repository

git clone https://github.com/Fidhran2003/ecommerce.git


Open the project in Eclipse / IntelliJ

Update database details in application.properties

Create database in MySQL:

CREATE DATABASE ecommerce;


Run the application as Spring Boot App

Test APIs using Postman

🎯 Learning Outcomes

Hands-on experience with Spring Boot and REST APIs

Understanding real-world backend architecture

Database design using JPA and Hibernate

Exception handling and clean API design

End-to-end e-commerce backend workflow
