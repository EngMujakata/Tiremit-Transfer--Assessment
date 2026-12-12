# Wiremit Transfer Service

A Spring Boot REST API for managing customer money transfers. This project was developed as part of the Wiremit Graduate Trainee Engineering practical assessment.

The solution includes a PostgreSQL database schema, sample data, transfer fee calculation, REST API endpoints, SQL reporting queries, automated tests, a browser demonstration interface, Docker configuration and GitHub Actions CI.

## 1. Technology Stack

- Java 25
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- JUnit
- Docker and Docker Compose
- GitHub Actions
- Postman

## 2. Prerequisites

The following tools are required to run and test the application:

- JDK 25
- IntelliJ IDEA or another Java IDE
- Maven
- PostgreSQL 18, or Docker Desktop for the containerised setup
- Postman (for testing REST API endpoints)
- A modern web browser (for accessing the browser interface)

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

The application runs on:

`http://localhost:8080`

The application initialises the database schema and sample data using the SQL files in `src/main/resources`.

## 4. Testing the Application: Browser Interface and Postman

The application can be tested in two ways:

- Through the browser-based demonstration interface.
- Directly through the REST API using Postman.

### 4.1 Browser Interface

After starting the application, open the following URL in your browser:

`http://localhost:8080/`

This opens the application's browser-based demonstration page.

The health check is available at:

`http://localhost:8080/health`

The health endpoint reports the application status and checks database connectivity.

### 4.2 Testing REST APIs with Postman

Ensure the Spring Boot application is running before sending requests from Postman.

Use the following base URL for the API requests:

`http://localhost:8080`

#### API 1: Health Check

- Method: `GET`
- URL: `http://localhost:8080/health`

Checks whether the application is running and can connect to the database.

#### API 2: Create a Transfer

- Method: `POST`
- URL: `http://localhost:8080/transfers`
- In Postman, select **Body → raw → JSON**.

Example request:

```json
{
  "customerId": 1,
  "recipientId": 1,
  "amount": 100.00
}
```

Expected result: `201 Created` when the customer, recipient and transfer amount are valid.

A successful response contains the created transfer details, including the calculated fee, total amount and transfer status.

#### API 3: Retrieve a Transfer

- Method: `GET`
- URL: `http://localhost:8080/transfers/1`

Retrieves the transfer with ID `1`.

Expected result:

- `200 OK` if the transfer exists.
- `404 Not Found` if the transfer does not exist.

#### API 4: Cancel a Transfer

- Method: `PATCH`
- URL: `http://localhost:8080/transfers/1/cancel`

Attempts to cancel the specified transfer.

Expected result:

- `200 OK` if the transfer is successfully cancelled.
- `409 Conflict` if the transfer cannot be cancelled because its status is not `PENDING`.
- `404 Not Found` if the transfer does not exist.

Only transfers with `PENDING` status can be cancelled.

#### API 5: List Customer Transfers

- Method: `GET`
- URL: `http://localhost:8080/customers/1/transfers`

Retrieves the transfers belonging to customer `1`, ordered from newest to oldest.

An optional status filter is supported:

`http://localhost:8080/customers/1/transfers?status=PENDING`

This retrieves only pending transfers for the specified customer.

### 4.3 Validation and Error Handling Tests

The following scenarios can also be tested using Postman:

1. Submit a transfer below the minimum amount of USD 10.00.
2. Submit a transfer above the maximum amount of USD 1,000.00.
3. Submit a transfer using a customer ID that does not exist.
4. Submit a transfer using a recipient ID that does not exist or does not belong to the specified customer.
5. Attempt to cancel a transfer that is not in `PENDING` status.
6. Retrieve a transfer using an ID that does not exist.

These scenarios demonstrate the application's input validation, business rules and error handling.

**Note:** The example IDs assume the sample database records are present. Use IDs returned by the database or API if the sample records differ. For the cancellation test, use a transfer that is still in `PENDING` status.

## 5. Transfer Fee Calculation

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

## 6. REST API Endpoints

### Health check

`GET /health`

Checks the application status and database connectivity.

### Create a transfer

`POST /transfers`

Creates a new money transfer.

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

## 7. Database Design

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

## 8. Required SQL Reporting Queries

The `queries.sql` file contains the following reports:

1. **Pending transfers older than one hour:** Returns pending transfers older than one hour, including customer and recipient names.
2. **Current-month customer totals:** Calculates each customer's transfer amounts and fees for the current month, ordered by total transfer amount in descending order.
3. **Customers who have never sent a transfer:** Identifies customers without any associated transfer records.

## 9. Automated Tests

Run the tests from the project directory:

```bash
mvn test
```

The tests cover application functionality, including transfer fee calculations and API validation.

Review the test results to confirm that the build completes successfully.

## 10. Docker Compose

Docker Compose is provided to run the API and PostgreSQL database together.

1. Install and start Docker Desktop.
2. Copy `.env.example` to `.env`.
3. Set the required database environment values in `.env`.
4. Run:

```bash
docker compose up --build
```

Docker Compose starts the PostgreSQL database and Spring Boot API. The database is configured using the environment values, and the API starts after the database becomes healthy.

The API is available at:

`http://localhost:8080`

The browser demonstration interface is available at:

`http://localhost:8080/`

The health check is available at:

`http://localhost:8080/health`

To stop the containers:

```bash
docker compose down
```

To remove the database volume and its stored data:

```bash
docker compose down -v
```

**Important:** The `docker compose down -v` command deletes the stored database volume and its data. Do not run it if you need to preserve the data.

Do not commit `.env` or real credentials to the repository. Commit `.env.example` instead.

## 11. Continuous Integration

The project includes a GitHub Actions workflow at:

`.github/workflows/ci.yml`

The workflow runs automated tests when changes are pushed to the configured branch and when pull requests are opened.

This helps identify build and test failures before changes are merged.

## 12. Project Structure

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

## 13. Engineering Decisions and Future Improvements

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

## 14. Assessment Focus

The implementation prioritises the assessment's core requirements:

- Database design and data integrity.
- Transfer fee calculation.
- Transfer validation and business rules.
- REST API functionality.
- SQL reporting queries.
- Automated testing.
- Browser-based demonstration interface.
- Docker deployment configuration.
- Continuous integration.

The main objective is to provide a clear, maintainable and testable backend solution.

## 15. Submission Notes

Before submission:

- Run the application and verify the required endpoints.
- Open `http://localhost:8080/` to verify the browser interface.
- Open `http://localhost:8080/health` to check application and database connectivity.
- Use Postman to test the documented REST API endpoints.
- Run `mvn test` and check that all tests pass.
- Verify the Docker Compose setup where possible.
- Ensure the GitHub repository is public.
- Do not commit passwords, API keys or private customer information.
- Keep meaningful Git commits showing development progress.
