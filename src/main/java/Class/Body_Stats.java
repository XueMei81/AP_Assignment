package Class;

import java.time.LocalDateTime;

//Class to keep user's body stats record
public class Body_Stats {
    private String profileID;
    private double height, weight, bodyfat;
    private LocalDateTime dateRecorded;
    //Constructor : For reading from file
    public Body_Stats(String profileID, double height, double weight, double bodyfat, LocalDateTime dateRecorded){
        this.profileID = profileID;
        this.height = height;
        this.weight = weight;
        this.bodyfat = bodyfat;
        this.dateRecorded = dateRecorded;
    }

    //setter
    public void setHeight(double height) {
        this.height = height;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setDateRecorded(LocalDateTime dateRecorded) {
        this.dateRecorded = dateRecorded;
    }

    //getter
    public String getProfile() {
        return profileID;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }

    public LocalDateTime getDateRecorded() {
        return dateRecorded;
    }

    public double getBodyfat() {return bodyfat;}


    public String toString() {
        return "Body_Stats{" +
                "profileID='" + profileID + '\'' +
                ", Height='" + height + '\'' +
                ", Weight=" + weight +'\'' +
                ", Body fat='" + bodyfat + '\'' +
                ", Date recorded=" + dateRecorded +
                '}';
    }
}
