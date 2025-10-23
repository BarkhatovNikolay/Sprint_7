
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.notNullValue;

public class OrderListTest extends BaseTest {
    private OrderApi orderApi = new OrderApi();

    @Step("Получение листа заказа")
    private Response getOrderList() {
        return orderApi.getOrderList();
    }
    @Step("Проверка списка заказа")
    public void verifyOrderListSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение списка заказа")
    public void getOrderListReturnOrders(){
        Response response = getOrderList();
        verifyOrderListSuccess(response);
    }
}
