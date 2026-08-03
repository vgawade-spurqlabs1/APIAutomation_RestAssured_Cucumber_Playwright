# Restful Booker API Test Automation Framework

A BDD API test automation framework targeting the [Restful Booker Demo API](https://restful-booker.herokuapp.com/apidoc/index.html) built with Java, Rest-Assured, Cucumber BDD, and TestNG.

## Features
- **API Automation:** Powered by Rest-Assured for HTTP request execution and response validation.
- **BDD Framework:** Cucumber for executable, human-readable feature files.
- **TestNG Integration:** Reliable test suite orchestration and execution.
- **Dynamic Token Management:** Automatic REST-based token generation via `/auth` endpoint.
- **Data-Driven Testing:** Request bodies, query parameters, headers, and expected schemas externalized in JSON files.
- **Schema Validation:** Automated JSON Schema validation for API responses.
- **Reporting:** Generates Cucumber HTML reports and custom summary HTML reports in `test-output/`.

## Project Structure
```
api-automation/
├── FrameworkConfig.json           # Central framework configuration
├── BookingDetails.json            # Dynamic runtime data store (tokens, booking IDs)
├── pom.xml                       # Maven build configuration
├── README.md                     # Project documentation
├── bitbucket-pipelines.yml       # CI pipeline configuration
├── src/
│   └── test/
│       ├── java/
│       │   └── org/Spurqlabs/
│       │       ├── Core/          # Test context, hooks, and test runner
│       │       ├── Steps/         # Cucumber step definitions
│       │       └── Utils/         # REST utilities, config reader, token manager
│       └── resources/
│           ├── Features/          # Cucumber feature files (.feature)
│           ├── headers/           # Header configuration JSONs
│           ├── Query_Parameters/  # API query parameter JSONs
│           ├── Request_Bodies/    # API request body JSONs
│           └── Schema/            # JSON schema files for response validation
└── test-output/                   # Generated test execution reports
```

## Getting Started

### Prerequisites
- **Java 11+**
- **Maven 3.6+**

### Setup
1. **Clone the repository:**
   ```sh
   git clone https://github.com/vgawade-spurqlabs1/APIAutomation_RestAssured_Cucumber_Playwright.git
   ```
2. **Install dependencies:**
   ```sh
   mvn clean compile
   ```

### Running Tests
- **Run all API tests:**
  ```sh
  mvn test "-Dcucumber.filter.tags=@api"
  ```

## API Test Scenarios Included

| Feature | Description | Scenarios |
|---|---|---|
| `Auth.feature` | Token creation (`/auth`) | Valid credentials (200), Invalid credentials (200) |
| `CreateBooking.feature` | Booking creation (`/booking`) | Valid creation (200), Missing fields (500) |
| `GetBookingIds.feature` | Retrieve booking IDs (`/booking`) | All IDs (200), Filter by name (200) |
| `GetBooking.feature` | Retrieve single booking (`/booking/{id}`) | Valid ID (200), Invalid ID (404) |
| `UpdateBooking.feature` | Full update booking (`/booking/{id}`) | Valid token (200), Missing auth (403), Invalid token (403) |
| `PartialUpdateBooking.feature` | Partial update booking (`/booking/{id}`) | Valid token (200), Missing auth (403) |
| `DeleteBooking.feature` | Delete booking (`/booking/{id}`) | Valid token (201), Missing auth (403) |
| `HealthCheck.feature` | Health check (`/ping`) | Ping check (201) |

## Reports
After test execution, reports are saved to `test-output/`:
- **Cucumber HTML Report:** `test-output/CucumberReport.html`
- **Cucumber JSON Report:** `test-output/CucumberResult.json`
- **Custom HTML Report:** `test-output/api-custom-report.html`

Open `test-output/CucumberReport.html` in any web browser to inspect detailed step logs and API responses.
