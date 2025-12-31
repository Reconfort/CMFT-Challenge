# How to Run the (CMFT) Car Management & Fuel Tracking System

## Prerequisites
- Java 25 (or compatible version)
- Maven 3.x

## Step 1: Build the Project

Build all modules:
```bash
mvn clean package
```

This will create:
- `backend/target/backend-1.0-SNAPSHOT.war` - Backend WAR file
- `cli/target/cli-1.0-SNAPSHOT.jar` - CLI executable JAR

## Step 2: Start the Backend Server

### Option A: Using Tomcat Maven Plugin (Recommended for Development)

From the project root:
```bash
cd backend
mvn tomcat7:run
```

Or from the project root directly:
```bash
mvn -pl backend tomcat7:run
```

The server will start on `http://localhost:8080/backend`

### Option B: Deploy to External Tomcat

1. Copy the WAR file to Tomcat's webapps directory:
```bash
cp backend/target/backend-1.0-SNAPSHOT.war /path/to/tomcat/webapps/backend.war
```

2. Start Tomcat:
```bash
/path/to/tomcat/bin/startup.sh  # Linux/Mac
# or
/path/to/tomcat/bin/startup.bat  # Windows
```

3. The application will be available at `http://localhost:8080/backend`

## Step 3: Run CLI Commands

**Important:** Make sure the backend server is running before using the CLI.

### Run the CLI from the project root:

```bash
java -jar cli/target/cli-1.0-SNAPSHOT.jar <command> [options]
```

### Example Commands:

1. **Create a car:**
```bash
java -jar cli/target/cli-1.0-SNAPSHOT.jar create-car --brand Toyota --model Corolla --year 2018
```

2. **List all cars:**
```bash
java -jar cli/target/cli-1.0-SNAPSHOT.jar list-cars
```

3. **Add fuel entry:**
```bash
java -jar cli/target/cli-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 40 --price 52.5 --adometer 45000
```

4. **Get fuel statistics:**
```bash
java -jar cli/target/cli-1.0-SNAPSHOT.jar fuel-stats --carId 1
```

### Quick Start (Full Example):

**Terminal 1 - Start Backend:**
```bash
cd backend
mvn tomcat7:run
```

**Terminal 2 - Run CLI Commands:**
```bash
# Create a car
java -jar cli/target/cli-1.0-SNAPSHOT.jar create-car --brand Toyota --model Corolla --year 2018

# Add fuel entry (use the car ID from previous command, usually 1)
java -jar cli/target/cli-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 40 --price 52.5 --adometer 45000

# Add another fuel entry
java -jar cli/target/cli-1.0-SNAPSHOT.jar add-fuel --carId 1 --liters 45 --price 58.2 --adometer 45500

# Get fuel statistics
java -jar cli/target/cli-1.0-SNAPSHOT.jar fuel-stats --carId 1

# List all cars
java -jar cli/target/cli-1.0-SNAPSHOT.jar list-cars
```

## Available Endpoints

Once the backend is running, these endpoints are available:

- `POST /backend/api/cars` - Create a car
- `GET /backend/api/cars` - List all cars
- `POST /backend/api/cars/{id}/fuel` - Add fuel entry
- `GET /backend/servlet/fuel-stats?carId={id}` - Get fuel statistics (manual servlet)

## Troubleshooting

1. **Port 8080 already in use:**
    - Stop other applications using port 8080
    - Or change the port in `backend/pom.xml` (tomcat7 plugin configuration)

2. **CLI can't connect to server:**
    - Make sure the backend is running
    - Check that the server is accessible at `http://localhost:8080/backend`

3. **Build errors:**
    - Make sure you have Java 25 installed
    - Run `mvn clean package` to rebuild

