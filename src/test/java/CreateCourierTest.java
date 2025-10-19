import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;

public class CreateCourierTest {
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
    @Step("Настройка URL")
    public void setUp() {
        RestAssured.baseURI = URL_SERVER;
    }

    @After
    @Step("Удаление созданного курьера")
    public void tearDown() {

        if (courier != null) {
            deleteCourier(courier.getLogin(), courier.getPassword());
        }
    }


    @Step("Проверка успешного создания")
    private void verifyCreationSuccess(Response response) {
        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }
    @Step("Проверка ошибки дублирования")
    private void verifyDuplicateError(Response response) {
        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }
    @Step("Проверка ошибки отсутствия поля")
    private void verifyMissingFieldError(Response response) {
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }


    @Test
    @DisplayName("Курьера можно создать")
    public void createNewCourierReturnSuccess() {
        courier = CourierDataGenerator.getDefault();
        Response response = RestAssured.given()
                .header("content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);

        verifyCreationSuccess(response);
    }

    @Test
    @DisplayName("нельзя создать два одинаковых курьера")
    public void impossibleDublicateCourier(){
        courier = CourierDataGenerator.getDefault();
        RestAssured.given()
                .header("content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);
        Courier duplicate = CourierDataGenerator.getDuplicate(courier);
        Response response = RestAssured.given()
                .header("content-type", "application/json")
                .body(duplicate)
                .post(CREATE_COURIER);
        verifyDuplicateError(response);


    }

    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ЛОГИНА)")
    public void createCourierWithoutLogin(){
        courier = CourierDataGenerator.getWithoutLogin();
        Response response = RestAssured.given()
                .header("content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);

        verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ПАРОЛЯ)")
    public void createCourierWithoutPassword(){
        courier = CourierDataGenerator.getWithoutPassword();
        Response response = RestAssured.given()
                .header("content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);

        verifyMissingFieldError(response);
    }
    @Test
    @DisplayName("чтобы создать курьера необходимо передать все поля(БЕЗ ИМЕНИ)")
    public void createCourierWithoutFirstName(){
        courier = CourierDataGenerator.getWithoutFirstName();
        Response response = RestAssured.given()
                .header("content-type", "application/json")
                .body(courier)
                .post(CREATE_COURIER);

        verifyCreationSuccess(response);
    }


}