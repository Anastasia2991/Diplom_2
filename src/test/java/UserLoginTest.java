import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.*;

public class UserLoginTest {

    private User user;
    private UserSteps userSteps = new UserSteps();
    private UserData userData;
    private String token;


    @Before
    @Description("Создаю нового рандомного пользователя")
    public void setup(){
        user = UserGenerate.getRandomUser();
        ValidatableResponse response = userSteps.create(user)
                .statusCode(SC_OK);
        token = response.extract().path("accessToken");

    }
    @After
    @Description("Удаляю созданного пользователя")
    public void teardown(){
        userSteps.delete(token);
    }



    @Test
    @DisplayName("Логин пользователя")
    @Description("Логин пользователя с корректной учеткой")
    public void loginUser(){
        userData= UserData.from(user);
        ValidatableResponse responseLogin = userSteps.login(userData).statusCode(SC_OK);

        boolean isOk = responseLogin.extract().path("success");
        assertTrue(isOk);
    }

    @Test
    @DisplayName("Логин пользователя c неправильной почтой")
    @Description("Логин пользователя c неправильным Email")
    public void loginUserIncorrectEmail(){
        userData = UserData.withIncorrectEmail(user);
        ValidatableResponse responseLogin = userSteps.login(userData).statusCode(SC_UNAUTHORIZED);

        boolean isFalse = responseLogin.extract().path("success");
        String errorMessage = responseLogin.extract().path("message");

        String expected = "email or password are incorrect";
        assertFalse(isFalse);
        assertEquals("Текст ошибки должен совпадать",expected,errorMessage);
    }


    @Test
    @DisplayName("Логин пользователя c неправильным паролем")
    @Description("Логин пользователя c неправильным Password")
    public void loginUserIncorrectPassword(){
        userData = UserData.withIncorrectPassword(user);
        ValidatableResponse responseLogin = userSteps.login(userData).statusCode(SC_UNAUTHORIZED);

        boolean isFalse = responseLogin.extract().path("success");
        String errorMessage = responseLogin.extract().path("message");

        String expected = "email or password are incorrect";

        assertFalse(isFalse);
        assertEquals("Текст ошибки должен совпадать",expected,errorMessage);
    }
}
