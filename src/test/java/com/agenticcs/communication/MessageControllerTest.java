package com.agenticcs.communication;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/** Exercises Spring Boot and its managed dependencies: the full app on embedded Tomcat. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MessageControllerTest {

    @Autowired
    private Environment environment;

    private RestClient client() {
        return RestClient.create("http://localhost:" + environment.getProperty("local.server.port"));
    }

    @Test
    void rendersOverHttp() {
        MessageController.RenderedMessage body = client().post()
                .uri("/messages/welcome/render")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("firstName", "Ada", "product", "ACS Insurance"))
                .retrieve()
                .body(MessageController.RenderedMessage.class);
        assertThat(body).isNotNull();
        assertThat(body.text()).isEqualTo("Hello Ada, welcome to ACS Insurance!");
    }

    @Test
    void unknownTemplateIs404() {
        HttpStatusCode status = client().post()
                .uri("/messages/nope/render")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of())
                .exchange((request, response) -> response.getStatusCode());
        assertThat(status.value()).isEqualTo(404);
    }
}
