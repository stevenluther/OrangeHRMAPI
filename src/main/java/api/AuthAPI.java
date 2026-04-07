package api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthAPI {

    public static String getLoginCookie(String baseUrl, String user, String pass) {
        Response loginPageResponse = RestAssured.given()
                .baseUri(baseUrl)
                .get("/web/index.php/auth/login");

        String loginToken = extractLoginToken(loginPageResponse.asString());

        Response response = RestAssured.given()
                .baseUri(baseUrl)
                .cookie("orangehrm", loginPageResponse.getCookie("orangehrm"))
                .contentType("application/x-www-form-urlencoded")
                .formParam("_token", loginToken)
                .formParam("username", user)
                .formParam("password", pass)
                .post("/web/index.php/auth/validate");

        return response.getCookie("orangehrm");
    }

    private static String extractLoginToken(String html) {
        Pattern pattern = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");
        Matcher matcher = pattern.matcher(html);
        if (!matcher.find()) {
            throw new RuntimeException("Could not extract login token from OrangeHRM login page.");
        }
        return matcher.group(1);
    }
}