
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;

public class CreateCourierTest extends BaseTest {
    private CourierApi courierApi = new CourierApi();
    private Courier courier;

      @After
    @Step("Удаление созданного курьера")
    public void tearDown() {
        if (courier != null && courier.getLogin() != null && courier.getPassword() != null) {
            courierApi.deleteCourierByCredentials(courier.getLogin(), courier.getPassword());
        }
    }

    @Step("Проверка успешного создания")
    private void verifyCreationSuccess(Response response) {
        response.then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @Step("Проверка ошибки дублирования")
    private void verifyDuplicateError(Response response) {
        response.then()
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @Step("Проверка ошибки отсутствия поля")
    private void verifyMissingFieldError(Response response) {
        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Курьера можно создать")
    public void createNewCourierReturnSuccess() {
        courier = CourierDataGenerator.getDefault();
        Response response = courierApi.createCourier(courier);
        verifyCreationSuccess(response);
    }

    @Test
    @DisplayName("нельзя создать два одинаковых курьера")
    public void impossibleDuplicateCourier() {
        courier = CourierDataGenerator.getDefault();
        courierApi.createCourier(courier);

        Courier duplicate = CourierDataGenerator.getDuplicate(courier);
        Response response = courierApi.createCourier(duplicate);
        verifyDuplicateError(response);
    }

    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ЛОГИНА)")
    public void createCourierWithoutLogin() {
        courier = CourierDataGenerator.getWithoutLogin();
        Response response = courierApi.createCourier(courier);
        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ПАРОЛЯ)")
    public void createCourierWithoutPassword() {
        courier = CourierDataGenerator.getWithoutPassword();
        Response response = courierApi.createCourier(courier);
        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ИМЕНИ)")
    public void createCourierWithoutFirstName() {
        courier = CourierDataGenerator.getWithoutFirstName();
        Response response = courierApi.createCourier(courier);
        verifyCreationSuccess(response);
    }
}