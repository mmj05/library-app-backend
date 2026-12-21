package com.jobayer.springbootlibrary;

import com.jobayer.springbootlibrary.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;

class SpringBootLibraryApplicationTests extends IntegrationTestBase {

    @Test
    void contextLoadsAndFlywaySchemaMatchesEntities() {
        // Fails if a Flyway migration and the JPA entities disagree (ddl-auto=validate).
    }
}
