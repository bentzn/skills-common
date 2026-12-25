package com.bentzn.skills.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import tools.jackson.databind.json.JsonMapper;

/**
 * A site on the library, over HTTP: it has the sample course and learning path, a name, a stylesheet of its own
 * (src/test/resources/static/site/site.css) and no audio, no audio check and no usage statistics.
 *
 * Author Claude/bentzn
 * Copyright 2026 bentzn
 * SPDX-License-Identifier: Apache-2.0
 */
class SkillsCommonAutoConfigurationTest {

    private static final JsonMapper MAPPER = new JsonMapper();

    private static ConfigurableApplicationContext context;
    private static HttpClient client;
    private static String urlBase;


    /** the site: it names nothing of the library and scans none of its packages */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class Site {
    }


    @BeforeAll
    static void start() {
        context = new SpringApplicationBuilder(Site.class).run("--server.address=127.0.0.1", "--server.port=0",
                "--skills.courses-dir=src/test/courses", "--skills.site.name=Sample Site");
        client = HttpClient.newHttpClient();
        urlBase = "http://127.0.0.1:" + context.getEnvironment().getRequiredProperty("local.server.port");
    }


    @AfterAll
    static void stop() {
        if (client != null)
            client.close();
        if (context != null)
            context.close();
    }


    private static HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(URI.create(urlBase + path)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }


    private static void assertStatus(int status, String path) throws IOException, InterruptedException {
        assertEquals(status, get(path).statusCode(), path);
    }


    @Test
    void servesThePages() throws IOException, InterruptedException {
        assertTrue(get("/").body().contains("js/app.js"));
        assertStatus(200, "/js/app.js");
        assertStatus(200, "/css/theme.css");
        assertStatus(200, "/css/style.css");
        assertStatus(200, "/site/site.js");
        assertStatus(302, "/stats");
        assertStatus(200, "/stats/index.html");
        assertStatus(200, "/stats/stats.js");
        assertStatus(200, "/stats/stats.css");
    }


    @Test
    void theSiteGivesItsNameAndItsStylesheet() throws IOException, InterruptedException {
        Map<?, ?> site = MAPPER.readValue(get("/api/site").body(), Map.class);
        assertEquals("Sample Site", site.get("name"));
        assertNull(site.get("banner"));
        assertTrue(get("/site/site.css").body().contains("the stylesheet of the sample site"));
    }


    @Test
    void servesTheCoursesAndTheLearningPaths() throws IOException, InterruptedException {
        assertTrue(get("/api/courses").body().contains("sample_cards"));
        assertStatus(200, "/api/courses/sample_cards");
        assertStatus(404, "/api/courses/no_such_course");
        assertTrue(get("/api/paths").body().contains("sample_path"));
        assertStatus(200, "/api/paths/sample_path");
        assertStatus(404, "/api/paths/no_such_path");
    }


    @Test
    void whatTheSiteDoesNotHaveIsAbsent() throws IOException, InterruptedException {
        assertStatus(404, "/api/audio/manifest.json");
        assertStatus(404, "/api/review/sample_path/first");
        assertStatus(404, "/stats/report");
        HttpRequest request = HttpRequest.newBuilder(URI.create(urlBase + "/api/stats/event"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{ \"route\": \"/\" }")).build();
        assertEquals(404, client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
    }
}
