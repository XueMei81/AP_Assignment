package Model;

//import all the classes
import Class.Exercise_Log;
import Class.Body_Stats;
import Class.Meal_Record;
import Class.Meals;
import Class.Fitness_Goal;
import Class.Exercise;
import Class.Profile;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;


public class DataReader {

    //Read method for Profile
    public List<Profile> readAndGetProfile (String profileID){
        List<Profile> profiles = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Profile.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] profileData = line.split(","); // Assuming CSV format
                if (profileData.length == 6) {
                    Profile profile = new Profile(
                            profileData[0].trim(), // Profile ID
                            profileData[1].trim(), // UserName
                            profileData[2].trim(), // Decrypted Password
                            profileData[3].trim(), // Email
                            profileData[4].trim(), // Gender
                            Integer.parseInt(profileData[5].trim()) // Age
                    );
                    // Add to the list based on the profileID
                    if (profileID.equalsIgnoreCase("all") || profile.getProfile_ID().equals(profileID)) {
                        profiles.add(profile);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }
        return profiles;
    }

    //Read method for Exercise Log
    public List<Exercise_Log> readAndGetExerciseLogById(String profileID) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Exercise_Log> exerciseLogs = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Exercise_logs.txt"))) {
            String line;
            int logIDCounter =1;
            while ((line = reader.readLine()) != null) {
                String[] exerciselogData = line.split(",");
                if (exerciselogData.length == 8) {
                    String profileIDData= exerciselogData[0].trim(); // Profile ID
                    LocalDateTime dateCreated = LocalDateTime.parse(exerciselogData[1].trim(), formatter); // Date created
                    String exerciseType = exerciselogData[2].trim(); // Exercise Type
                    int amountSets = Integer.parseInt(exerciselogData[3].trim()); // Amount of sets
                    double duration = Double.parseDouble(exerciselogData[4].trim()); // Duration
                    String timeStartString = exerciselogData[5].trim(); //Time Start
                    String timeEndString = exerciselogData[6].trim(); //Time End
                    LocalDateTime timeStart = null;
                    LocalDateTime timeEnd = null;

                    // Handle "null" string or empty strings
                    if (timeStartString != null && !timeStartString.isEmpty() && !timeStartString.equals("null")) {
                        try {
                            timeStart = LocalDateTime.parse(timeStartString, formatter); // Time Start
                        } catch (DateTimeParseException e) {
                            timeStart = null; // Handle invalid date format
                        }
                    }
                    if (timeEndString != null && !timeEndString.isEmpty() && !timeEndString.equals("null")) {
                        try {
                            timeEnd = LocalDateTime.parse(timeEndString, formatter); // Time End
                        } catch (DateTimeParseException e) {
                            timeEnd = null; // Handle invalid date format
                        }
                    }
                    double caloriesBurned =Double.parseDouble(exerciselogData[7].trim()); // Calories burned
                    Exercise_Log exerciseLog = new Exercise_Log(profileIDData, dateCreated, exerciseType, amountSets, duration,
                            timeStart, timeEnd, caloriesBurned, logIDCounter);

                    // Add to the list based on the profileID
                    if (profileID.equalsIgnoreCase("all") || exerciseLog.getProfile().equals(profileID)) {
                        exerciseLogs.add(exerciseLog);
                    }

                    logIDCounter++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }

        return exerciseLogs;
    }

    //Read method for body stats
    public List<Body_Stats> readAndGetBodyStatsById(String profileID) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Body_Stats> bodyStatsList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Body_Stats"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] bodystatsData = line.split(",");
                if (bodystatsData.length == 5) {
                    Body_Stats bodyStats = new Body_Stats(
                            bodystatsData[0].trim(), // Profile ID
                            Double.parseDouble(bodystatsData[1].trim()), // Height
                            Double.parseDouble(bodystatsData[2].trim()), // Weight
                            Double.parseDouble(bodystatsData[3].trim()), // Body Fat
                            LocalDateTime.parse(bodystatsData[4].trim(), formatter) // Date recorded
                    );

                    // Add to the list based on the profileID
                    if (profileID.equalsIgnoreCase("all") || bodyStats.getProfile().equals(profileID)) {
                        bodyStatsList.add(bodyStats);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }
        return bodyStatsList;
    }

    //Read method for Meals record
    public List<Meal_Record> readAndGetMealRecordById(String profileID) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Meal_Record> mealRecords = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Meal_log.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] mealLogData = line.split(",");
                if (mealLogData.length >= 5) { // Ensure at least basic fields are present
                    String mealProfileID = mealLogData[0].trim(); // Profile ID

                    // Check if we need to add this record
                    if (profileID.equalsIgnoreCase("all") || mealProfileID.equals(profileID)) {
                        String dateRecorded = mealLogData[1].trim(); // Date recorded

                        // Extract macronutrient totals
                        double totalProtein = Double.parseDouble(mealLogData[2].trim());
                        double totalCarbs = Double.parseDouble(mealLogData[3].trim());
                        double totalFats = Double.parseDouble(mealLogData[4].trim());

                        // Extract food items (food name, portion size, calories)
                        List<Meals> foodItems = new ArrayList<>();
                        for (int i = 5; i < mealLogData.length; i += 3) {
                            String foodName = mealLogData[i].trim(); // Food name
                            double portionSize = Double.parseDouble(mealLogData[i + 1].trim()); // Portion size (g)
                            double calories = Double.parseDouble(mealLogData[i + 2].trim()); // Calories
                            // Create Meals object and add to the list
                            foodItems.add(new Meals(foodName, 0, 0, 0, calories, portionSize)); // Macronutrients set to 0
                        }

                        // Parse date
                        LocalDateTime dateTime = LocalDateTime.parse(dateRecorded, formatter);

                        // Create Meal_Record using the constructor
                        Meal_Record mealRecord = new Meal_Record(mealProfileID, dateTime, totalProtein, totalCarbs, totalFats, foodItems);

                        // Add the meal record to the list
                        mealRecords.add(mealRecord);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }
        return mealRecords;
    }


    //Read and get Fitness goal data
    public List<Fitness_Goal> readAndGetFitnessGoalsByID(String profileID) {
        List<Fitness_Goal> fitnessGoals = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Fitness_goals.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fitnessGoalData = line.split(",");
                if (fitnessGoalData.length == 10) { // Ensure the expected number of fields
                    String goalProfileID = fitnessGoalData[0].trim(); // Profile ID

                    // Check if we should include this record
                    if (profileID.equalsIgnoreCase("all") || goalProfileID.equals(profileID)) {
                        double weightTarget = Double.parseDouble(fitnessGoalData[1].trim()); // Weight Target
                        double caloriesBurnedTarget = Double.parseDouble(fitnessGoalData[2].trim()); // Calories Burned Target
                        double bodyFatTarget = Double.parseDouble(fitnessGoalData[3].trim()); // Body Fat Target
                        double weightRecorded = Double.parseDouble(fitnessGoalData[4].trim()); // Weight Recorded
                        double caloriesBurnedRecorded = Double.parseDouble(fitnessGoalData[5].trim()); // Calories Burned Recorded
                        double bodyFatRecorded = Double.parseDouble(fitnessGoalData[6].trim()); // Body Fat Recorded
                        LocalDate weightDate = parseDate(fitnessGoalData[7].trim(), formatter); //Weight goal updated date
                        LocalDate caloriesDate = parseDate(fitnessGoalData[8].trim(), formatter); //Calories burned goal updated date
                        LocalDate bodyFatDate = parseDate(fitnessGoalData[9].trim(), formatter); //Body fat goal updated date

                        // Create Fitness_Goal object and add to the list
                        Fitness_Goal fitnessGoal = new Fitness_Goal(goalProfileID, weightTarget, caloriesBurnedTarget, bodyFatTarget,
                                weightRecorded, caloriesBurnedRecorded, bodyFatRecorded,
                                weightDate, caloriesDate,bodyFatDate);
                        fitnessGoals.add(fitnessGoal);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }
        return fitnessGoals;
    }

    // Helper method to parse date strings gracefully
    private LocalDate parseDate(String dateStr, DateTimeFormatter formatter) {
        if (dateStr == null || dateStr.equalsIgnoreCase("N/A")) {
            return null; // Return null for invalid or missing dates
        }
        try {
            return LocalDate.parse(dateStr, formatter);
        } catch (DateTimeParseException e) {
            e.printStackTrace(); // Log the error for debugging
            return null; // Return null for invalid date formats
        }
    }

    //Read and get Exercise Data
    public List<Exercise> readAndGetExercise() {
        List<Exercise> exerciseInfo = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/Data/Exercise.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] exerciseData = line.split(",");
                if (exerciseData.length == 3) {
                    String exerciseType = exerciseData[0].trim(); // Profile ID
                    String calculationMethod = exerciseData[1].trim(); // Calculation Method
                    double caloriesBurned = Double.parseDouble(exerciseData[2].trim()); // Calories Burned per rep/minutes

                    // Create Fitness_Goal object and add to the list
                    Exercise exerciseDataFull = new Exercise(exerciseType, calculationMethod, caloriesBurned);
                    exerciseInfo.add(exerciseDataFull);
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log the error for debugging
        }
        return exerciseInfo;
    }
}
