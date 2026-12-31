package com.helthyfy.common.tenant;

import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.common.exception.HelthifyException;
import java.util.Locale;
import java.util.Set;
import javax.sql.DataSource;
import liquibase.exception.LiquibaseException;
import liquibase.integration.spring.SpringLiquibase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchemaService {

    //immutable set for a tenant cannot overwrite or collide with core system schemas.
    private static final Set<String> RESERVED = Set.of("public", "master", "helthify", "information_schema");

    private final JdbcTemplate jdbcTemplate;      // runs plain SQL (Used to execute DDL)
    private final DataSource dataSource;          // gives database connections (Passed to Liquibase so Liquibase knows which database instance to connect to)
    private final ResourceLoader resourceLoader;  // finds files in src/main/resources (Passed to Liquibase so it can locate the .yaml changelog files inside your compiled JAR's resources folder.)

    // "City Clinic" -> "city_clinic"
    public String toSchemaName(String practiceName) {
        String schemaName =practiceName.toLowerCase(Locale.ROOT)      // "City Clinic!" → "city clinic!"
                .replaceAll("[^a-z0-9]+", "_")     // → "city_clinic_"
                .replaceAll("^_+|_+$", "");        // → "city_clinic"
        checkName(schemaName);
        return schemaName;
    }

    public void createSchema(String schemaName) throws LiquibaseException {
        // The name goes straight into the SQL, so check it here too
        checkName(schemaName);

        // Create the schema if it doesn't already exist, and ignore if it does
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS " + schemaName);

        // Create the tables inside the new schema
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);            // which database
        liquibase.setResourceLoader(resourceLoader);    // how to find the files
        liquibase.setChangeLog("classpath:db/changelog/tenant/db.changelog-master.yaml");  // what to run
        liquibase.setDefaultSchema(schemaName);         // where to create patients and providers and create a tables in schema
        liquibase.setLiquibaseSchema(schemaName);       // where to keep databasechangelog
        liquibase.afterPropertiesSet();                 // run it now
    }

    private void checkName(String schemaName) {
        if (schemaName.startsWith("pg_") || RESERVED.contains(schemaName)) {
            throw new HelthifyException(ResponseCode.PRACTICE_NAME_INVALID);
        }
    }
}
