package Class;

//Class to keep the exercise's information
public class Exercise {
    //initialize the variables
    private String exerciseType;
    private String calculationMethod;
    private double caloriesBurned;

    //constructor
    public Exercise(String et, String cm, double c){
        exerciseType = et;
        calculationMethod = cm;
        caloriesBurned = c;
    }

    //getter
    public String getExerciseType() {
        return exerciseType;
    }
    public double getCaloriesBurned() {
        return caloriesBurned;
    }

    public String getCalculationMethod() {
        return calculationMethod;
    }

    //setter
    public void setExerciseType(String exerciseType) {
        this.exerciseType = exerciseType;
    }
    public void setCaloriesBurned(double caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
    }
    public void setCalculationMethod(String calculationMethod) {
        this.calculationMethod = calculationMethod;
    }

}
