import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.assertNotNull;

@RunWith(Parameterized.class)
public class ParameterizedOrderTest {
    private final OrderClient orderClient = new OrderClient();

    @Parameterized.Parameter(0)
    public List<String> color;

    @Parameterized.Parameters
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {List.of("BLACK")},        // Один цвет
                {List.of("GREY")},         // Один цвет
                {List.of("BLACK", "GREY")}, // Два цвета
                {List.of()}                // Без цвета
        });
    }


    @Test
    @DisplayName("Создание заказа")
    public void testCreateOrder() {
        // Создаем заказ с параметризованным списком цветов
        Order order = new Order(
                "Darth", "Vader", "Tatooine, 142 apt.",
                4, "+7 800 355 35 35", 5, "2020-06-06",
                "Империя наносит ответный удар", color
        );

        // Отправляем запрос на создание заказа
        ValidatableResponse response = orderClient.createOrder(order);

        // Проверяем, что в ответе есть track
        int track = response.extract().path("track");
        assertNotNull("Ответ не содержит track", track);
    }
}