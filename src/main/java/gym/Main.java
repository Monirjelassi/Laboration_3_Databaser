package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceConfiguration;
import org.hibernate.cfg.AvailableSettings;

import java.time.LocalTime;
import java.util.List;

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

                IO.println("Alla pass:");
                List<WorkoutClass> workoutClasses = repository.findAll();
                for (WorkoutClass workoutClass : workoutClasses) {
                    IO.println(String.format("- %s, %s, %s, instruktör: %s",
                            workoutClass.getName(), workoutClass.getWeekday(),
                            workoutClass.getStartTime(), workoutClass.getInstructor().getName()));
                }
                IO.println();
                IO.println("Pass på Måndagar");
                List<WorkoutClass> mondayClasses = repository.findByWeekday("MONDAY");
                for (WorkoutClass workoutClass : mondayClasses) {
                    IO.println(String.format("- %s, %s, %s, instruktör: %s",
                            workoutClass.getName(), workoutClass.getWeekday(),
                            workoutClass.getStartTime(), workoutClass.getInstructor().getName()));
                }

                IO.println();
                IO.println("Skapar nytt pass:");
                Instructor instructor;
                try (var em = emf.createEntityManager()) {
                    instructor = em.find(Instructor.class, 1);
                }
                WorkoutClass newClass = new WorkoutClass();
                newClass.setName("Boxning");
                newClass.setWeekday("FRIDAY");
                newClass.setStartTime(LocalTime.of(17, 0));
                newClass.setMaxSpots(12);
                newClass.setInstructor(instructor);
                repository.create(newClass);
                IO.println("Nytt pass skapat med id: " + newClass.getId());

                IO.println();
                IO.println("Hämtar passet med id " + newClass.getId() + ":");
                WorkoutClass found = repository.findById(newClass.getId());
                IO.println(String.format("- %s, %s, %s, platser: %s, instruktör: %s",
                        found.getName(), found.getWeekday(),
                        found.getStartTime(), found.getMaxSpots(), found.getInstructor().getName()));

                IO.println();
                IO.println("Uppdaterar passet:");
                found.setName("Boxning Pro");
                found.setMaxSpots(20);
                WorkoutClass updated = repository.update(found);
                IO.println(String.format("- %s, %s, %s, platser: %d",
                        updated.getName(), updated.getWeekday(),
                        updated.getStartTime(), updated.getMaxSpots()));

                IO.println();
                IO.println("Tar bort passet:");
                boolean deleted = repository.delete(updated.getId());
                IO.println("Passet borttaget: " + deleted);
                WorkoutClass afterDelete = repository.findById(updated.getId());
                IO.println("Finns passet kvar? " + (afterDelete != null));
            }
        }
    }
}
