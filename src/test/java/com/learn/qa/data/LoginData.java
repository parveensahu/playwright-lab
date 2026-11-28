package com.learn.qa.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/** DataProviders backed by src/test/resources/testdata/users.json. */
public final class LoginData {

    private static final String USERS_FILE = "testdata/users.json";

    private LoginData() { }

    /** Rows: { case, username, password, expectedError }. Rows run in parallel (safe thanks to ThreadLocal in Step 4). */
    @DataProvider(name = "invalidLogins", parallel = true)
    public static Object[][] invalidLogins() {
        JsonNode rows = readJson(USERS_FILE).get("invalidLogins");
        if (rows == null || !rows.isArray() || rows.isEmpty()) {
            throw new IllegalStateException("'invalidLogins' array missing or empty in " + USERS_FILE);
        }

        List<Object[]> data = new ArrayList<>();
        for (JsonNode row : rows) {
            data.add(new Object[] {
                    row.get("case").asText(),
                    row.get("username").asText(),
                    row.get("password").asText(),
                    row.get("expectedError").asText()
            });
        }
        return data.toArray(new Object[0][]);
    }

    private static JsonNode readJson(String classpathFile) {
        try (InputStream in = LoginData.class.getClassLoader().getResourceAsStream(classpathFile)) {
            if (in == null) {
                throw new IllegalStateException(
                        classpathFile + " not found on the classpath (expected in src/test/resources)");
            }
            return new ObjectMapper().readTree(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + classpathFile, e);
        }
    }
}
