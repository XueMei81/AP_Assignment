package Class;

import java.time.Duration;
import java.time.LocalDateTime;

//class to keep the user's exercise logs
public class Exercise_Log {
    //initialize the variables

    private String profileID;
    private String exerciseType;
    private double calories;
    private int amountSets , logID;
    private double duration;
    private LocalDateTime timeStart, timeEnd, dateCreated;

    //constructor for create new exercise
    public Exercise_Log(String p, String et, LocalDateTime dc, int as, int lid){
        profileID = p;
        exerciseType = et;
        dateCreated = dc;
        amountSets = as;
        duration = 0.0;
        calories = 0;
        timeStart = null;
        timeEnd = null;
        logID = lid;
    }

    //constructor for reading from file
    public Exercise_Log(String p, LocalDateTime dc,String et, int as, double d, LocalDateTime ts, LocalDateTime te, double c,int lid ){
        logID = lid;
        profileID = p;
        dateCreated = dc;
        exerciseType = et;
        amountSets = as;
        duration = d;
        calories = c;
        timeStart = ts;
        timeEnd = te;
    }

    //setter
    public void setExerciseType(String exerciseType) {
        this.exerciseType = exerciseType;
    }
    public void setAmountSets(int amountSets) {
        this.amountSets = amountSets;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    // Start and stop the timer to calculate the duration (for time-based exercises)
    public void startTimer() {
        this.timeStart = LocalDateTime.now().withNano(0);  // Record the start time
    }

    public void stopTimer() {
        this.timeEnd =LocalDateTime.now().withNano(0);  // Record the end time

        // Calculate the duration in minutes
        if (this.timeStart != null && this.timeEnd != null) {
            Duration duration = Duration.between(this.timeStart, this.timeEnd);
            this.duration = duration.toSeconds() / 60.0;  // Duration in minutes
        }
    }
    public void setLogID (int logID){
        this.logID = logID;
    }

    //getter
    public String getProfile(){
        return profileID;
    }
    public String getExerciseType() {
        return exerciseType;
    }
    public int getAmountSets(){
        return amountSets;
    }
    public double getDuration() {
        return duration;
    }
    public double getCalories() {
        return calories;
    }
    public LocalDateTime getTimeEnd() {
        return timeEnd;
    }
    public LocalDateTime getTimeStart() {
        return timeStart;
    }

    public int getLogID() {
        return logID;
    }

    // Calculate the total calories burned
    public void calculateTotalCalories(double c) {
        if (amountSets != 0){
            this.calories = c * amountSets;
        }else{
            this.calories = c * duration;
        }
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public String toString() {
        return "Exercise_Log{" +
                "profileID='" + profileID + '\'' +
                ", dateCreated='" + dateCreated + '\'' +
                ", exerciseType='" + exerciseType + '\'' +
                ", amountSets=" + amountSets +
                ", duration=" + duration +
                ", timeStart=" + timeStart +
                ", timeEnd=" + timeEnd +
                ", calories=" + calories +
                '}';
    }
}
