import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.*;

public class GetOrdersTest {
    private OrderSteps orderSteps;
    private Order ingredients;
    private User user;
    private UserSteps userSteps;
    private String token;


    @Before
    @Description("Создание заказа авторизованным пользователем ")
    public void setupUsersOrders(){
        orderSteps = new OrderSteps();
        userSteps = new UserSteps();
        ingredients = Order.makeIngredients();
        user = UserGenerate.getRandomUser();

        ValidatableResponse responseCreate =  userSteps.create(user)
                .statusCode(SC_OK);
        token = responseCreate.extract().path("accessToken");

        orderSteps.create(ingredients,token);

    }

    @After
    @Description("Удаление пользователя")
    public void deletedUsersOrders(){
        userSteps.delete(token);
    }


    @Test
    @DisplayName("Получение заказа конкретного пользователя")
    @Description("Получение заказа авторизованного пользователя")
    public void getUserOrdersWithAuth(){
        ValidatableResponse response = orderSteps.getOrdersWithAuth(token)
                .statusCode(SC_OK);
        boolean isOk = response.extract().path("success");

        assertTrue(isOk);

    }

    @Test
    @DisplayName("Получение заказа без авторизации")
    @Description("Ошибка при получении заказа не авторизованного пользователя")
    public void getUserOrdersWithoutAuth(){
        ValidatableResponse response = orderSteps.getOrdersWithoutAuth()
                .statusCode(SC_UNAUTHORIZED);
        boolean isFalse = response.extract().path("success");
        String actualMessage = response.extract().path("message");
        String expected = "You should be authorised";

        assertFalse(isFalse);
        assertEquals(expected,actualMessage);}
}