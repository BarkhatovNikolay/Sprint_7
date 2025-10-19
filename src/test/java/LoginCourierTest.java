import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class LoginCourierTest {
    private static final String URL_SERVER = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_COURIER = "/api/v1/courier";
    private static final String LOGIN_COURIER = "/api/v1/courier/login";
    private static final String DELETE_COURIER = "/api/v1/courier/";
    private Courier courier;

    private void deleteCourier(String login, String password) {
        if (login == null || password == null) {
            return;
        }
        try {
            Courier loginForDelete = new Courier(login, password, null);
            Response loginResponse = RestAssured.given()
                    .header("content-type", "application/json")
                    .body(loginForDelete)
                    .post(LOGIN_COURIER);

            if (loginResponse.statusCode() == 200) {
                int courierId = loginResponse.body().jsonPath().getInt("id");
                RestAssured.delete(DELETE_COURIER + courierId);
                System.out.println("Courier deleted successfully: " + courierId);
            }
        } catch (Exception e) {
            System.out.println("Courier not found: " + e.getMessage());
        }
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = URL_SERVER;
    }

    @After
    public void tearDown() {

        if (courier != null) {
            deleteCourier(courier.getLogin(), courier.getPassword());
        }
    }

    @Step("Создание курьера")
    private Response createCourier(Courier courier) {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);
    }

    @Step("Логин курьера")
    private Response loginCourier(Courier courier) {
        return RestAssured.given()
                .header("Content-type", "application/json")
                .body(courier)
                .post(LOGIN_COURIER);
    }

    @Step("Проверка успешного логина")
    private void verifyLoginSuccess(Response response){
        response.then()
                .statusCode(200)
                .body("id", notNullValue());
    }
    @Step("проверка ошибки логина")
    private void verifyLoginError(Response response){
        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
    @Step("проверка ошибки отсутствия поля")
    private void verifyMissingFieldError(Response response){
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Успешный логин")
    public void successLoginCourier(){
        courier = CourierDataGenerator.getDefault();
        createCourier(courier);
        Response response = loginCourier(courier);
        verifyLoginSuccess(response);
    }

    @Test
    @DisplayName("Логин без логина")
    public void loginCourierWithoutLogin(){
        courier = CourierDataGenerator.getWithoutLogin();
        createCourier(courier);
        Response response = loginCourier(courier);
        verifyMissingFieldError(response);
    }
    //тест зависает
    @Test
    @DisplayName("Логин без пароля")
    public void loginCourierWithoutPassword(){
        courier = CourierDataGenerator.getWithoutPassword();
        Response response = loginCourier(courier);
        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("логин с неверным паролем")
    public void loginCourierWithWrongPassword(){
        courier = CourierDataGenerator.getDefault();
        createCourier(courier);
        Courier wrongPasswordCourier = CourierDataGenerator.getWithWrongPassword();
        wrongPasswordCourier.setLogin(courier.getLogin());
        Response response = loginCourier(wrongPasswordCourier);
        verifyLoginError(response);
    }

    @Test
    @DisplayName("логин с несуществующим логином")
    public void loginCourierWithNonExistLogin(){
        courier = CourierDataGenerator.getDefault();
        Response response = loginCourier(courier);
        verifyLoginError(response);
    }
}
