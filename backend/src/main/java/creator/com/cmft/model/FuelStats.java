package creator.com.cmft.model;

public class FuelStats {
    private double totalFuel;
    private double totalCost;
    private double averageConsumption;

    public FuelStats(double totalFuel, double totalCost, double averageConsumption){
        this.totalFuel = totalFuel;
        this.totalCost = totalCost;
        this.averageConsumption = averageConsumption;
    }

    //Getters and Setters
    public double getTotalFuel(){
        return totalFuel;
    }

    public void setTotalFuel(double totalFuel){
        this.totalFuel = totalFuel;
    }

    public double getTotalCost(){
        return totalCost;
    }

    public void setTotalCost(double totalCost){
        this.totalCost = totalCost;
    }

    public double getAverageConsumption(){
        return averageConsumption;
    }

    public void setAverageConsumption(double averageConsumption){
        this.averageConsumption = averageConsumption;
    }
}

