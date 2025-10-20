
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest extends BaseTest {
    private OrderApi orderApi = new OrderApi();
    private final String[] color;

    public OrderCreateTest(String[] color) {
        this.color = color;
    }
    @Parameterized.Parameters
    public static Object[][] getColours() {
        return new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK", "GREY"}},
                {new String[]{}}
        };
    }


    @Step("Создание заказа с цветом")
    private Order createOrderWithColor(String[] color){
        return new Order(
                "Tolik",
                "Testirovovich",
                "Gtetotam, 14 3",
                "4",
                "8 800 555 35 35",
                5,
                "2020-06-06",
                "mne dve v sirnom",
                color
        );
    }


    @Step("Проверка успешного заказа")
    public void verifyOrderCreateSuccess(Response response){
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void orderWithDifferentColorsReturnTrack(){
        Order order = createOrderWithColor(color);
        Response response = orderApi.createOrder(order);
        verifyOrderCreateSuccess(response);
    }


}

