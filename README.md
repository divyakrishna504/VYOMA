# VYOMA – A Universe of Everything

VYOMA is a full-stack e-commerce web application built with Java and Spring Boot. It provides a shopping experience with product browsing, cart management, checkout, order creation, and administrator product management.

## Features

### Customer
- Browse available products.
- Search and filter products by category.
- View product details.
- Add products to a guest shopping cart.
- Proceed through checkout.
- Create and save customer orders.
- Update product stock after successful order placement.

### Administrator
- Secure admin access using Spring Security.
- Add and manage products.
- Update product information.
- Deactivate products.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3.5.6 | Application framework |
| Spring MVC | Web application |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| Thymeleaf | Server-side templates |
| HTML, CSS, JavaScript | Frontend |
| H2 Database | Local database |
| Maven | Build and dependency management |

## Project Structure

```text
VYOMA/
├── src/
│   ├── main/
│   │   ├── java/com/vyoma/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

## Prerequisites

- Java Development Kit (JDK) 21
- Apache Maven
- Git

Verify the installations:

```bash
java -version
mvn -version
git --version
```

## Run Locally

1. Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Open the project directory:

```bash
cd VYOMA
```

3. Run the application:

```bash
mvn spring-boot:run
```

4. Open the application in your browser:

```text
http://localhost:8080
```

## Admin Configuration

Configure the admin credentials using environment variables before starting the application.

Example using PowerShell:

```powershell
$env:VYOMA_ADMIN_USERNAME = "admin"
$env:VYOMA_ADMIN_PASSWORD = "YOUR_STRONG_PASSWORD"
mvn spring-boot:run
```

The application uses BCrypt password hashing and Spring Security role-based access control.

Do not commit passwords or other secrets to GitHub.

## Database

VYOMA uses an H2 file-based database for local development.

- Database location: `./data/vyoma`
- Database files are excluded from Git.
- Hibernate schema management uses the `update` setting.

For deployment, configure a suitable persistent database and secure credentials. Do not rely on an ephemeral filesystem for production data.

## Run Tests

Execute:

```bash
mvn clean test
```

Latest local test result:

- Total tests: 8
- Passed: 8
- Failed: 0
- Errors: 0

## Future Enhancements

- Online payment integration.
- Advanced user authentication and account management.
- Email notifications.
- Product recommendation system.
- Order tracking and analytics.
- Production database integration.

## Author

**Chennu Divya Krishna**

B.Tech – Computer Science and Engineering  
VVIT, Guntur

- GitHub: https://github.com/divyakrishna504
- LinkedIn: https://linkedin.com/in/divyakrishna-chennu-784a1932a

---

Built as a full-stack development project using Java and Spring Boot.
