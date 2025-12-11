import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;


public class CourierTest {
    private final CourierClient client = new CourierClient();
    private final CourierChecks check = new CourierChecks();
    private int courierId;

    @Test
    @DisplayName("Создание курьера")
    public void testCreateCourierSuccessfully() {
        // Создание курьера
        var courier = Courier.accountForCreateCourier();
        ValidatableResponse createResponse = client.createCourier(courier);
        check.isCreated(createResponse);

        // запрос возвращает ожидаемый код ответа 201
        int createStatusCode = createResponse.extract().statusCode();
        assertEquals(201, createStatusCode);

        // Логин курьера
        var creds = Credentials.loginCourier(courier);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = check.loginSuccess(loginResponse);

        assertNotEquals(0, courierId);
    }

    @Test
    @DisplayName("Создание дубликата курьера")
    public void testDuplicateCourier() {
        // Создание курьера
        var courier = Courier.accountForCreateCourier();
        ValidatableResponse createResponse = client.createCourier(courier);
        check.isCreated(createResponse);

        // запрос возвращает правильный код ответа
        int createStatusCode = createResponse.extract().statusCode();
        assertEquals(201, createStatusCode);

        // Логин курьера
        var creds = Credentials.loginCourier(courier);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = check.loginSuccess(loginResponse);

        assertNotEquals(0, courierId);

        ValidatableResponse duplicateResponse = client.createCourier(courier);
        // нельзя создать двух одинаковых курьеров
        int duplicateStatusCode = duplicateResponse.extract().statusCode();
        assertEquals(409, duplicateStatusCode);

    }

    @Test
    @DisplayName("Создание курьера без обязательных полей")
    public void testCreateCourierWithoutRequiredFields() {
        // Попытка создать курьера без логина
        Courier noLogin = new Courier(null, "11111111", "Anakin");
        ValidatableResponse responseNoLogin = client.createCourier(noLogin);
        int statusCodeNoLogin = responseNoLogin.extract().statusCode();
        assertEquals(400, statusCodeNoLogin);

        // Попытка создать курьера без пароля
        Courier noPassword = new Courier("empire", null, "Anakin");
        ValidatableResponse responseNoPassword = client.createCourier(noPassword);
        int statusCodeNoPassword = responseNoPassword.extract().statusCode();
        assertEquals(400, statusCodeNoPassword);
    }

    @Test
    @DisplayName("Создание курьера с тем же логином, но другим паролем")
    public void testCreateCourierWithExistingLogin() {
        // Создаем первого курьера
        Courier courier = Courier.accountForCreateCourier();
        ValidatableResponse createResponse = client.createCourier(courier);
        assertEquals(201, createResponse.extract().statusCode());

        // Логинимся, чтобы получить ID курьера
        var creds = Credentials.loginCourier(courier);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = check.loginSuccess(loginResponse);
        assertNotEquals(0, courierId);

        // Попытка создать второго курьера с тем же логином, но другим паролем и именем
        Courier duplicateCourier = new Courier(courier.getLogin(), "newPassword123", "AnotherName");
        ValidatableResponse duplicateResponse = client.createCourier(duplicateCourier);

        // Проверяем, что вернулся статус 409
        int duplicateStatusCode = duplicateResponse.extract().statusCode();
        assertEquals(409, duplicateStatusCode);

        // Проверяем сообщение об ошибке
        String errorMessage = duplicateResponse.extract().path("message");
        assertEquals("Этот логин уже используется. Попробуйте другой.", errorMessage);
    }

    @After
    public void deleteCourier() {
        if (courierId > 0) {
            client.deleteCourier(courierId);
        }
    }

}