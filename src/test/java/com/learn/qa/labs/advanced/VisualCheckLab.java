package com.learn.qa.labs.advanced;

import com.learn.qa.base.BaseTest;
import com.learn.qa.pages.LoginPage;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ScreenshotAnimations;
import com.microsoft.playwright.options.ScreenshotCaret;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Step 7, Lab 8: visual regression by hand (Playwright Java has no toHaveScreenshot()).
 *
 *   1. take a STABLE screenshot (fixed viewport, animations off, caret hidden)
 *   2. compare it pixel by pixel with a committed baseline image
 *   3. fail if more than MAX_DIFF_RATIO of pixels changed; save a red diff image for humans
 *
 * Baselines live in src/test/resources/visual-baselines/ and ARE committed (see .gitignore exception).
 * First run, or after an intended UI change:  mvn test -DsuiteXml=labs.xml -DupdateBaselines=true
 * Baselines are only valid for the OS/browser/headless mode that produced them (fonts render differently).
 */
public class VisualCheckLab extends BaseTest {

    private static final Path BASELINE = Paths.get("src/test/resources/visual-baselines/inventory-standard-user.png");
    private static final Path OUT_DIR = Paths.get("target/visual");
    private static final int CHANNEL_TOLERANCE = 16;      // ignore tiny anti-aliasing differences
    private static final double MAX_DIFF_RATIO = 0.001;   // allow 0.1% of pixels to differ

    @Test(description = "standard_user's inventory page matches the approved baseline")
    public void standardUserMatchesBaseline() {
        BufferedImage actual = screenshotInventoryAs("standard_user");

        if (Boolean.getBoolean("updateBaselines") || !Files.exists(BASELINE)) {
            ImageDiff.write(actual, BASELINE);
            throw new SkipException("Baseline written to " + BASELINE + ". Review it, commit it, then rerun.");
        }

        ImageDiff.Result result = ImageDiff.compare(ImageDiff.read(BASELINE), actual, CHANNEL_TOLERANCE);
        report("standard_user", result, actual);
        Assert.assertTrue(result.ratio() <= MAX_DIFF_RATIO,
                String.format("Visual change: %.3f%% of pixels differ (limit %.3f%%). See %s",
                        result.ratio() * 100, MAX_DIFF_RATIO * 100, OUT_DIR.toAbsolutePath()));
    }

    @Test(description = "visual_user has deliberate visual bugs: the comparison must catch them")
    public void visualUserIsCaughtByComparison() {
        if (!Files.exists(BASELINE)) {
            throw new SkipException("No baseline yet: run standardUserMatchesBaseline first.");
        }
        BufferedImage actual = screenshotInventoryAs("visual_user");

        ImageDiff.Result result = ImageDiff.compare(ImageDiff.read(BASELINE), actual, CHANNEL_TOLERANCE);
        report("visual_user", result, actual);

        // This test proves the CHECK works: a buggy page must exceed the limit.
        Assert.assertTrue(result.ratio() > MAX_DIFF_RATIO,
                "The visual bugs of visual_user were NOT detected; the comparison is too lenient");
    }

    private BufferedImage screenshotInventoryAs(String user) {
        page().setViewportSize(1280, 720);                       // same size every run
        new LoginPage(page()).login(user, "secret_sauce");
        page().waitForURL("**/inventory.html");
        page().getByTestId("inventory-item").first().waitFor();   // wait until the products have rendered

        byte[] png = page().screenshot(new Page.ScreenshotOptions()
                .setAnimations(ScreenshotAnimations.DISABLED)    // freeze CSS animations/transitions
                .setCaret(ScreenshotCaret.HIDE));                // hide blinking text cursor
        return ImageDiff.read(png);
    }

    private static void report(String user, ImageDiff.Result result, BufferedImage actual) {
        ImageDiff.write(actual, OUT_DIR.resolve(user + "-actual.png"));
        if (result.diffImage() != null) {
            ImageDiff.write(result.diffImage(), OUT_DIR.resolve(user + "-diff.png"));
        }
        System.out.printf("[VisualCheckLab] %s: %d of %d pixels differ (%.3f%%)%s%n",
                user, result.differentPixels(), result.totalPixels(), result.ratio() * 100,
                result.sizeMismatch() ? " [SIZE MISMATCH]" : "");
    }
}
