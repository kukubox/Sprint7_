import io.restassured.response.ValidatableResponse;

public class OrderClient extends Client {
    public static final String ORDERS = "/orders";

    public ValidatableResponse createOrder(Order order) {
        return spec()
                .body(order)
                .when()
                .post(ORDERS)
                .then().log().all();
    }

    public ValidatableResponse getOrders() {
        return spec()
                .get(ORDERS)
                .then().log().all();
    }
}