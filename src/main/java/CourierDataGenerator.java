public class CourierDataGenerator {

    private static final String DEFAULT_LOGIN = "DefaultTestLogin";
    private static final String DEFAULT_PASSWORD = "123456";
    private static final String DEFAULT_FIRST_NAME = "Test Name";
    private static final String WRONG_PASSWORD = "wrong_password";

    public static Courier getDefault() {
        return new Courier(DEFAULT_LOGIN, DEFAULT_PASSWORD, DEFAULT_FIRST_NAME);
    }

    public static Courier getWithoutLogin() {
        return new Courier(null, DEFAULT_PASSWORD, DEFAULT_FIRST_NAME);
    }

    public static Courier getWithoutPassword() {
        return new Courier(DEFAULT_LOGIN, null, DEFAULT_FIRST_NAME);
    }

    public static Courier getWithoutFirstName() {
        return new Courier(DEFAULT_LOGIN, DEFAULT_PASSWORD, null);
    }

    public static Courier getWithWrongPassword() {
        Courier courier = getDefault();
        courier.setPassword(WRONG_PASSWORD);
        return courier;
    }

    public static Courier getDuplicate(Courier duplicate) {
        return new Courier(
                duplicate.getLogin(),
                duplicate.getPassword(),
                duplicate.getFirstName()
        );
    }
}
