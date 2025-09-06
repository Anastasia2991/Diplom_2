import org.apache.commons.lang3.RandomStringUtils;

public class UserGenerate {

    //Случайны пользователь со всеми полями
    public static User getRandomUser(){
        return  new User(
                RandomStringUtils.randomAlphanumeric(5)+"@yandex.ru",
                RandomStringUtils.randomAlphanumeric(10),
                RandomStringUtils.randomAlphabetic(10)
        );
    }

    //Случайны пользователь без mail
    public static  User getUserWithoutEmail(){
        return  new User(
                "",
                RandomStringUtils.randomAlphanumeric(10),
                RandomStringUtils.randomAlphabetic(10)
        );
    }


    //Случайный пользователь без Name
    public static  User getUserWithoutName(){
        return  new User(
                RandomStringUtils.randomAlphanumeric(10)+"@yandex.ru",
                "",
                RandomStringUtils.randomAlphabetic(10)
        );
    }


    //Случайный пользователь без password
    public static  User getUserWithoutPassword(){
        return  new User(
                RandomStringUtils.randomAlphanumeric(10),
                RandomStringUtils.randomAlphabetic(10),
                ""
        );
    }

    public static User getUserForChange(User user){
        return new User("nadishka@yandex.ru", "Настя", "123456");
    }
}