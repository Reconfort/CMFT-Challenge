package creator.com.cmft.api;

public class AddFuelRequest {
    private Double liters;
    private Double price;
    private Integer odometer;

    public AddFuelRequest() {
    }

    public AddFuelRequest(Double liters, Double price, Integer odometer) {
        this.liters = liters;
        this.price = price;
        this.odometer = odometer;
    }

    public Double getLiters() {
        return liters;
    }

    public void setLiters(Double liters) {
        this.liters = liters;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getOdometer() {
        return odometer;
    }

    public void setOdometer(Integer odometer) {
        this.odometer = odometer;
    }

    public void validate() {
        if (liters == null || liters <= 0) {
            throw new IllegalArgumentException("Liters must be greater than 0");
        }
        if (liters > 1000) {
            throw new IllegalArgumentException("Liters cannot exceed 1000");
        }
        if (price == null || price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (price > 10000) {
            throw new IllegalArgumentException("Price cannot exceed 10000");
        }
        if (odometer == null || odometer < 0) {
            throw new IllegalArgumentException("Odometer cannot be negative");
        }
        if (odometer > 10000000) {
            throw new IllegalArgumentException("Odometer cannot exceed 10,000,000");
        }
    }
}
