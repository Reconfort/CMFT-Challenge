package creator.com.cmft.cli;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class CarManagementCLI {
    private static final String BASE_URL = "http://localhost:8080/backend";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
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
                    System.out.println("Unknown command: " + command);
                    printUsage();
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void handleCreateCar(String[] args) throws Exception {
        String brand = getArgValue(args, "--brand");
        String model = getArgValue(args, "--model");
        String yearStr = getArgValue(args, "--year");

        if (brand == null || model == null || yearStr == null) {
            System.out.println("Usage: create-car --brand <brand> --model <model> --year <year>");
            return;
        }

        int year = Integer.parseInt(yearStr);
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
            System.out.println("Failed to create car. Status: " + response.statusCode());
            System.out.println("Response: " + response.body());
        }
    }

    private static void handleAddFuel(String[] args) throws Exception {
        String carIdStr = getArgValue(args, "--carId");
        String litersStr = getArgValue(args, "--liters");
        String priceStr = getArgValue(args, "--price");
        String adometerStr = getArgValue(args, "--adometer");

        if (carIdStr == null || litersStr == null || priceStr == null || adometerStr == null) {
            System.out.println("Usage: add-fuel --carId <id> --liters <liters> --price <price> --adometer <adometer>");
            return;
        }

        long carId = Long.parseLong(carIdStr);
        double liters = Double.parseDouble(litersStr);
        double price = Double.parseDouble(priceStr);
        int adometer = Integer.parseInt(adometerStr);

        Map<String, Object> fuelData = new HashMap<>();
        fuelData.put("liters", liters);
        fuelData.put("price", price);
        fuelData.put("adometer", adometer);

        String jsonBody = gson.toJson(fuelData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cars/" + carId + "/fuel"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            System.out.println("Fuel entry added successfully!");
            System.out.println("Response: " + response.body());
        } else {
            System.out.println("Failed to add fuel entry. Status: " + response.statusCode());
            System.out.println("Response: " + response.body());
        }
    }

    private static void handleFuelStats(String[] args) throws Exception {
        String carIdStr = getArgValue(args, "--carId");

        if (carIdStr == null) {
            System.out.println("Usage: fuel-stats --carId <id>");
            return;
        }

        long carId = Long.parseLong(carIdStr);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/servlet/fuel-stats?carId=" + carId))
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
            System.out.println("Car not found with ID: " + carId);
        } else {
            System.out.println("Failed to get fuel stats. Status: " + response.statusCode());
            System.out.println("Response: " + response.body());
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
            System.out.println("Failed to list cars. Status: " + response.statusCode());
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

    private static void printUsage() {
        System.out.println("Usage: java -jar cli.jar <command> [options]");
        System.out.println("\nCommands:");
        System.out.println("  create-car --brand <brand> --model <model> --year <year>");
        System.out.println("  add-fuel --carId <id> --liters <liters> --price <price> --adometer <adometer>");
        System.out.println("  fuel-stats --carId <id>");
        System.out.println("  list-cars");
    }
}
