package Class;


//Class that keeps the logged in profile id to access data all over the application
public class UserSession {
    private static UserSession instance;
    private String profile_id;

    // Private constructor to prevent direct instantiation
    private UserSession() {}

    // Method to get the single instance of UserSession
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    // Reset the session when logging out
    public static void logout() {
        instance = null; // This clears the current session
    }

    // Getter and Setter for profile_id
    public String getProfile_id() {
        return profile_id;
    }

    public void setProfile_id(String profile_id) {
        this.profile_id = profile_id;
    }

}
