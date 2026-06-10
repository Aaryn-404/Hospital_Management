# Distributed Hospital Prescription and Medication Dispensing System

## Overview

This project is the second version of a Hospital Prescription and Medication Dispensing System developed in Java.

Unlike the first version, this implementation follows a distributed architecture composed of independent Frontend and Backend applications that communicate through network sockets. The system uses a MySQL database for data persistence and supports multiple clients connected simultaneously to a centralized server.

The application allows doctors to create prescriptions, pharmacists to manage medication dispensing, administrators to manage system data, and users to communicate through a real-time messaging system.

## Architecture

The system is divided into two independent components:

### Frontend

The Frontend is responsible for the Presentation Layer and follows the Model-View-Controller (MVC) architectural pattern.

Responsibilities:

* User authentication
* Graphical user interface
* Sending requests to the Backend
* Receiving asynchronous notifications
* Displaying active users
* Sending and receiving messages

### Backend

The Backend contains the Business Logic Layer and Data Access Layer.

Responsibilities:

* Process client requests
* Manage business rules
* Handle multiple client connections
* Access the MySQL database
* Send asynchronous notifications
* Manage user sessions and messaging

## Features

### Authentication

* User login
* Password change
* Role-based access control

### Prescription Management

* Create prescriptions
* Search patients
* Search medications
* Add, modify, and remove prescribed medications
* Manage treatment duration and dosage instructions

### Medication Dispensing

* Prescription workflow management:

  * Created
  * In Process
  * Ready
  * Delivered

### User Management

* Doctors
* Pharmacists
* Patients
* Medications

### Dashboard

* Prescription statistics
* Medication usage reports
* Prescription status charts

### Prescription History

* Search prescriptions
* View prescription details
* Read-only historical records

### Active Users Panel

* Display currently connected users
* Real-time updates when users log in or log out

### Messaging System

* Send messages between connected users
* Receive messages through notifications
* Real-time communication between clients

## Technologies

* Java
* Java Swing / JavaFX
* MySQL
* TCP Sockets
* Multithreading
* MVC Architecture
* Client-Server Architecture
* XML/JSON Data Transfer (depending on implementation)

## Design Patterns

### Model-View-Controller (MVC)

Used in the Frontend to separate presentation, control logic, and data representation.

### Proxy Pattern

The Frontend communicates with the Backend through a Proxy class that represents remote services locally and manages network communication.

## System Architecture

```text
+------------------+
|     Frontend     |
|   MVC + GUI      |
+------------------+
          |
          | TCP Sockets
          |
+------------------+
|     Backend      |
| Business Logic   |
|   + Services     |
+------------------+
          |
          |
+------------------+
|      MySQL       |
|    Database      |
+------------------+
```

## Key Concepts Applied

* Distributed Systems
* Client-Server Architecture
* Multithreading
* Network Programming
* Database Integration
* Object-Oriented Programming
* Design Patterns
* MVC Architecture
* Real-Time Notifications

## Learning Objectives

* Develop distributed applications.
* Implement client-server communication using sockets.
* Apply the Proxy design pattern.
* Integrate Java applications with MySQL databases.
* Build scalable multi-user systems.
* Apply software architecture principles in enterprise environments.

## Author
Aarón Guevara
Academic project developed for Programming III focused on distributed systems, software architecture, networking, databases, and design patterns.
