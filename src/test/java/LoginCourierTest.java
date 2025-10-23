
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

public class LoginCourierTest extends BaseTest {
    private CourierApi courierApi = new CourierApi();
    private Courier testCourier;

    @Before
    @Step("Создание тестового курьера")
    public void createTestCourier() {
        testCourier = CourierDataGenerator.getDefault();
        courierApi.createCourier(testCourier);
    }

    @After
    @Step("Удаление тестового курьера")
    public void tearDown() {
        if (testCourier != null) {
            courierApi.deleteCourierByCredentials(testCourier.getLogin(), testCourier.getPassword());
        }
    }

    @Step("Проверка успешного логина")
    private void verifyLoginSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @Step("проверка ошибки логина")
    private void verifyLoginError(Response response) {
        response.then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Step("проверка ошибки отсутствия поля")
    private void verifyMissingFieldError(Response response) {
        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Успешный логин")
    public void successLoginCourier() {
        Response response = courierApi.loginCourier(testCourier);
        verifyLoginSuccess(response);
    }

    @Test
    @DisplayName("Логин без логина")
    public void loginCourierWithoutLogin() {
        Courier loginWithoutLogin = new Courier(null, testCourier.getPassword(), null);
        Response response = courierApi.loginCourier(loginWithoutLogin);
        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("Логин без пароля")
    public void loginCourierWithoutPassword() {
        Courier loginWithoutPassword = new Courier(testCourier.getLogin(), null, null);
        Response response = courierApi.loginCourier(loginWithoutPassword);
        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("логин с неверным паролем")
    public void loginCourierWithWrongPassword() {
        Courier wrongPasswordCourier = CourierDataGenerator.getWithWrongPassword();
        wrongPasswordCourier.setLogin(testCourier.getLogin());
        Response response = courierApi.loginCourier(wrongPasswordCourier);
        verifyLoginError(response);
    }

    @Test
    @DisplayName("логин с несуществующим логином")
    public void loginCourierWithNonExistLogin() {
        Courier nonExistCourier = new Courier("nonexistent_" + System.currentTimeMillis(),
                "password", null);
        Response response = courierApi.loginCourier(nonExistCourier);
        verifyLoginError(response);
    }
}