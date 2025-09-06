public class UserData {

    private String email;
    private String password;

    public UserData(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public static UserData from(User user){
        return new UserData(user.getEmail(), user.getPassword());
    }

    public static UserData withIncorrectEmail(User user){
        return new UserData(user.getEmail() +"1", user.getPassword());
    }

    public static UserData withIncorrectPassword(User user){
        return new UserData(user.getEmail() , user.getPassword()+"1");
    }


}