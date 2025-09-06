import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

public class CreateUserTest {
    private User user;
    private UserSteps userSteps;

    @Before
    public void setUser(){
        user = UserGenerate.getRandomUser();
        userSteps = new UserSteps();
    }

    @Test
    @DisplayName("Создание нового пользователя")
    @Description("Создание нового  пользователя и удаление его после проверок")
    public void createNewUser() {
        ValidatableResponse responseCreate = userSteps.create(user)
                .statusCode(SC_OK);
        boolean isOk = responseCreate.extract().path("success");
        String token = responseCreate.extract().path("accessToken");

        assertTrue(isOk);
        userSteps.delete(token).statusCode(SC_ACCEPTED);
    }

    @Test
    @DisplayName("Создание пользователя который уже зарегестрирован")
    @Description("Создание нового пользователя и повторная регестирация под его данными")
    public void createDuplicateUser(){
        String token = userSteps.create(user)
                .statusCode(SC_OK)
                .extract().path("accessToken") ;

        ValidatableResponse response = userSteps.create(user)
                .statusCode(SC_FORBIDDEN);

        String actualMessage = response.extract().path("message");
        boolean isFalse = response.extract().path("success");
        String expectedMessage = "User already exists";

        assertEquals("Сообщение,что пользователь уже существует", expectedMessage, actualMessage );
        assertFalse(isFalse);
        userSteps.delete(token).statusCode(SC_ACCEPTED);
    }

    @Test
    @DisplayName("Создание пользователя без поля name")
    @Description("Создание нового пользователя без поля, проверка кода ответа и текста ошибки")
    public void createUserWithoutName(){
        user = UserGenerate.getUserWithoutName();

        ValidatableResponse response = userSteps.create(user)
                .statusCode(SC_FORBIDDEN);

        String actualMessage = response.extract().path("message");
        boolean isFalse = response.extract().path("success");
        String expectedMessage = "Email, password and name are required fields";

        assertEquals("Ошибка,что не заполнено одно из полей", expectedMessage, actualMessage );
        assertFalse(isFalse);
    }


    @Test
    @DisplayName("Создание пользователя без поля email")
    @Description("Создание нового пользователя без поля email, проверка кода ответа и текста ошибки")
    public void createUserWithoutEmail(){
        user = UserGenerate.getUserWithoutEmail();

        ValidatableResponse response = userSteps.create(user)
                .statusCode(SC_FORBIDDEN);

        String actualMessage = response.extract().path("message");
        boolean isFalse = response.extract().path("success");
        String expectedMessage = "Email, password and name are required fields";

        assertEquals("Ошибка,что не заполнено одно из полей", expectedMessage, actualMessage );
        assertFalse(isFalse);
    }


    @Test
    @DisplayName("Создание пользователя без поля password")
    @Description("Создание нового пользователя без поля password и проверка кода ответа и текста ошибки")
    public void createUserWithoutPassword(){

        user = UserGenerate.getUserWithoutPassword();
        ValidatableResponse response = userSteps.create(user)
                .statusCode(SC_FORBIDDEN);

        String actualMessage = response.extract().path("message");
        boolean isFalse = response.extract().path("success");
        String expectedMessage = "Email, password and name are required fields";

        assertEquals("Ошибка,что не заполнено одно из полей", expectedMessage, actualMessage );
        assertFalse(isFalse); }
}