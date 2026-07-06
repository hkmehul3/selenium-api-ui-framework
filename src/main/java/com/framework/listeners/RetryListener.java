package com.framework.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Automatically wires {@link RetryAnalyzer} onto every {@code @Test} method
 * so individual test classes don't need {@code retryAnalyzer = RetryAnalyzer.class}
 * boilerplate on every single annotation — one place to change retry behavior
 * framework-wide.
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                           Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
