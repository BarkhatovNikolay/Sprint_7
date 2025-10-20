import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static org.apache.http.HttpStatus.*;

public class CourierApi extends BaseTest {

    @Step("Создание курьера")
    public Response createCourier(Courier courier) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post(CREATE_COURIER);
    }

    @Step("Логин курьера")
    public Response loginCourier(Courier courier) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post(LOGIN_COURIER);
    }

    @Step("Удаление курьера по логину и паролю")
    public void deleteCourierByCredentials(String login, String password) {
        if (login == null || password == null) {
            System.out.println("Skipping deletion: login or password is null");
            return;
        }

        try {
            Courier loginForDelete = new Courier(login, password, null);
            Response loginResponse = loginCourier(loginForDelete);

            if (loginResponse.statusCode() == SC_OK) {
                int courierId = loginResponse.body().jsonPath().getInt("id");
                RestAssured.given()
                        .delete(DELETE_COURIER + courierId);
                System.out.println("Courier deleted successfully: " + courierId);
            }
        } catch (Exception e) {
            System.out.println("Error during courier deletion: " + e.getMessage());
        }
    }
}