package com.memoire.miabefinance;

import com.memoire.miabefinance.config.AsyncSyncConfiguration;
import com.memoire.miabefinance.config.EmbeddedElasticsearch;
import com.memoire.miabefinance.config.EmbeddedSQL;
import com.memoire.miabefinance.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = { MiabefinanceApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class })
@EmbeddedElasticsearch
@EmbeddedSQL
public @interface IntegrationTest {
}
