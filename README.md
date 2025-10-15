# Personal Finance Tracker

A comprehensive web-based personal finance tracking system built with Spring Boot, MySQL, and modern web technologies.

## Features

### Core Features
- **User Authentication**: Secure registration and login with password encryption
- **Transaction Management**: Add, edit, delete, and view income/expense transactions
- **Budget Management**: Set monthly budgets by category with alerts
- **Dashboard**: Visual overview with charts and statistics
- **Category Management**: Predefined and custom categories for transactions
- **Search & Filtering**: Advanced filtering by date, category, type, and description

### Upcoming Features (Planned)
- **Recurring Transactions**: Automated recurring income/expenses
- **Import/Export**: CSV/Excel bank statement import and report export
- **Multi-Currency Support**: Support for multiple currencies with exchange rates
- **Reports**: Detailed financial reports and analytics
- **Mobile Responsive**: Full mobile compatibility

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js, HTML5/CSS3/JavaScript
- **Database**: MySQL 8.0
- **Build Tool**: Maven
- **Security**: BCrypt password encryption, CSRF protection

## Prerequisites

Before running the application, make sure you have:

1. **Java 17** or higher installed
2. **Maven 3.6+** installed
3. **MySQL 8.0+** running locally
4. **Git** for version control

## Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd personal-finance-tracker
```

### 2. Database Setup
1. Start MySQL server
2. Create database:
```sql
CREATE DATABASE personal_finance CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/personal_finance?createDatabaseIfNotExist=true&serverTimezone=UTC&useSSL=false
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 4. Run the Application
```bash
# Using Maven
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/personal-finance-tracker-0.0.1-SNAPSHOT.jar
```

### 5. Access the Application
- Open your browser and go to: `http://localhost:8080`
- Default admin credentials: `admin / admin123`

## Project Structure

```
personal-finance-tracker/
├── src/main/java/com/personalfinance/
│   ├── PersonalFinanceTrackerApplication.java
│   ├── config/                 # Security and data initialization
│   ├── controller/             # Web and API controllers
│   ├── dto/                    # Data Transfer Objects
│   ├── entity/                 # JPA entities
│   ├── repository/             # Data repositories
│   └── service/                # Business logic services
├── src/main/resources/
│   ├── static/                 # CSS, JS, images
│   ├── templates/              # Thymeleaf templates
│   └── application.properties  # Configuration
└── pom.xml                     # Maven dependencies
```

## Database Schema

### Main Entities
- **Users**: User accounts with authentication
- **Categories**: Income/expense categories
- **Transactions**: Financial transactions
- **Budgets**: Monthly budget limits by category
- **RecurringTransactions**: Automated recurring transactions

### Entity Relationships
- User → Transactions (One-to-Many)
- User → Budgets (One-to-Many)
- User → RecurringTransactions (One-to-Many)
- Category → Transactions (One-to-Many)
- Category → Budgets (One-to-Many)

## API Endpoints

### Authentication
- `GET /login` - Login page
- `POST /login` - Authenticate user
- `GET /register` - Registration page
- `POST /register` - Register new user
- `POST /logout` - Logout user

### Dashboard
- `GET /dashboard` - Main dashboard
- `GET /api/dashboard/chart-data` - Chart data (JSON)
- `GET /api/dashboard/summary` - Dashboard summary (JSON)

### Transactions
- `GET /transactions` - List transactions with filtering
- `GET /transactions/new` - New transaction form
- `POST /transactions` - Save transaction
- `GET /transactions/{id}/edit` - Edit transaction form
- `POST /transactions/{id}/delete` - Delete transaction

### Budgets
- `GET /budgets` - List budgets with filtering
- `GET /budgets/new` - New budget form
- `POST /budgets` - Save budget
- `GET /budgets/{id}/edit` - Edit budget form
- `POST /budgets/{id}/delete` - Delete budget

## Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/personal_finance
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# File Upload Configuration
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## Security Features

- **Password Encryption**: BCrypt hashing
- **Session Management**: Spring Security sessions
- **CSRF Protection**: Built-in CSRF tokens
- **Role-Based Access**: User and Admin roles
- **Input Validation**: Server-side validation with Bean Validation

## Development

### Adding New Features

1. **Create Entity**: Add JPA entity in `entity` package
2. **Create Repository**: Add Spring Data repository in `repository` package
3. **Create Service**: Add business logic in `service` package
4. **Create Controller**: Add web controller in `controller` package
5. **Create Templates**: Add Thymeleaf templates in `templates` folder

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package -Pproduction
```

## Default Data

The application initializes with:

### Default Admin User
- Username: `admin`
- Password: `admin123`
- Role: `ADMIN`

### Default Categories

**Income Categories:**
- Salary
- Freelance
- Investment
- Other Income

**Expense Categories:**
- Food & Dining
- Transportation
- Shopping
- Entertainment
- Bills & Utilities
- Healthcare
- Education
- Travel
- Other Expenses

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure MySQL is running
   - Check database credentials in `application.properties`
   - Verify database exists

2. **Port Already in Use**
   - Change port in `application.properties`: `server.port=8081`
   - Or kill process using port 8080

3. **Static Resources Not Loading**
   - Check file paths in templates
   - Ensure files are in `src/main/resources/static/`

4. **Authentication Issues**
   - Clear browser cookies/cache
   - Check user credentials
   - Verify database user table

## Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature-name`
3. Commit changes: `git commit -am 'Add feature'`
4. Push to branch: `git push origin feature-name`
5. Submit pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For questions or issues:
1. Check the troubleshooting section
2. Review the code comments
3. Create an issue on GitHub
4. Check Spring Boot and MySQL documentation

---

**Happy Finance Tracking! 💰📊**