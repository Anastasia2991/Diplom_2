import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

public class CreateOrderTest {
    private User user;
    private Order ingredients;
    private UserSteps userSteps ;
    private OrderSteps  orderSteps ;
    private String token;

    @Before
    @Description("Создание пользователя для заказа")
    public void setupOrder(){
        userSteps = new UserSteps ();
        orderSteps = new OrderSteps ();
        user = UserGenerate.getRandomUser();
        ValidatableResponse responseCreate =  userSteps.create(user)
                .statusCode(SC_OK);

        token = responseCreate.extract().path("accessToken");
    }

    @After
    @Description("Удаление созданного пользователя")
    public void deleteUserOrder(){
        userSteps.delete(token).statusCode(SC_ACCEPTED);
    }


    @Test
    @DisplayName("Создание заказа авторизованного пользователя")
    @Description("Создание заказа с валидными ингредиентами и авторизацией")
    public void createOrderWithAuthAndIngredientsPositive(){
        ingredients = Order.makeIngredients();

        ValidatableResponse responseCreateOrder = orderSteps.create(ingredients,token)
                .statusCode(SC_OK);

        boolean isOk = responseCreateOrder.extract().path("success");

        assertTrue(isOk);

    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Создание заказа с валидными ингредиентами без авторизации")
    public void createOrderWithoutAuth(){
        ingredients = Order.makeIngredients();

        // По документации заказ может делать только авторизованный пользак
        orderSteps.createWithoutAuth(ingredients)
                .statusCode(SC_UNAUTHORIZED);
    }


    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Создание заказа с авторизацией без ингридиентов")
    public void createOrderWithoutIngredient(){
        ValidatableResponse response = orderSteps.createWithAuthWithoutIngredient(token)
                .statusCode(SC_BAD_REQUEST);
        boolean isFalse = response.extract().path("success");
        String actualMessage = response.extract().path("message");
        String expected = "Ingredient ids must be provided";

        assertFalse(isFalse);
        assertEquals(expected,actualMessage);
    }


    @Test
    @DisplayName("Создание заказа с некорректным хэшем ингредиента")
    @Description("Создание заказа с авторизацией и некоректным хэшом ингридиентов")
    public void createOrderWithIncorrectIngredient(){
        ingredients = Order.makeIngredientsWithIncorrectHash();

        orderSteps.createWithAuthWithIncorrectHashIngredient(ingredients,token)
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }
}