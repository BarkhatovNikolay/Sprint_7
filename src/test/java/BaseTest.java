import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.Before;

public class BaseTest {
    protected static final String URL_SERVER = "https://qa-scooter.praktikum-services.ru";
    protected static final String CREATE_COURIER = "/api/v1/courier";
    protected static final String LOGIN_COURIER = "/api/v1/courier/login";
    protected static final String DELETE_COURIER = "/api/v1/courier/";
    protected static final String CREATE_ORDER = "/api/v1/orders";

    @Before
    @Step("Настройка базового URL")
    public void setUp() {
        RestAssured.baseURI = URL_SERVER;
    }

}