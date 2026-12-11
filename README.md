# Wiremit Transfer Service

A Spring Boot REST API for managing customer money transfers. This project was developed as part of the Wiremit Graduate Trainee Engineering practical assessment.

The solution includes a PostgreSQL database schema, sample data, transfer fee calculation, REST API endpoints, SQL reporting queries, automated tests, a browser demo, Docker configuration and GitHub Actions CI.

## 1. Technology Stack

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- JUnit
- Docker and Docker Compose
- GitHub Actions

## 2. Prerequisites

- JDK version configured in `pom.xml`
- IntelliJ IDEA or another Java IDE
- Maven
- PostgreSQL, or Docker Desktop for the containerised setup
- Postman or another HTTP client for API testing

## 3. Running the Application Locally

### Database setup

1. Install and start PostgreSQL.
2. Create a database named `wiremit`.
3. Configure the database username and password using the application's environment configuration.
4. Ensure PostgreSQL is listening on port `5432`.

### Run the application

1. Open the project in IntelliJ IDEA.
2. Allow IntelliJ to load the Maven dependencies from `pom.xml`.
3. Configure the `DB_PASSWORD` environment variable in the application run configuration.
4. Confirm the database URL and username in `src/main/resources/application.properties`.
5. Run `TransferApplication.java`.

The API runs on:

`http://localhost:8080`

The application initialises the database schema and sample data using the SQL files in `src/main/resources`.

### Verify the application

Open:

`http://localhost:8080/health`

The health endpoint reports the application status and checks database connectivity.

The browser demonstration page is available at:

`http://localhost:8080/`

## 4. Transfer Fee Calculation

The assessment specifies the following fee rules:

- Transfer fee: 3% of the transfer amount.
- Minimum fee: USD 2.00.
- Minimum transfer amount: USD 10.00.
- Maximum transfer amount: USD 1,000.00.

The fee is calculated as:

`fee = max(amount × 0.03, 2.00)`

The total amount is:

`total = transfer amount + fee`

Expected examples:

| Transfer amount | Fee |
|---:|---:|
| USD 10.00 | USD 2.00 |
| USD 50.00 | USD 2.00 |
| USD 66.67 | USD 2.00 |
| USD 100.00 | USD 3.00 |
| USD 1,000.00 | USD 30.00 |

The implementation uses Java `BigDecimal` for monetary calculations to avoid floating-point precision issues.

## 5. REST API Endpoints

### Health check

`GET /health`

Checks the application status and database connectivity.

### Create a transfer

`POST /transfers`

Example request:

```json
{
  "customerId": 1,
  "recipientId": 1,
  "amount": 100.00
}
```

Validation includes:

- The customer must exist.
- The recipient must exist and belong to the specified customer.
- The transfer amount must be between USD 10.00 and USD 1,000.00.

A successful request calculates the fee and total amount, saves the transfer with `PENDING` status and returns HTTP `201 Created`.

Invalid requests return HTTP `400 Bad Request`.

### Get a transfer

`GET /transfers/{id}`

Retrieves a transfer by its ID.

Returns HTTP `404 Not Found` if the transfer does not exist.

### Cancel a transfer

`PATCH /transfers/{id}/cancel`

Cancels a transfer only when its current status is `PENDING`.

- Successful cancellation updates the status to `CANCELLED`.
- A transfer that cannot be cancelled because of its current status returns HTTP `409 Conflict`.
- A transfer that does not exist returns HTTP `404 Not Found`.

### List customer transfers

`GET /customers/{id}/transfers`

Retrieves a customer's transfers, ordered from newest to oldest.

An optional status filter is supported:

`GET /customers/1/transfers?status=PENDING`

## 6. Database Design

The database contains three main tables:

### Customers

Stores customer information, including names and email addresses.

### Recipients

Stores recipient information and links each recipient to a customer through a foreign key.

### Transfers

Stores transfer details, including:

- Customer ID
- Recipient ID
- Transfer amount
- Fee
- Total amount
- Transfer status
- Creation timestamp

Database constraints enforce required fields, valid transfer amounts and permitted transfer statuses. Foreign keys maintain relationships between the tables.

### Database scripts

- `src/main/resources/schema.sql` creates the database tables, constraints and indexes.
- `src/main/resources/sample_data.sql` inserts sample customers, recipients and transfers.
- `queries.sql` contains the assessment reporting queries.

The sample dataset includes at least three customers, four recipients and ten transfers with different statuses and dates.

## 7. Required SQL Reporting Queries

The `queries.sql` file contains the following reports:

1. **Pending transfers older than one hour:** Returns pending transfers older than one hour, including customer and recipient names.
2. **Current-month customer totals:** Calculates each customer's transfer amounts and fees for the current month, ordered by total transfer amount in descending order.
3. **Customers who have never sent a transfer:** Identifies customers without any associated transfer records.

## 8. Automated Tests

Run the tests from the project directory:

```bash
mvn test
```

The tests cover application functionality, including transfer fee calculations and API validation.

Review the test results to confirm that the build completes successfully.

## 9. Docker Compose

Docker Compose is provided to run the API and PostgreSQL database together.

1. Install and start Docker Desktop.
2. Copy `.env.example` to `.env`.
3. Set the required database environment values in `.env`.
4. Run:

```bash
docker compose up --build
```

The API is available at:

`http://localhost:8080`

To stop the containers:

```bash
docker compose down
```

To remove the database volume and its stored data:

```bash
docker compose down -v
```

**Important:** Do not commit `.env` or real credentials to the repository.

## 10. Continuous Integration

The project includes a GitHub Actions workflow at:

`.github/workflows/ci.yml`

The workflow runs automated tests when changes are pushed to the configured branch and when pull requests are opened.

This helps identify build and test failures before changes are merged.

## 11. Project Structure

```text
wiremit-transfer-assessment/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   ├── main/
│   │   ├── java/zw/co/wiremit/
│   │   │   └── Application, controllers, services,
│   │   │       entities and repositories
│   │   └── resources/
│   │       ├── static/index.html
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       └── sample_data.sql
│   └── test/
├── queries.sql
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── pom.xml
└── README.md
```

## 12. Engineering Decisions and Future Improvements

### Decisions

- PostgreSQL is used for relational data storage.
- Foreign keys and database constraints help protect data integrity.
- `BigDecimal` is used for monetary calculations.
- Transfer cancellation is restricted to transfers in `PENDING` status.
- Customer and recipient ownership is validated before a transfer is created.
- SQL reporting queries are kept separate for clarity and easier review.

### Future improvements

- Add authentication and role-based authorisation.
- Introduce transaction processing and payment-provider integration.
- Add pagination to customer transfer listings.
- Improve API documentation using OpenAPI/Swagger.
- Add structured logging and monitoring.
- Expand automated tests for edge cases and failure scenarios.

## 13. Assessment Focus

The implementation prioritises the assessment's core requirements: database design, fee calculation, transfer validation, REST API functionality, SQL reporting, automated testing and deployment configuration.

The main objective is to provide a clear, maintainable and testable backend solution.

## 14. Submission Notes

- Run the application and verify the required endpoints.
- Run `mvn test` and check that all tests pass.
- Verify the Docker Compose setup where possible.
- Ensure the GitHub repository is public.
- Do not commit passwords, API keys or private customer information.
- Keep meaningful Git commits showing development progress.

