package com.learn.qa.labs.advanced;

import com.learn.qa.config.ConfigReader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FilePayload;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Step 7, Lab 6: files in and out of the browser, no OS file dialog involved.
 *   upload   -> fileInput.setInputFiles(path or in-memory FilePayload)
 *   download -> page.waitForDownload(() -> click), then download.saveAs(...)
 *
 * Uses the-internet.herokuapp.com (/upload saves files that then appear on /download).
 * It is a shared public server: only harmless, uniquely named text files are uploaded.
 */
public class UploadDownloadLab {

    private static final String SITE = "https://the-internet.herokuapp.com";
    private static final Path WORK_DIR = Paths.get("target/files");

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeClass
    public void startBrowser() throws IOException {
        Files.createDirectories(WORK_DIR);
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(ConfigReader.getBoolean("headless")));
    }

    @BeforeMethod
    public void newContext() {
        context = browser.newContext();    // downloads are accepted by default in a new context
        page = context.newPage();
    }

    @Test(description = "Upload a file from disk: setInputFiles fills the <input type=file> directly")
    public void uploadFileFromDisk() throws IOException {
        Path file = WORK_DIR.resolve("pw-lab-" + shortId() + ".txt");
        Files.writeString(file, "uploaded from disk by Playwright");

        page.navigate(SITE + "/upload");
        fileInput().setInputFiles(file);
        uploadButton().click();

        assertThat(page.getByRole(AriaRole.HEADING)).hasText("File Uploaded!");
        assertThat(uploadedFiles()).hasText(file.getFileName().toString());
    }

    @Test(description = "Round trip: upload an in-memory file, download it again, compare the bytes")
    public void uploadThenDownloadSameContent() throws IOException {
        String name = "pw-lab-" + shortId() + ".txt";
        String content = "round trip " + UUID.randomUUID();

        // 1. Upload from memory: no file on disk needed.
        page.navigate(SITE + "/upload");
        fileInput().setInputFiles(new FilePayload(name, "text/plain", content.getBytes(StandardCharsets.UTF_8)));
        uploadButton().click();
        assertThat(uploadedFiles()).hasText(name);

        // 2. Download it: register the wait BEFORE the click (listen-then-act, as in Labs 3 and 5).
        page.navigate(SITE + "/download");
        Download download = page.waitForDownload(() ->
                page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(name).setExact(true)).click());

        // 3. Save it and check what actually arrived.
        Path saved = WORK_DIR.resolve("downloaded-" + download.suggestedFilename());
        download.saveAs(saved);

        Assert.assertEquals(download.suggestedFilename(), name);
        Assert.assertNull(download.failure(), "download reported a failure");
        Assert.assertEquals(Files.readString(saved), content, "downloaded bytes differ from what we uploaded");
    }

    // ------------------------------------------------------------------ helpers

    private Locator fileInput() {
        return page.locator("#file-upload");   // <input type=file> with no label or test id
    }

    private Locator uploadButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Upload"));
    }

    private Locator uploadedFiles() {
        return page.locator("#uploaded-files");
    }

    private static String shortId() {
        return UUID.randomUUID().toString().substring(0, 8);   // unique names: safe on a shared server and in parallel
    }

    @AfterMethod(alwaysRun = true)
    public void closeContext() {
        if (context != null) {
            context.close();                    // also deletes Playwright's temporary download files
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
