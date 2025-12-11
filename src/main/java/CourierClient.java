import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import java.util.Map;

public class CourierClient extends Client {

    public static final String COURIER = "/courier";

    @Step("логин")
    public ValidatableResponse logIn(Credentials creds) {
        return Client.spec()
                .body(creds)
                .when()
                .post(COURIER + "/login")
                .then().log().all();

    }

    @Step("логин с использованием Map.of()")
    public ValidatableResponse logInMap(Map<String, String> data) {
        return Client.spec()
                .body(data)
                .when()
                .post(COURIER + "/login")
                .then().log().all();
    }

    @Step("создать курьера")
    public ValidatableResponse createCourier(Courier courier) {
        return Client.spec()
                .body(courier)
                .when()
                .post(COURIER)
                .then().log().all();
    }

    @Step("удалить курьера")
    public ValidatableResponse deleteCourier(int id) {
        return Client.spec()
                .body(Map.of("id", id))
                .when()
                .delete(COURIER + "/" + id)
                .then().log().all();
    }
}