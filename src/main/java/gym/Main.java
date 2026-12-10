package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceConfiguration;
import org.hibernate.cfg.AvailableSettings;

public class Main {
    static void main() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(System.getenv("MYSQL_URL"));
        hikariConfig.setUsername(System.getenv("MYSQL_USER"));
        hikariConfig.setPassword(System.getenv("MYSQL_PASS"));
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);

        try (HikariDataSource dataSource = new HikariDataSource(hikariConfig)) {

            PersistenceConfiguration config = new PersistenceConfiguration("gymdb")
                    .managedClass(Instructor.class)
                    .managedClass(WorkoutClass.class)
                    .property(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE, dataSource);

            try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(config)) {
                WorkoutClassRepository repository = new WorkoutClassRepository(emf);

            }
        }
    }
}
