# Car Management & Fuel Tracking System

Java servlet-based REST API with CLI client for managing cars and tracking fuel consumption.

## Prerequisites

- Java 25+
- Maven 3.x

## Quick Start

### Build

```bash
mvn clean package
```

Produces:
- `backend/target/backend-1.0-SNAPSHOT.war`
- `cli/target/cli-1.0-SNAPSHOT.jar`

### Run Backend

```bash
cd backend
mvn tomcat7:run
```

Server runs at `http://localhost:8080/backend`

### Use CLI

```bash
# Create a car
java -jar cli/target/cli-1.0-SNAPSHOT.jar create-car --brand Toyota --model Corolla --year 2018

# Add fuel entry
java -jar cli/target/cli-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000

# Get statistics
java -jar cli/target/cli-1.0-SNAPSHOT.jar fuel-stats --carId 1

# List all cars
java -jar cli/target/cli-1.0-SNAPSHOT.jar list-cars
```

## API Endpoints

**REST API:**
- `POST /backend/api/cars` - Create car
- `GET /backend/api/cars` - List all cars
- `POST /backend/api/cars/{id}/fuel` - Add fuel entry
- `GET /backend/api/cars/{id}/fuel/stats` - Get fuel statistics

**Manual Servlet:**
- `GET /backend/servlet/fuel-stats?carId={id}` - Get fuel statistics (demonstrates manual servlet lifecycle)

## CLI Commands

| Command | Description |
|--------|-------------|
| `create-car --brand <brand> --model <model> --year <year>` | Create a new car |
| `add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>` | Add fuel entry |
| `fuel-stats --carId <id>` | Get fuel statistics |
| `list-cars` | List all cars |

## Deployment

### External Tomcat

1. Copy WAR to Tomcat webapps:
   ```bash
   cp backend/target/backend-1.0-SNAPSHOT.war /path/to/tomcat/webapps/backend.war
   ```

2. Start Tomcat:
   ```bash
   /path/to/tomcat/bin/startup.sh  # Linux/Mac
   /path/to/tomcat/bin/startup.bat  # Windows
   ```

## Troubleshooting

**Port 8080 in use:**
- Stop conflicting services or change port in `backend/pom.xml`

**CLI connection failed:**
- Verify backend is running at `http://localhost:8080/backend`

**Build errors:**
- Ensure Java 25 is installed
- Run `mvn clean package`
