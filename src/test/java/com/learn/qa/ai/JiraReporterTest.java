package com.learn.qa.ai;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Offline tests for the gate-2 safety rules of JiraReporter: what may and may not be filed in Jira. */
public class JiraReporterTest {

    private static final List<String> FILE = List.of(
            "# Defects for KAN-5",
            "",
            "## TC-KAN-5-05 [problem_user] Price sort has no effect",
            "- Classification: PRODUCT_BUG",
            "- Suggested severity: Major",
            "- Status: APPROVED",
            "",
            "## TC-KAN-5-05 [visual_user] Wrong prices shown",
            "- Classification: PRODUCT_BUG",
            "- Status: DRAFT (awaiting human approval)",
            "",
            "## TC-KAN-5-01 Setup timeout loading saucedemo",
            "- Classification: ENVIRONMENT",
            "- Status: APPROVED",
            "",
            "## TC-KAN-5-05 [error_user] Sorting raises an alert",
            "- Classification: PRODUCT_BUG",
            "- Status: FILED",
            "- Jira: KAN-9");

    @Test
    public void onlyApprovedUnfiledProductBugsAreFileable() {
        List<JiraReporter.Defect> defects = JiraReporter.parse(FILE);

        Assert.assertEquals(defects.size(), 4);
        Assert.assertTrue(defects.get(0).fileable(), "approved product bug -> file it");
        Assert.assertFalse(defects.get(1).fileable(), "DRAFT -> never file without human approval");
        Assert.assertFalse(defects.get(2).fileable(), "ENVIRONMENT -> never file as a product bug");
        Assert.assertFalse(defects.get(3).fileable(), "already has a Jira key -> never file twice");
    }

    @Test
    public void parsesHeadingAndFields() {
        JiraReporter.Defect first = JiraReporter.parse(FILE).get(0);

        Assert.assertEquals(first.heading(), "TC-KAN-5-05 [problem_user] Price sort has no effect");
        Assert.assertEquals(first.get("Suggested severity"), "Major");
        Assert.assertEquals(first.get("Jira"), "");
    }
}
