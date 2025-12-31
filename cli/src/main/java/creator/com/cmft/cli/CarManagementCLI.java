package creator.com.cmft.cli;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * CLI application for Car Management & Fuel Tracking.
 * Uses java.net.http.HttpClient to communicate with the backend API.
 * Includes improved error handling and user-friendly messages.
 */
public class CarManagementCLI {
    private static final String BASE_URL = "http://localhost:8080/backend";
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            System.exit(1);
            return;
        }

        String command = args[0];

        try {
            switch (command) {
                case "create-car":
                    handleCreateCar(args);
                    break;
                case "add-fuel":
                    handleAddFuel(args);
                    break;
                case "fuel-stats":
                    handleFuelStats(args);
                    break;
                case "list-cars":
                    handleListCars();
                    break;
                default:
                    System.err.println("Unknown command: " + command);
                    printUsage();
                    System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void handleCreateCar(String[] args) throws Exception {
        String brand = getArgValue(args, "--brand");
        String model = getArgValue(args, "--model");
        String yearStr = getArgValue(args, "--year");

        if (brand == null || model == null || yearStr == null) {
            System.err.println("Error: --brand, --model, and --year are required");
            System.err.println("Usage: create-car --brand <brand> --model <model> --year <year>");
            System.exit(1);
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            System.err.println("Error: --year must be a valid integer");
            System.exit(1);
            return;
        }

        Map<String, Object> carData = new HashMap<>();
        carData.put("brand", brand);
        carData.put("model", model);
        carData.put("year", year);

        String jsonBody = gson.toJson(carData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cars"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            JsonObject car = gson.fromJson(response.body(), JsonObject.class);
            System.out.println("Car created successfully!");
            System.out.println("ID: " + car.get("id").getAsLong());
            System.out.println("Brand: " + car.get("brand").getAsString());
            System.out.println("Model: " + car.get("model").getAsString());
            System.out.println("Year: " + car.get("year").getAsInt());
        } else {
            printErrorResponse(response);
            System.exit(1);
        }
    }

    private static void handleAddFuel(String[] args) throws Exception {
        String carIdStr = getArgValue(args, "--carId");
        String litersStr = getArgValue(args, "--liters");
        String priceStr = getArgValue(args, "--price");
        String odometerStr = getArgValue(args, "--odometer");

        if (carIdStr == null || litersStr == null || priceStr == null || odometerStr == null) {
            System.err.println("Error: --carId, --liters, --price, and --odometer are required");
            System.err.println("Usage: add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>");
            System.exit(1);
            return;
        }

        long carId;
        double liters;
        double price;
        int odometer;

        try {
            carId = Long.parseLong(carIdStr);
            liters = Double.parseDouble(litersStr);
            price = Double.parseDouble(priceStr);
            odometer = Integer.parseInt(odometerStr);
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format in arguments");
            System.exit(1);
            return;
        }

        if (liters <= 0) {
            System.err.println("Error: --liters must be greater than 0");
            System.exit(1);
            return;
        }
        if (price < 0) {
            System.err.println("Error: --price cannot be negative");
            System.exit(1);
            return;
        }
        if (odometer < 0) {
            System.err.println("Error: --odometer cannot be negative");
            System.exit(1);
            return;
        }

        Map<String, Object> fuelData = new HashMap<>();
        fuelData.put("liters", liters);
        fuelData.put("price", price);
        fuelData.put("odometer", odometer);

        String jsonBody = gson.toJson(fuelData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cars/" + carId + "/fuel"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            System.out.println("Fuel entry added successfully!");
        } else {
            printErrorResponse(response);
            System.exit(1);
        }
    }

    private static void handleFuelStats(String[] args) throws Exception {
        String carIdStr = getArgValue(args, "--carId");

        if (carIdStr == null) {
            System.err.println("Error: --carId is required");
            System.err.println("Usage: fuel-stats --carId <id>");
            System.exit(1);
            return;
        }

        long carId;
        try {
            carId = Long.parseLong(carIdStr);
        } catch (NumberFormatException e) {
            System.err.println("Error: --carId must be a valid number");
            System.exit(1);
            return;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cars/" + carId + "/fuel/stats"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JsonObject stats = gson.fromJson(response.body(), JsonObject.class);
            System.out.println("\n=== Fuel Statistics ===");
            System.out.printf("Total fuel: %.2f L%n", stats.get("totalFuel").getAsDouble());
            System.out.printf("Total cost: %.2f%n", stats.get("totalCost").getAsDouble());
            System.out.printf("Average consumption: %.2f L/100km%n", stats.get("averageConsumption").getAsDouble());
        } else if (response.statusCode() == 404) {
            System.err.println("Car not found with ID: " + carId);
            printErrorResponse(response);
            System.exit(1);
        } else {
            printErrorResponse(response);
            System.exit(1);
        }
    }

    private static void handleListCars() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cars"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            System.out.println("\n=== All Cars ===");
            System.out.println(response.body());
        } else {
            printErrorResponse(response);
            System.exit(1);
        }
    }

    private static String getArgValue(String[] args, String flag) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flag.equals(args[i])) {
                return args[i + 1];
            }
        }
        return null;
    }

    private static void printErrorResponse(HttpResponse<String> response) {
        try {
            JsonObject errorObj = gson.fromJson(response.body(), JsonObject.class);
            if (errorObj.has("error")) {
                System.err.println("Error: " + errorObj.get("error").getAsString());
            } else {
                System.err.println("Error: HTTP " + response.statusCode());
                System.err.println("Response: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Error: HTTP " + response.statusCode());
            System.err.println("Response: " + response.body());
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar cli.jar <command> [options]");
        System.out.println("\nCommands:");
        System.out.println("  create-car --brand <brand> --model <model> --year <year>");
        System.out.println("  add-fuel --carId <id> --liters <liters> --price <price> --odometer <odometer>");
        System.out.println("  fuel-stats --carId <id>");
        System.out.println("  list-cars");
    }
}
