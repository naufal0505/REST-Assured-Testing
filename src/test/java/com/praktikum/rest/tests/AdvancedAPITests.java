package com.praktikum.rest.tests;

import com.praktikum.rest.utils.TestDataGenerator;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import java.util.HashMap;
import java.util.Map;

public class AdvancedAPITests extends BaseTest {

    @BeforeMethod
    public void setupMethod() {
        useJSONPlaceholderAPI();
    }

    @Test
    public void testResponseHeadersValidation() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .header("Content-Type", containsString("application/json"))
                .header("Server", not(emptyOrNullString()))
                .header("X-Powered-By", not(emptyOrNullString()))
                .header("Content-Encoding", equalTo("gzip"));
    }

    @Test
    public void testResponseTimePerformance() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .time(lessThan(3000L));
    }

    @DataProvider(name = "validUserIds")
    public Object[][] provideValidUserIds() {
        return new Object[][] {{1},{2},{3},{4},{5}};
    }

    @Test(dataProvider = "validUserIds")
    public void testMultipleUsersWithDataProvider(int userId) {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", userId)
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", not(emptyOrNullString()))
                .body("email", not(emptyOrNullString()))
                .body("username", not(emptyOrNullString()));
    }

    @Test
    public void testPaginationFunctionality() {
        given()
                .contentType(ContentType.JSON)
                .queryParam("userId", 1)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].userId", equalTo(1))
                .body("[0].title", not(emptyOrNullString()))
                .body("[0].body", not(emptyOrNullString()));
    }

    @Test
    public void testCreateUserWithHashMap() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", "Test User HashMap");
        userData.put("username", "testuser");
        userData.put("email", "test@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", equalTo("Test User HashMap"))
                .body("username", equalTo("testuser"))
                .body("email", equalTo("test@example.com"))
                .body("id", notNullValue());
    }

    @Test
    public void testUpdateUserWithPartialData() {
        Map<String, Object> partialData = new HashMap<>();
        partialData.put("name", "Updated Name Only");

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1)
                .body(partialData)
                .when()
                .patch("/users/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Name Only"))
                .body("id", equalTo(1));
    }

    @Test
    public void testDataDrivenWithFaker() {
        for (int i = 0; i < 2; i++) {
            Map<String, Object> userData = TestDataGenerator.generateUserData();

            given()
                    .contentType(ContentType.JSON)
                    .body(userData)
                    .when()
                    .post("/users")
                    .then()
                    .statusCode(201)
                    .body("name", equalTo(userData.get("name")))
                    .body("id", notNullValue());
        }
    }

    @Test
    public void testCreateUserWithFakerJson() {
        String userJson = TestDataGenerator.generateUserJson();

        given()
                .contentType(ContentType.JSON)
                .body(userJson)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("name", not(emptyOrNullString()))
                .body("id", notNullValue());
    }

    @Test
    public void testCreateUserWithEmptyBody() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post("/users")
                .then()
                .statusCode(201);
    }

    @Test
    public void testCreateUserWithInvalidJSON() {
        given()
                .contentType(ContentType.JSON)
                .body("{invalid json}")
                .when()
                .post("/users")
                .then()
                .statusCode(500);
    }

    @Test
    public void testGetUserWithInvalidId() {
        given()
                .contentType(ContentType.JSON)
                .pathParam("id", "invalid")
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(404);
    }

    @Test
    public void testGetPostsForUser() {
        given()
                .contentType(ContentType.JSON)
                .queryParam("userId", 1)
                .when()
                .get("/posts")
                .then()
                .statusCode(200);
    }

    // ==============================================
    // Additional tests from provided image
    // ==============================================

    @Test
    public void testCreateUserWithNullValues() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", null);
        userData.put("username", "testuser");
        userData.put("email", "test@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("username", equalTo("testuser"));
    }

    @Test
    public void testCreateUserWithVeryLongName() {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", "A".repeat(500));
        userData.put("username", "longuser");
        userData.put("email", "long@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(userData)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .body("username", equalTo("longuser"));
    }
}