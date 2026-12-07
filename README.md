# Lost and Found Management System

**Student Name:** Gard Muhoza  
**Registration Number:** 27245/2024  
**Project Type:** Backend REST API

## 1. Project Overview

The Lost and Found Management System is a backend application designed to help people report lost belongings, register found items, and search for missing or recovered property.

The system provides user authentication, item management, search functionality, and administrative controls to support the management of lost and found items.

## 2. Main Features

### User Management
- User registration and login.
- Email OTP account verification.
- Two-step login verification using OTP.
- JWT-based authentication.
- Password encryption.
- User account management.

### Lost Items Management
- Register lost items.
- View all lost items.
- Retrieve an item by ID.
- Update lost item information.
- Delete lost item records.

### Found Items Management
- Register found items.
- View all found items.
- Retrieve found items by ID.
- Update found item information.
- Delete found item records.

### Search Functionality
- Search lost items.
- Search found items.
- Search using keywords.
- Filter items by category and location.
- Search using supported item status and date filters.

### Administrator Management
- View registered users.
- Ban and unban user accounts.
- Change lost and found item statuses.
- View system reports.
- Restrict administrative operations to authorized administrators.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.2.4 | Backend framework |
| MySQL | Database management |
| Spring Data JPA | Database operations |
| Spring Security | Application security |
| JWT | Authentication |
| Jakarta Validation | Input validation |
| SMTP / Brevo | Email OTP delivery |
| Postman | API testing |

## 4. Project Structure

```text
src/
├── main/
│   ├── java/com/aptc/lostandfound/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── service/
│   │   └── utils/
│   └── resources/
│       └── application.properties/
├── postman/
│   ├── Lost-And-Found-Backend.postman_collection.json
│   ├── Lost-And-Found-Backend.postman_environment.json
│   └── POSTMAN_GUIDE.md
└── test/
    └── java/
```

## 5. Database

The application uses MySQL as its relational database.

The database stores information about:
- Registered users.
- Lost items.
- Found items.
- Account verification and login OTP information.
- Item ownership and statuses.

The default database name is `lost_and_found`.

## 6. Authentication and Security

The system uses Spring Security and JSON Web Tokens (JWT) to protect restricted API endpoints.

Security features include:
- BCrypt password hashing.
- Email OTP verification.
- JWT authentication.
- Role-based administrator authorization.
- Input validation.
- Protected user and administrator operations.

Sensitive configuration values, including database passwords, JWT secrets, and SMTP credentials, should be supplied through environment variables and must not be committed to the repository.

## 7. API Testing

Postman is used to test the backend API.

The available test scenarios cover:

1. Authentication and OTP verification.
2. Lost item management.
3. Found item management.
4. Search and filtering.
5. Administrator management and reports.

For detailed instructions, see:

- [Testing Guide](TESTING.md)
- [Postman Guide](src/postman/POSTMAN_GUIDE.md)

## 8. Installation and Configuration

### Requirements

- Java Development Kit (JDK) 21.
- MySQL Server.
- Maven.
- Postman (for API testing).

### Database Setup

1. Install and start MySQL Server.
2. Create a database named `lost_and_found`.
3. Configure the database connection using environment variables.
4. Configure the email SMTP settings if OTP email functionality is required.

### Running the Application

The repository currently does not contain a committed Maven `pom.xml` or Maven Wrapper. Add the actual Maven build files from the development project before using the following commands:

```bash
mvn clean install
mvn spring-boot:run
```

The application should then be available locally at:

```text
http://localhost:8080
```

## 9. Testing and Quality Assurance

The project includes Postman test resources and an automated Spring application context test.

Additional automated tests are recommended for:
- Authentication and OTP expiration.
- User authorization and item ownership.
- Lost and found item operations.
- Search and filtering.
- Administrator permissions.
- Database operations and error handling.

## 10. Future Improvements

Possible future enhancements include:

- Development of a responsive frontend.
- Mobile application integration.
- Image uploads for lost and found items.
- Real-time notifications.
- Improved matching between lost and found items.
- Automated integration testing.
- Deployment to a cloud server.

## 11. Conclusion

The Lost and Found Management System provides a backend solution for managing lost and found property. It combines authentication, item management, searching, database persistence, and administrative functionality in a structured REST API.

The project demonstrates practical application of Java, Spring Boot, MySQL, RESTful API development, and backend security.

