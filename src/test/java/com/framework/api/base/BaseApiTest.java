package com.framework.api.base;

import com.framework.api.ApiClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;

/**
 * Every API test class extends this. API tests don't need a browser, so
 * this stays deliberately lightweight compared to {@code BaseTest} —
 * just a shared, logged {@link ApiClient} instance per test class.
 */
public abstract class BaseApiTest {

    protected static final Logger log = LogManager.getLogger(BaseApiTest.class);
    protected ApiClient apiClient;

    @BeforeClass(alwaysRun = true)
    public void setUpApiClient() {
        apiClient = new ApiClient();
        log.info("Initialized ApiClient for {}", getClass().getSimpleName());
    }
}
