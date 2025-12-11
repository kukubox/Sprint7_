import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;

public class GetOrdersTest {
    private final OrderClient orderClient = new OrderClient();

    @Test
    @DisplayName("Получение списка заказов")
    public void testGetOrders() {
        ValidatableResponse responseGetOrders = orderClient.getOrders();

        int statusCode = responseGetOrders.extract().statusCode();
        assertEquals(200, statusCode);  // API возвращает 200

        responseGetOrders.body("orders", not(empty()));

    }
}