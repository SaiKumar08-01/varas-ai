# Varas AI - Backend

## Overview

Varas AI is a production-ready AI platform built using **Spring Boot**, **Spring Security**, **Spring AI**, **PostgreSQL**, and **PGVector**. The application is designed to support AI-powered chat, Retrieval-Augmented Generation (RAG), document ingestion, long-term memory, and Model Context Protocol (MCP) integration.

This project is being developed incrementally, with each module implemented following production-grade architecture and best practices.

---

# Tech Stack

* Java 21
* Spring Boot 4.1.0
* Maven
* Spring Web
* Spring Data JPA
* Spring Security
* PostgreSQL
* Bean Validation
* BCrypt Password Encoder

---

# Features Implemented

## User Registration (Signup)

Implemented the user registration API.

### Endpoint

```
POST /api/v1/auth/signup
```

### Request

```json
{
    "firstName": "sample",
    "lastName": "sample",
    "email": "sample@gmail.com",
    "password": "sample@1208"
}
```

### Current Signup Flow

```
Client

↓

Signup Request

↓

Request Validation

↓

Check Existing Email

↓

Create User Entity

↓

Encrypt Password (BCrypt)

↓

Assign USER Role

↓

Save User

↓

Return Signup Response
```

---

# User Entity

The application currently stores the following user information:

| Field      | Description                  |
| ---------- | ---------------------------- |
| id         | Internal database identifier |
| externalId | Public UUID identifier       |
| firstName  | User's first name            |
| lastName   | User's last name             |
| email      | Unique email used for login  |
| password   | BCrypt encrypted password    |
| role       | USER / ADMIN                 |
| createdAt  | Record creation timestamp    |
| updatedAt  | Last update timestamp        |

---

# Security

Spring Security has been configured.

Current configuration:

* Authentication endpoints are publicly accessible.
* All remaining endpoints require authentication.
* Passwords are encrypted using BCrypt.
* REST API configuration with CSRF disabled.

Public endpoints:

```
POST /api/v1/auth/signup
```

---

# Database

Database: PostgreSQL

Table created:

```
va_user
```

The email column is unique, ensuring duplicate registrations are prevented.

---

# Exception Handling

Implemented custom business exception:

* UserAlreadyExistsException

The signup process validates whether the email already exists before creating a new user.

---

# Password Security

Passwords are **never stored in plain text**.

Before saving the user:

```
Raw Password

↓

BCrypt Password Encoder

↓

Encrypted Password

↓

Database
```

Password verification during login will use:

```java
passwordEncoder.matches(rawPassword, encodedPassword);
```

---

# API Status

| Feature                       | Status        |
| ----------------------------- | ------------- |
| User Entity                   | ✅ Completed   |
| User Repository               | ✅ Completed   |
| Role Enum                     | ✅ Completed   |
| Signup DTOs                   | ✅ Completed   |
| Signup Service                | ✅ Completed   |
| Signup Controller             | ✅ Completed   |
| Password Encryption           | ✅ Completed   |
| Spring Security Configuration | ✅ Completed   |
| Signup API                    | ✅ Completed   |
| Login API                     | ⏳ In Progress |
| JWT Authentication            | ⏳ Planned     |
| Refresh Token                 | ⏳ Planned     |
| Chat API                      | ⏳ Planned     |
| Document Upload               | ⏳ Planned     |
| PGVector Integration          | ⏳ Planned     |
| RAG                           | ⏳ Planned     |
| MCP Client                    | ⏳ Planned     |

---

# Next Milestone

The next phase of development will focus on authentication.

Planned tasks:

1. Implement Login API.
2. Authenticate users using email and password.
3. Generate JWT Access Token.
4. Generate Refresh Token.
5. Secure protected APIs using JWT.
6. Implement logout functionality.
7. Add automatic token refresh support.

---

# Long-Term Roadmap

* JWT Authentication
* Refresh Token Management
* Conversation Management
* Chat History
* Multipart Chat API
* Document Upload
* PGVector Integration
* Retrieval-Augmented Generation (RAG)
* Memory Management
* MCP Client Integration
* Streaming Responses (SSE)
* Angular Frontend Integration
