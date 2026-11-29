package com.github.marcoshssilva.eureka.support;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;

/**
 * Clears every Spring cache before and after each test method.
 * <p>
 * Test transactions are rolled back, but caches (e.g. {@code cache_users}) live in the shared,
 * cached application context and are not transactional. Without this listener an entity cached
 * by one test leaks into the next one, making results depend on execution order.
 * <p>
 * Registered globally through {@code META-INF/spring.factories}.
 */
public class CacheClearingTestExecutionListener implements TestExecutionListener, Ordered {

    @Override
    public void beforeTestMethod(TestContext testContext) {
        clearCaches(testContext);
    }

    @Override
    public void afterTestMethod(TestContext testContext) {
        clearCaches(testContext);
    }

    private void clearCaches(TestContext testContext) {
        if (!testContext.hasApplicationContext()) {
            return;
        }
        ApplicationContext context = testContext.getApplicationContext();
        context.getBeanProvider(CacheManager.class).forEach(cacheManager ->
                cacheManager.getCacheNames().forEach(name -> {
                    Cache cache = cacheManager.getCache(name);
                    if (cache != null) {
                        cache.clear();
                    }
                }));
    }

    @Override
    public int getOrder() {
        // Run before the transactional listener so each test starts with an empty cache.
        return 3000;
    }
}
