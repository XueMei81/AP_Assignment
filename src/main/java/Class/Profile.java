package Class;

//Class that keeps user's profile information
public class Profile {
    private String UserName, Password, Email, Gender, Profile_ID;
    private int Age;

    //Constructor
    public Profile (String Pid, String un, String p, String e, String g, int a){
        Profile_ID = Pid;
        UserName = un;
        Password = p;
        Email = e;
        Gender = g;
        Age = a;
    }

    //Constructor for Sign up
    public Profile (String Pid, String un, String p, String e){
        Profile_ID = Pid;
        UserName = un;
        Password = p;
        Email = e;
        Gender = null;
        Age = 0;
    }

    //setter
    public void setUserName (String un){
        UserName = un;
    }
    public void setProfile_ID (String Pid){
        Profile_ID = Pid;
    }
    public void setPassword (String p){
        Password = p;
    }
    public void setEmail (String e){
        Email = e;
    }
    public void setGender (String g){
        Gender = g;
    }
    public void setAge (int a){
        Age = a;
    }

    //getter
    public String getUserName(){
        return UserName;
    }
    public String getProfile_ID (){
        return Profile_ID;
    }
    public String getPassword (){
        return Password;
    }
    public String getEmail (){
        return Email;
    }
    public String getGender (){
        return Gender;
    }
    public int getAge (){
        return Age;
    }

}
