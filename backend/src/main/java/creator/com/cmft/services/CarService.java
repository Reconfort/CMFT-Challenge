package creator.com.cmft.services;

import creator.com.cmft.model.Car;
import creator.com.cmft.model.FuelEntry;
import creator.com.cmft.model.FuelStats;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class CarService {
    private static CarService instance;
    private final Map<Long, Car> cars;
    private final AtomicLong idGenerator;

    private CarService(){
        cars = new HashMap<>();
        idGenerator = new AtomicLong(1);
    }

    public static synchronized CarService getInstance(){
        if(instance == null){
            instance = new CarService();
        }
        return instance;
    }

    // CARS METHODS
    public Car createCar(String brand, String model, int year){
        long id = idGenerator.getAndIncrement();
        Car car = new Car(id, brand, model, year);
        cars.put(id, car);
        return car;
    }

    public List<Car> getAllCars(){
        return new ArrayList<>(cars.values());
    }

    public Car getCarById(long id){
        return cars.get(id);
    }


    // FUEL METHODS
    public FuelEntry addFuelEntry(Long carId, double liters, double price, int adometer){
        Car car = cars.get(carId);
        if (car == null){
            return null;
        }

        FuelEntry entry = new FuelEntry(liters, price, adometer);
        car.addFuelEntry(entry);
        return entry;
    }

    public FuelStats getFuelStats(Long carId){
        Car car = cars.get(carId);
        if(car == null) {
            return null;
        }

        List<FuelEntry> entries = car.getFuelEntries();
        if (entries.isEmpty()){
            return new FuelStats(0, 0, 0);
        }

        double totalFuel = 0;
        double totalCost = 0;

        for (FuelEntry entry: entries){
            totalFuel += entry.getLiters();
            totalCost += entry.getPrice();
        }

        // Calculate average consumption (L/100km)
        double averageConsumption = 0;
        if (entries.size() >= 2) {
            // Sort by odometer to calculate distance
            List<FuelEntry> sortedEntries = new ArrayList<>(entries);
            sortedEntries.sort(Comparator.comparingInt(FuelEntry::getAdometer));

            int firstOdometer = sortedEntries.get(0).getAdometer();
            int lastOdometer = sortedEntries.get(sortedEntries.size() - 1).getAdometer();
            int distance = lastOdometer - firstOdometer;

            if (distance > 0) {
                averageConsumption = (totalFuel / distance) * 100;
            }
        }

        return new FuelStats(totalFuel, totalCost, averageConsumption);
    }
}