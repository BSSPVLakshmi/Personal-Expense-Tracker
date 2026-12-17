# Personal Expense Tracker

A full-stack web application built to manage personal expenses, track spending habits, and analyze expenses through interactive summaries and charts.

## Features

- Add, view, update, and delete expenses.
- Categorize expenses.
- View total expenses and total transaction count.
- Analyze spending by category.
- View monthly expense summaries.
- Identify the highest spending category.
- Calculate average monthly expenses.
- Input validation and error handling.
- Interactive dashboard with charts.

## Technologies Used

**Frontend**
- React.js
- JavaScript
- HTML
- CSS
- Recharts
- Axios

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- REST APIs
- Maven

**Database**
- MySQL

**Tools**
- Spring Tools for Eclipse
- VS Code
- Postman
- Git and GitHub

## Project Structure

```text
Personal-Expense-Tracker/
│
├── expense-tracker-backend/
│   └── src/
│
├── expense-tracker-frontend/
│   ├── src/
│   ├── public/
│   └── package.json
│
├── .gitignore
└── README.md
```

## Application Setup

### 1. Clone the Repository

```bash
git clone https://github.com/BSSPVLakshmi/Personal-Expense-Tracker.git
cd Personal-Expense-Tracker
```

### 2. Backend Setup

- Open the backend folder in Spring Tools for Eclipse.
- Configure your MySQL database credentials in `application.properties`.
- Create the database:

```sql
CREATE DATABASE expense_tracker;
```

- Run the Spring Boot application.
- Backend runs on:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open a terminal inside the frontend folder.

Install dependencies:

```bash
npm install
```

Start the React application:

```bash
npm start
```

Open the application in your browser using the local URL displayed in the terminal.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/expenses` | Get all expenses |
| GET | `/api/expenses/{id}` | Get expense by ID |
| POST | `/api/expenses` | Add an expense |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense |

Additional analytics endpoints provide expense summaries, category-wise spending, monthly spending, highest spending category, and average monthly expense.

## Future Enhancements

- User authentication and authorization.
- Monthly budget management.
- Expense export to Excel or PDF.
- Improved dashboard and filtering options.

## Author

**Lakshmi**

GitHub: https://github.com/BSSPVLakshmi