import java.util.Map;

public class Credentials {
    private final String login;
    private final String password;
    ;

    public Credentials(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public static Credentials loginCourier(Courier courier) {
        return new Credentials(courier.getLogin(), courier.getPassword());
    }

    public Credentials(Map<String, String> data) {
        this.login = data.get("login");
        this.password = data.get("password");
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

}