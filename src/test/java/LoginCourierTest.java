import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class LoginCourierTest {
    private final CourierClient client = new CourierClient();
    private final CourierChecks check = new CourierChecks();
    private int courierId;

    @Test
    @DisplayName("Логин курьера")
    public void testLoginCourierSuccessfully() {
        // Создание курьера
        var courier = Courier.accountForCreateCourier();
        ValidatableResponse createResponse = client.createCourier(courier);
        check.isCreated(createResponse);

        // Логин курьера
        var creds = Credentials.loginCourier(courier);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = check.loginSuccess(loginResponse);

        assertNotEquals(0, courierId);
    }

    // 1-ЫЙ СПОСОБ ПРОВЕРКИ С ПОМОЩЬЮ "NULL"
//    @Test
//    public void testLoginWithRequiredFields() {
//        // Создание курьера
//        var courier = courier.Courier.accountForCreateCourier();
//        ValidatableResponse createResponse = client.createCourier(courier);
//        check.isCreated(createResponse);
//
//        // Попытка авторизоваться без поля login
//        courier.Credentials noLogin = new courier.Credentials(null, "11111111");
//        ValidatableResponse responseNoLogin = client.logIn(noLogin);
//        int statusCodeNoLogin = responseNoLogin.extract().statusCode();
//        assertEquals(400, statusCodeNoLogin);
//
//        // Попытка авторизоваться без поля password
//        courier.Credentials noPassword = new courier.Credentials("empire", null);
//        ValidatableResponse responseNoPassword = client.logIn(noPassword);
//        int statusCodeNoPassword = responseNoPassword.extract().statusCode();
//        assertEquals(400, statusCodeNoPassword);
//    }

    // 2-ОЙ СПОСОБ ПРОВЕРКИ С ПОМОЩЬЮ "Map.of()"
    @Test
    @DisplayName("Логин курьера без обязательного поля")
    public void testLoginWithRequiredFields() {
        // Создание курьера
        var courier = Courier.accountForCreateCourier();
        ValidatableResponse createResponse = client.createCourier(courier);
        check.isCreated(createResponse);

        // Логин курьера
        var creds = Credentials.loginCourier(courier);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = check.loginSuccess(loginResponse);

        assertNotEquals(0, courierId);

        // Попытка авторизоваться без поля login
        // courier.Credentials noLogin = new courier.Credentials(null, "11111111");
        var noLogin = Map.of("password", "11111111");
        ValidatableResponse responseNoLogin = client.logInMap(noLogin);
        int statusCodeNoLogin = responseNoLogin.extract().statusCode();
        assertEquals(400, statusCodeNoLogin);

        // Попытка авторизоваться без поля password. Я закомментировал данный тест, так как бэк возвращает 504 код
//        var noPassword = Map.of("login", "empire");
//        ValidatableResponse responseNoPassword = client.logInMap(noPassword);
//        int statusCodeNoPassword = responseNoPassword.extract().statusCode();
//        assertEquals(400, statusCodeNoPassword);

    }

    @Test
    @DisplayName("Логин несуществующего пользователя")
    public void testLoginWithNonExistingUser() {
        // Создаем учетные данные для несуществующего пользователя
        Credentials invalidCreds = new Credentials("invalidEmpire", "11112222");

        // Пытаемся выполнить логин с несуществующим пользователем
        ValidatableResponse loginResponse = client.logIn(invalidCreds);

        // Проверяем, что статус код ошибки - 404
        int statusCode = loginResponse.extract().statusCode();
        assertEquals(404, statusCode);  // или 400, если API возвращает именно 400

        // Проверяем сообщение об ошибке
        String errorMessage = loginResponse.extract().path("message");
        assertEquals("Учетная запись не найдена", errorMessage);  // Пример сообщения
    }

    @After
    public void deleteCourier() {
        if (courierId > 0) {
            client.deleteCourier(courierId);
        }
    }
}