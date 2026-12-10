# Laboration 3 – JPA-CRUD (gymdb)

## SQL-frågor

### 1. Pass en viss veckodag, sorterade på starttid

```sql
SELECT *
FROM workout_class
WHERE weekday = 'MONDAY'
ORDER BY start_time;
```

Svaret på frågan är inkopierat här under:

```
1,Yoga,MONDAY,18:00:00,15,1
2,Zumba,MONDAY,19:00:00,25,1
```

### 2. Pass med instruktörens namn (JOIN)

```sql
SELECT workout_class.name, workout_class.weekday, instructor.name
FROM workout_class
JOIN instructor ON workout_class.instructor_id = instructor.id;
```

Svaret på frågan är inkopierat här under:

```
Yoga,MONDAY,Henok Goitom
Zumba,MONDAY,Henok Goitom
Spinning,TUESDAY,Henok Goitom
Yoga,WEDNESDAY,Henok Goitom
```

### 3. Antal pass per instruktör (GROUP BY)

```sql
SELECT instructor.name, COUNT(workout_class.id)
FROM instructor
LEFT JOIN workout_class ON workout_class.instructor_id = instructor.id
GROUP BY instructor.name;
```

Svaret på frågan är inkopierat här under:

```
Henok Goitom,4
John Guidetti,0
```

### 4. Instruktörer utan pass (subfråga)

```sql
SELECT name
FROM instructor
WHERE id NOT IN (SELECT instructor_id FROM workout_class);
```

Svaret på frågan är inkopierat här under:

```
John Guidetti
```

## create.sql

```sql
DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor
(
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    phone VARCHAR(20)  NOT NULL
);

CREATE TABLE workout_class
(
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    weekday       VARCHAR(10)  NOT NULL,
    start_time    TIME         NOT NULL,
    max_spots     INT          NOT NULL,
    instructor_id INT          NOT NULL,
    CONSTRAINT chk_max_spots CHECK (max_spots > 0),
    CONSTRAINT fk_class_instructor FOREIGN KEY (instructor_id) REFERENCES instructor (id)
);

INSERT INTO instructor (name, phone)
VALUES ('Henok Goitom', '070-111 11 11'),
       ('John Guidetti', '070-222 22 22');

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id)
VALUES ('Yoga', 'MONDAY', '18:00:00', 15, 1),
       ('Zumba', 'MONDAY', '19:00:00', 25, 1),
       ('Spinning', 'TUESDAY', '07:00:00', 20, 1),
       ('Yoga', 'WEDNESDAY', '17:30:00', 15, 1);
```

## Java-kod

### Instructor.java

```java
package gym;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(List<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }
}
```

### WorkoutClass.java

```java
package gym;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "weekday", nullable = false, length = 10)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private Integer maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public Integer getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(Integer maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

}
```

### WorkoutClassRepository.java

```java
package gym;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.function.Function;

public class WorkoutClassRepository {
    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public WorkoutClass create(WorkoutClass workoutClass) {
        return inTransaction(em -> {
            em.persist(workoutClass);
            return workoutClass;
        });
    }

    public WorkoutClass findById(Integer id) {
        try (var em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }

    public List<WorkoutClass> findAll() {
        try (var em = emf.createEntityManager()) {
            return em.createQuery("FROM WorkoutClass", WorkoutClass.class).getResultList();
        }
    }

    public List<WorkoutClass> findByWeekday(String weekday) {
        try (var em = emf.createEntityManager()) {
            return em.createQuery(
                            "select w from WorkoutClass w where w.weekday = :weekday order by w.startTime",
                            WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }

    public WorkoutClass update(WorkoutClass workoutClass) {
        return inTransaction(em -> em.merge(workoutClass));
    }

    public boolean delete(Integer id) {
        return inTransaction(em -> {
            WorkoutClass workoutClass = em.find(WorkoutClass.class, id);
            if (workoutClass == null) {
                return false;
            }
            em.remove(workoutClass);
            return true;
        });
    }

    public <T> T inTransaction(Function<EntityManager, T> work) {
        try (EntityManager em = emf.createEntityManager()) {
            var tx = em.getTransaction();
            try {
                tx.begin();

                T result = work.apply(em);

                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
```

### Main.java

```java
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
```
