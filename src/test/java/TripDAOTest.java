import dat.config.Populate;
import dat.daos.impl.TripDAO;
import dat.dtos.TripDTO;
import dat.enums.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TripDAOTest {

    private EntityManagerFactory emf;
    private TripDAO tripDAO;

    private TripDTO t1, t2, t3, t4;
    private List<TripDTO> tripList;

    @BeforeAll
    void initOnce() {
        emf = Populate.getEntityManagerFactoryForTest();
        tripDAO = TripDAO.getInstance(emf);
    }

    @BeforeEach
    void setUp() {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.createNativeQuery("TRUNCATE TABLE trip, guide RESTART IDENTITY CASCADE").executeUpdate();
            em.getTransaction().commit();
        }

        tripList = Populate.populateTrips(emf);
        if (tripList.size() >= 4) {
            t1 = tripList.get(0);
            t2 = tripList.get(1);
            t3 = tripList.get(2);
            t4 = tripList.get(3);
        } else {
            throw new RuntimeException("Populator does not return enough trips");
        }
    }

    @AfterAll
    void tearDown() {
        if (emf != null && emf.isOpen()) emf.close();
    }

    @Test
    void getInstance() {
        assertNotNull(emf);
        assertNotNull(tripDAO);
    }

    @Test
    void read() {
        TripDTO actual = tripDAO.read(t1.getTripId());
        assertNotNull(actual);
        assertEquals(t1.getTripName(), actual.getTripName());
        assertEquals(t1.getGuideId(), actual.getGuideId());
    }

    @Test
    void readAll() {
        List<TripDTO> allTrips = tripDAO.readAll();
        assertEquals(tripList.size(), allTrips.size());
        assertThat(allTrips, containsInAnyOrder(t1, t2, t3, t4));
    }

    @Test
    void create() {
        TripDTO newTrip = TripDTO.builder()
                .tripName("Test Trip")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .locationCoordinates("55.7000,12.5000")
                .price(500.0)
                .category(Category.CITY)
                .guideId(t1.getGuideId())
                .build();

        TripDTO savedTrip = tripDAO.create(newTrip);
        assertNotNull(savedTrip.getTripId());
        assertEquals("Test Trip", savedTrip.getTripName());
        assertEquals(Category.CITY, savedTrip.getCategory());
        assertEquals(t1.getGuideId(), savedTrip.getGuideId());
    }

    @Test
    void update() {
        t1.setTripName("Updated Trip Name");
        TripDTO updated = tripDAO.update(t1.getTripId(), t1);
        assertNotNull(updated);
        assertEquals("Updated Trip Name", updated.getTripName());
    }

    @Test
    void delete() {
        tripDAO.delete(t1.getTripId());
        List<TripDTO> remaining = tripDAO.readAll();
        assertEquals(tripList.size() - 1, remaining.size());
        assertThat(remaining, not(hasItem(t1)));
    }

    @Test
    void validatePrimaryKey() {
        assertTrue(tripDAO.validatePrimaryKey(t1.getTripId()));
        assertFalse(tripDAO.validatePrimaryKey(999));
    }
}
