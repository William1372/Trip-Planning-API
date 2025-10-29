package dat.config;

import dat.dtos.GuideDTO;
import dat.dtos.TripDTO;
import dat.entities.Guide;
import dat.entities.Trip;
import dat.enums.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Populate {

    public static EntityManagerFactory getEntityManagerFactoryForTest() {
        return HibernateConfig.getEntityManagerFactoryForTest();
    }

    public static List<GuideDTO> populateGuides(EntityManagerFactory emf) {
        List<GuideDTO> guides = new ArrayList<>();

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Guide john = new Guide("John Doe", "+45 12345678", "john.doe@example.com");
            Guide anna = new Guide("Anna Smith", "+45 87654321", "anna.smith@example.com");

            em.persist(john);
            em.persist(anna);
            em.getTransaction().commit();

            guides.add(new GuideDTO(john));
            guides.add(new GuideDTO(anna));
        }

        return guides;
    }

    public static List<TripDTO> populateTrips(EntityManagerFactory emf) {
        List<TripDTO> trips = new ArrayList<>();

        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Guide john = new Guide("John Doe", "+45 12345678", "john.doe@example.com");
            Guide anna = new Guide("Anna Smith", "+45 87654321", "anna.smith@example.com");

            em.persist(john);
            em.persist(anna);

            Trip t1 = new Trip("City Walking Tour",
                    LocalDateTime.of(2025, 11, 10, 10, 0),
                    LocalDateTime.of(2025, 11, 10, 15, 0),
                    "55.6761,12.5683",
                    499.95,
                    Category.CITY);
            t1.setGuide(john);

            Trip t2 = new Trip("Harbour Cruise",
                    LocalDateTime.of(2025, 12, 1, 12, 0),
                    LocalDateTime.of(2025, 12, 1, 17, 0),
                    "55.6880,12.6000",
                    899.50,
                    Category.BOAT);
            t2.setGuide(john);

            Trip t3 = new Trip("Mountain Adventure",
                    LocalDateTime.of(2025, 11, 20, 8, 0),
                    LocalDateTime.of(2025, 11, 20, 18, 0),
                    "55.7000,12.4000",
                    1299.00,
                    Category.HIKING);
            t3.setGuide(anna);

            Trip t4 = new Trip("Forest Retreat",
                    LocalDateTime.of(2025, 12, 5, 9, 0),
                    LocalDateTime.of(2025, 12, 5, 16, 0),
                    "55.7200,12.5000",
                    1099.00,
                    Category.NATURE);
            t4.setGuide(anna);

            em.persist(t1);
            em.persist(t2);
            em.persist(t3);
            em.persist(t4);

            em.getTransaction().commit();

            trips.add(new TripDTO(t1));
            trips.add(new TripDTO(t2));
            trips.add(new TripDTO(t3));
            trips.add(new TripDTO(t4));
        }

        return trips;
    }
}
