package pl.kzinchuk.edziennik;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Sends requests to the running application, with the account in every request. */
class Api {

    record Answer(int status, String body) {

        JsonNode json() {
            return new JsonMapper().readTree(body);
        }
    }

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private final String address;

    Api(int port) {
        address = "http://localhost:" + port;
    }

    /** The login is the part of the email before @example.com, null for a request without an account. */
    Answer send(String login, String method, String path, Object body) {
        return send(login, TestSchool.PASSWORD, method, path, body);
    }

    Answer send(String login, String password, String method, String path, Object body) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(address + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(new JsonMapper().writeValueAsString(body)));
        if (login != null) {
            String account = login + "@example.com:" + password;
            request.header("Authorization", "Basic "
                    + Base64.getEncoder().encodeToString(account.getBytes(StandardCharsets.UTF_8)));
        }
        try {
            HttpResponse<String> response = CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
            return new Answer(response.statusCode(), response.body());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
