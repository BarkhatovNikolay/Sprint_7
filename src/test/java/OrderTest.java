import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderTest {
    private static final String URL_SERVER = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_ORDER = "/api/v1/orders";
    private final String[] color;

    public OrderTest(String[] color) {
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
    @Before
    @Step("Настройка URL")
    public void setUp(){
        RestAssured.baseURI = URL_SERVER;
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
    @Step("Создание заказа")
    private Response createOrder(Order order){
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(order)
                .post(CREATE_ORDER);
    }
    @Step("Получение листа заказа")
    private Response getOrderList(){
        return RestAssured.given()
                .get(CREATE_ORDER);
    }
    @Step("Проверка успешного заказа")
    public void verifyOrderCreateSuccess(Response response){
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }
    @Step("Проверка списка заказа")
    public void verifyOrderListSuccess(Response response){
        response.then()
                .statusCode(200)
                .body("orders", notNullValue());
    }
    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void orderWithDifferentColorsReturnTrack(){
        Order order = createOrderWithColor(color);
        Response response = createOrder(order);
        verifyOrderCreateSuccess(response);
    }
    @Test
    @DisplayName("Получение списка заказа")
    public void getOrderListReturnOrders(){
        Response response = getOrderList();
        verifyOrderListSuccess(response);
    }

}

