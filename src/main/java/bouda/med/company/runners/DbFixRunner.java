package bouda.med.company.runners;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// @Component
// @Order(1) // Run before other runners
public class DbFixRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DbFixRunner.class);
    private final JdbcTemplate jdbcTemplate;

    public DbFixRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting DbFixRunner to correct database schema...");

        // Fix 1: compression_enabled in projet_file_structures
        try {
            log.info("Attempting to fix 'compression_enabled' in 'projet_file_structures'...");
            // Check if column exists is hard in pure SQL without query, so easier to try
            // ALTER and catch exception if table/col doesn't exist
            // Using MODIFY to set a default value.
            // Assuming MySQL based on application.properties
            jdbcTemplate
                    .execute("ALTER TABLE projet_file_structures MODIFY COLUMN compression_enabled BOOLEAN DEFAULT 0");
            log.info("Successfully updated 'projet_file_structures'.");
        } catch (Exception e) {
            log.warn("Could not update 'projet_file_structures' (might not exist or column missing): {}",
                    e.getMessage());
        }

        // Fix 2: compression_enabled in file_directories (just in case)
        try {
            log.info("Attempting to fix 'compression_enabled' in 'file_directories'...");
            jdbcTemplate.execute("ALTER TABLE file_directories MODIFY COLUMN compression_enabled BOOLEAN DEFAULT 0");
            log.info("Successfully updated 'file_directories'.");
        } catch (Exception e) {
            log.warn("Could not update 'file_directories' (might not exist or column missing): {}", e.getMessage());
        }

        // Fix 3: encryption_enabled in projet_file_structures
        try {
            log.info("Attempting to fix 'encryption_enabled' in 'projet_file_structures'...");
            jdbcTemplate
                    .execute("ALTER TABLE projet_file_structures MODIFY COLUMN encryption_enabled BOOLEAN DEFAULT 0");
            log.info("Successfully updated 'projet_file_structures'.");
        } catch (Exception e) {
            log.warn("Could not update 'projet_file_structures' (might not exist or column missing): {}",
                    e.getMessage());
        }

        // Fix 4: encryption_enabled in file_directories
        try {
            log.info("Attempting to fix 'encryption_enabled' in 'file_directories'...");
            jdbcTemplate.execute("ALTER TABLE file_directories MODIFY COLUMN encryption_enabled BOOLEAN DEFAULT 0");
            log.info("Successfully updated 'file_directories'.");
        } catch (Exception e) {
            log.warn("Could not update 'file_directories' (might not exist or column missing): {}", e.getMessage());
        }

        // Fix 5: structure_version in projet_file_structures
        try {
            log.info("Attempting to fix 'structure_version' in 'projet_file_structures'...");
            jdbcTemplate.execute("ALTER TABLE projet_file_structures MODIFY COLUMN structure_version INT DEFAULT 1");
            log.info("Successfully updated 'projet_file_structures'.");
        } catch (Exception e) {
            log.warn("Could not update 'projet_file_structures' (might not exist or column missing): {}",
                    e.getMessage());
        }

        // Fix 6: Increase 'type' column size in 'file_directories'
        try {
            log.info("Attempting to increase 'type' column size in 'file_directories'...");
            jdbcTemplate.execute("ALTER TABLE file_directories MODIFY COLUMN type VARCHAR(50)");
            log.info("Successfully updated 'file_directories'.");
        } catch (Exception e) {
            log.warn("Could not update 'file_directories' (might not exist or column missing): {}", e.getMessage());
        }

        log.info("DbFixRunner completed.");
    }
}
