package com.framework.api;

import com.framework.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Thin wrapper around REST Assured. This is the direct replacement for what
 * SoapUI used to do: define requests, hit endpoints, and hand back responses
 * for assertions — but as version-controlled Java code instead of a GUI project.
 */
public class ApiClient {

    private final String baseUrl;

    public ApiClient() {
        this.baseUrl = ConfigReader.get("api.base.url");
    }

    private RequestSpecification request() {
        return RestAssured.given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .log().ifValidationFails();
    }

    public Response get(String endpoint) {
        return request().get(endpoint);
    }

    public Response get(String endpoint, String queryParam, Object value) {
        return request().queryParam(queryParam, value).get(endpoint);
    }

    public Response post(String endpoint, Object body) {
        return request().body(body).post(endpoint);
    }

    public Response put(String endpoint, Object body) {
        return request().body(body).put(endpoint);
    }

    public Response patch(String endpoint, Object body) {
        return request().body(body).patch(endpoint);
    }

    public Response delete(String endpoint) {
        return request().delete(endpoint);
    }
}
