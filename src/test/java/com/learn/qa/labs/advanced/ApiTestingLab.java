package com.learn.qa.labs.advanced;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 4: API testing with Playwright, no browser at all.
 *
 * APIRequestContext = an HTTP client with a base URL, default headers and its own cookie jar.
 * Uses JSONPlaceholder, a free fake REST API (writes are accepted but not stored).
 */
public class ApiTestingLab {

    private static final ObjectMapper JSON = new ObjectMapper();

    private Playwright playwright;
    private APIRequestContext api;

    @BeforeClass
    public void createApiContext() {
        playwright = Playwright.create();   // no browser launched: much faster than a UI test
        api = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL("https://jsonplaceholder.typicode.com")
                .setExtraHTTPHeaders(Map.of("Accept", "application/json")));
    }

    @Test(description = "GET one resource: status, then body fields")
    public void getSinglePost() throws Exception {
        APIResponse response = api.get("/posts/1");

        assertThat(response).isOK();                                   // any 2xx; on failure prints the body
        JsonNode post = JSON.readTree(response.text());
        Assert.assertEquals(post.get("id").asInt(), 1);
        Assert.assertEquals(post.get("userId").asInt(), 1);
        Assert.assertFalse(post.get("title").asText().isBlank(), "title should not be empty");
    }

    @Test(description = "GET with query params: every result matches the filter")
    public void filterCommentsByPost() throws Exception {
        APIResponse response = api.get("/comments", RequestOptions.create().setQueryParam("postId", 1));

        assertThat(response).isOK();
        JsonNode comments = JSON.readTree(response.text());
        Assert.assertTrue(comments.size() > 0, "expected some comments");
        for (JsonNode c : comments) {
            Assert.assertEquals(c.get("postId").asInt(), 1, "filter leaked a comment from another post");
        }
    }

    @Test(description = "POST creates a resource: 201 Created and the server echoes our data with a new id")
    public void createPost() throws Exception {
        Map<String, Object> newPost = Map.of("title", "Playwright API lab", "body", "hello", "userId", 7);

        APIResponse response = api.post("/posts", RequestOptions.create().setData(newPost));  // Map -> JSON body

        Assert.assertEquals(response.status(), 201, "POST should return 201 Created");
        JsonNode created = JSON.readTree(response.text());
        Assert.assertEquals(created.get("title").asText(), "Playwright API lab");
        Assert.assertEquals(created.get("userId").asInt(), 7);
        Assert.assertTrue(created.has("id"), "server should assign an id");
    }

    @Test(description = "Negative: a missing resource returns 404, not 200 with an empty body")
    public void missingPostReturns404() {
        APIResponse response = api.get("/posts/999999");

        assertThat(response).not().isOK();
        Assert.assertEquals(response.status(), 404);
    }

    @AfterClass(alwaysRun = true)
    public void dispose() {
        if (api != null) {
            api.dispose();      // releases the HTTP client and its stored responses
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
