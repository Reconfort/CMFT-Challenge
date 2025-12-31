package creator.com.cmft.model;

public class FuelEntry {
    private double liters;
    private double price;
    private int adometer;

    public FuelEntry(double liters, double price, int adometer){
        this.liters = liters;
        this.price = price;
        this.adometer = adometer;
    }

    //Getters and Setters
    public double getLiters(){
        return liters;
    }

    public void setLiters(double liters){
        this.liters = liters;
    }

    public double getPrice(){
        return price;
    }

    public void setPrice(double price){
        this.price = price;
    }

    public int getAdometer(){
        return adometer;
    }

    public void setAdometer(int adometer){
        this.adometer = adometer;
    }
}
