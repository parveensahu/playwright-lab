package com.learn.qa.base;

import com.learn.qa.config.ConfigReader;
import com.learn.qa.core.PlaywrightFactory;
import com.microsoft.playwright.Page;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Parent of every UI test: one fresh browser per test method, safe for parallel runs.
 * Tests get the page via page(), never via a field (fields are shared across threads).
 */
public class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        PlaywrightFactory.initBrowser(ConfigReader.get("browser"));
        page().navigate(ConfigReader.get("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        PlaywrightFactory.tearDown();
    }

    protected Page page() {
        return PlaywrightFactory.getPage();
    }
}
