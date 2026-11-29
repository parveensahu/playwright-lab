package com.learn.qa.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Links a test method to its Jira story and designed test case.
 * Read at runtime by ResultsJsonListener and written to target/results/results.json,
 * which is the contract the Part B agents consume.
 *
 * Example: @TestCaseId(story = "SCRUM-4", testCase = "TC-SCRUM-4-01")
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)   // keep it in the compiled class so listeners can read it via reflection
@Target(ElementType.METHOD)           // only allowed on methods
public @interface TestCaseId {

    /** Jira story key, e.g. "SCRUM-4". */
    String story();

    /** Test case id within that story, e.g. "TC-SCRUM-4-01". */
    String testCase();
}
