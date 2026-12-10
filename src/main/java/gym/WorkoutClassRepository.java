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
