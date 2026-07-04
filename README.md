# Booking System with Race Condition Protection

A backend-only Booking System built with **Spring Boot**, **Spring Security**, **JWT Authentication**, **Spring Data JPA**, and **H2 Database**.  
The main objective of this project is to **prevent double booking when multiple users try to book the same slot concurrently**.

---

## Project Objective

This project solves the classic **race condition problem** in booking systems.

### Problem
If multiple users try to book the **same slot at the same time**, the system must ensure that:

- only **one booking succeeds**
- the slot is booked **only once**
- no duplicate/parallel booking is created
- slot and booking data remain consistent

### Solution
This project uses:

- **Database-level pessimistic locking**
- **Transactional booking flow**
- **Slot status validation before booking**
- **Role-based authorization using JWT + Spring Security**

---

# Tech Stack

- **Java 17**
- **Spring Boot 3**
- **Spring Security**
- **JWT Authentication**
- **Spring Data JPA / Hibernate**
- **H2 In-Memory Database**
- **JUnit 5 / Mockito**
- **Maven**

---

# Features

## User Features
- View all slots
- Book an available slot
- Cancel own booking

## Admin Features
- Create slots
- View all slots
- Cancel any booking

## Security Features
- JWT-based authentication
- Role-based access control:
    - `ADMIN`
    - `USER`

## Concurrency Features
- Prevents double booking under concurrent requests
- Uses **database-level locking**
- Booking operation is fully transactional

---

# Roles and Permissions

| Role  | Permission |
|------|------------|
| ADMIN | Create slot |
| ADMIN | View slots |
| ADMIN | Cancel any booking |
| USER | View slots |
| USER | Book slot |
| USER | Cancel own booking only |

---

# Entities

## 1) User
Represents an authenticated system user.

### Fields
- `id`
- `username`
- `password`
- `role`

---

## 2) Slot
Represents a bookable time slot.

### Fields
- `id`
- `startTime`
- `endTime`
- `status` → `AVAILABLE`, `BOOKED`

---

## 3) Booking
Represents a booking made by a user for a slot.

### Fields
- `id`
- `slot`
- `user`
- `status` → `ACTIVE`, `CANCELLED`
- `createdAt`

---

# API Endpoints

## Authentication APIs

### Login User
**POST**/auth/login
{
  "username": "user1",
  "password": "user123"
}

### View slots
GET /slots

Header:
Authorization: Bearer <user-token>

### Book slot
POST /bookings

Header:
Authorization: Bearer <user-token>

Body:

{
  "slotId": 1
}

### Cancel own booking
POST /bookings/1/cancel
Header:
Authorization: Bearer <user-token>

### Admin cancels booking
POST /admin/bookings/1/cancel
Header:
Authorization: Bearer <admin-token>
