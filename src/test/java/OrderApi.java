import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class OrderApi extends BaseTest{

    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(CREATE_ORDER);
    }

    @Step("Получение списка заказов")
    public Response getOrderList() {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .get(CREATE_ORDER);
    }
}