package com.learn.qa.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
import org.testng.internal.annotations.DisabledRetryAnalyzer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Gives every @Test the {@link RetryAnalyzer}, so no test has to repeat
 * {@code retryAnalyzer = RetryAnalyzer.class}. A test that sets its own analyzer keeps it.
 *
 * Annotation transformers run while TestNG READS the annotations, before any test class is
 * instantiated, so they cannot be registered with @Listeners on BaseTest: they are listed in
 * testng.xml and smoke.xml instead. (A single-test run with -Dtest=Class#method skips the suite
 * XML and therefore runs without retries, which is what a triage rerun wants.)
 */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")                       // the raw types are TestNG's own interface signature
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        // TestNG's "no analyzer set" value is DisabledRetryAnalyzer (or null in some versions)
        if (annotation.getRetryAnalyzerClass() == null
                || annotation.getRetryAnalyzerClass() == DisabledRetryAnalyzer.class) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
