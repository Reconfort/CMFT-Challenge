package creator.com.cmft.services;

import creator.com.cmft.model.Car;
import creator.com.cmft.model.FuelEntry;
import creator.com.cmft.model.FuelStats;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for managing cars and fuel entries.
 */
public class CarService {
    private static CarService instance;
    private final Map<Long, Car> cars;
    private final AtomicLong idGenerator;

    private CarService(){
        cars = new ConcurrentHashMap<>();
        idGenerator = new AtomicLong(1);
    }

    public static synchronized CarService getInstance(){
        if(instance == null){
            instance = new CarService();
        }
        return instance;
    }

    public Car createCar(String brand, String model, Integer year){
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty");
        }
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be null or empty");
        }
        if (year == null || year < 1900 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 1900 and 2100");
        }

        long id = idGenerator.getAndIncrement();
        Car car = new Car(id, brand.trim(), model.trim(), year);
        cars.put(id, car);
        return car;
    }

    public List<Car> getAllCars(){
        return new ArrayList<>(cars.values());
    }

    public Car getCarById(Long id){
        if (id == null) {
            throw new IllegalArgumentException("Car ID cannot be null");
        }
        Car car = cars.get(id);
        if (car == null) {
            throw new NoSuchElementException("Car with id " + id + " not found");
        }
        return car;
    }

    public FuelEntry addFuelEntry(Long carId, Double liters, Double price, Integer odometer){
        if (carId == null) {
            throw new IllegalArgumentException("Car ID cannot be null");
        }
        if (liters == null || liters <= 0) {
            throw new IllegalArgumentException("Liters must be greater than 0");
        }
        if (price == null || price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (odometer == null || odometer < 0) {
            throw new IllegalArgumentException("Odometer cannot be negative");
        }

        Car car = getCarById(carId);
        FuelEntry entry = new FuelEntry(liters, price, odometer);
        car.addFuelEntry(entry);
        return entry;
    }

    public FuelStats getFuelStats(Long carId){
        if (carId == null) {
            throw new IllegalArgumentException("Car ID cannot be null");
        }

        Car car = getCarById(carId);
        List<FuelEntry> entries = car.getFuelEntries();
        
        if (entries.isEmpty()){
            return new FuelStats(0.0, 0.0, 0.0);
        }

        double totalFuel = 0.0;
        double totalCost = 0.0;

        for (FuelEntry entry: entries){
            totalFuel += entry.getLiters();
            totalCost += entry.getPrice();
        }

        double averageConsumption = 0.0;
        if (entries.size() >= 2) {
            List<FuelEntry> sortedEntries = new ArrayList<>(entries);
            sortedEntries.sort(Comparator.comparingInt(FuelEntry::getOdometer));

            int firstOdometer = sortedEntries.get(0).getOdometer();
            int lastOdometer = sortedEntries.get(sortedEntries.size() - 1).getOdometer();
            int distance = lastOdometer - firstOdometer;

            if (distance > 0) {
                averageConsumption = (totalFuel / distance) * 100.0;
            }
        }

        return new FuelStats(totalFuel, totalCost, averageConsumption);
    }
}
