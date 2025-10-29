import dat.config.Populate;
import dat.daos.impl.GuideDAO;
import dat.dtos.GuideDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GuideDAOTest {

    private EntityManagerFactory emf;
    private GuideDAO guideDAO;

    private GuideDTO g1, g2;
    private List<GuideDTO> guideList;

    @BeforeAll
    void initOnce() {
        emf = Populate.getEntityManagerFactoryForTest();
        guideDAO = GuideDAO.getInstance(emf);
    }

    @BeforeEach
    void setUp() {
        // Truncate tables
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.createNativeQuery("TRUNCATE TABLE guide RESTART IDENTITY CASCADE").executeUpdate();
            em.getTransaction().commit();
        }

        // Populate test data
        guideList = Populate.populateGuides(emf);
        if (guideList.size() >= 2) {
            g1 = guideList.get(0);
            g2 = guideList.get(1);
        } else {
            throw new RuntimeException("Populator does not return enough guides");
        }
    }

    @AfterAll
    void tearDown() {
        if (emf != null && emf.isOpen()) emf.close();
    }

    @Test
    void getInstance() {
        assertNotNull(emf);
        assertNotNull(guideDAO);
    }

    @Test
    void read() {
        GuideDTO actual = guideDAO.read(g1.getId());
        assertNotNull(actual);
        assertEquals(g1.getGuideName(), actual.getGuideName());
        assertEquals(g1.getGuideEmail(), actual.getGuideEmail());
    }

    @Test
    void readAll() {
        List<GuideDTO> allGuides = guideDAO.readAll();
        assertEquals(guideList.size(), allGuides.size());
        assertThat(allGuides, containsInAnyOrder(g1, g2));
    }

    @Test
    void create() {
        GuideDTO newGuide = GuideDTO.builder()
                .guideName("Test Guide")
                .guideEmail("test@guide.com")
                .guidePhoneNumber("12345678")
                .yearsOfExperience(5)
                .build();

        GuideDTO saved = guideDAO.create(newGuide);
        assertNotNull(saved.getId());
        assertEquals("Test Guide", saved.getGuideName());
    }

    @Test
    void update() {
        g1.setGuideName("Updated Name");
        GuideDTO updated = guideDAO.update(g1.getId(), g1);
        assertNotNull(updated);
        assertEquals("Updated Name", updated.getGuideName());
    }

    @Test
    void delete() {
        guideDAO.delete(g1.getId());
        List<GuideDTO> remaining = guideDAO.readAll();
        assertEquals(guideList.size() - 1, remaining.size());
        assertThat(remaining, not(hasItem(g1)));
    }

    @Test
    void validatePrimaryKey() {
        assertTrue(guideDAO.validatePrimaryKey(g1.getId()));
        assertFalse(guideDAO.validatePrimaryKey(999));
    }
}
