package Class;

import java.time.LocalDate;

//Class to keep user's fitness goals record
public class Fitness_Goal {
    private String profileID;
    //initialize target variables
    private double weightTarget, caloriesTarget, bodyFatTarget;
    //initialize recorded variables
    private double weightRecorded, bodyFatRecorded, caloriesBurnedRecorded;
    //initialize date variables
    private LocalDate weightDate, bodyFatDate, caloriesDate;

    //constructor
    public Fitness_Goal(String p, double wt, double ct, double bft, double wr, double cbr, double bfr,  LocalDate wd, LocalDate cd, LocalDate bfd){
        profileID = p;
        weightTarget = wt;
        caloriesTarget = ct;
        bodyFatTarget = bft;
        weightRecorded = wr;
        caloriesBurnedRecorded = cbr ;
        bodyFatRecorded = bfr;
        weightDate = wd ;
        caloriesDate = cd;
        bodyFatDate = bfd ;
    }

    //setter
    public void setWeightTarget (double wt){
        weightTarget = wt;
    }
    public void setCaloriesTarget (double ct){
        caloriesTarget = ct;
    }
    public void setBodyFatTarget (double bft){
        bodyFatTarget = bft;
    }
    public void setWeightRecorded (double wr) {weightRecorded = wr;}
    public void setBodyFatRecorded (double bfr) {bodyFatRecorded = bfr;}
    public void setCaloriesBurnedRecorded (double cbr) {caloriesBurnedRecorded = cbr;}
    public void setWeightDate () {weightDate = LocalDate.now();}
    public void setBodyFatDate () {bodyFatDate = LocalDate.now();}
    public void setCaloriesDate () {caloriesDate = LocalDate.now();}


    //getter
    public String getProfile(){
        return profileID;
    }
    public double getWeightTarget (){
        return weightTarget;
    }
    public double getCaloriesTarget (){
        return caloriesTarget;
    }
    public double getBodyFatTarget (){
        return bodyFatTarget;
    }
    public double getWeightRecorded() {return weightRecorded;}
    public double getBodyFatRecorded() {return bodyFatRecorded;}
    public double getCaloriesBurnedRecorded() {return caloriesBurnedRecorded;}
    public LocalDate getWeightDate() {return weightDate;}
    public LocalDate getBodyFatDate() {return bodyFatDate;}
    public LocalDate getCaloriesDate() {return caloriesDate;}

    public String toString() {
        return "Fitness goal{" +
                "profileID='" + profileID + '\'' +
                ", weightTarget='" + weightTarget + '\'' +
                ", caloriesTarget='" + caloriesTarget + '\'' +
                ", bodyFatTarget=" + bodyFatTarget +
                '}';
    }
}
