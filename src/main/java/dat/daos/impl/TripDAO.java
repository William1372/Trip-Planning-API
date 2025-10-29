package dat.daos.impl;

import dat.daos.IDAO;
import dat.dtos.GuideDTO;
import dat.dtos.TripDTO;
import dat.entities.Guide;
import dat.entities.Trip;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class TripDAO implements IDAO<TripDTO, Integer> {

    private final GuideDAO guideDAO = GuideDAO.getInstance(emf);
    private static TripDAO instance;
    private static EntityManagerFactory emf;

    public static TripDAO getInstance(EntityManagerFactory _emf){
        if(instance == null){
            emf = _emf;
            instance = new TripDAO();
        }
        return instance;
    }

    @Override
    public TripDTO read(Integer integer){
        try (EntityManager em = emf.createEntityManager()){
            Trip trip = em.find(Trip.class, integer);
            return trip != null ? new TripDTO(trip) : null;
        }
    }

    @Override
    public List<TripDTO> readAll(){
        try (EntityManager em = emf.createEntityManager()){
            TypedQuery<TripDTO> query = em.createQuery("SELECT new dat.dtos.TripDTO(t) FROM Trip t", TripDTO.class);
            return query.getResultList();
        }
    }

    @Override
    public TripDTO create(TripDTO tripDTO){
        try (EntityManager em = emf.createEntityManager()){
            em.getTransaction().begin();

            Trip trip = new Trip(tripDTO);

            // Sæt guide, hvis angivet
            if (tripDTO.getGuideId() != null) {
                Guide guide = em.find(Guide.class, tripDTO.getGuideId());
                trip.setGuide(guide);
            }

            em.persist(trip);
            em.getTransaction().commit();
            return new TripDTO(trip);
        }
    }


    @Override
    public TripDTO update(Integer integer, TripDTO tripDTO){
        try (EntityManager em = emf.createEntityManager()){
            em.getTransaction().begin();

            Trip t = em.find(Trip.class, integer);
            if (t == null) {
                em.getTransaction().rollback();
                return null;
            }

            // Opdater felter
            t.setTripName(tripDTO.getTripName());
            t.setStartTime(tripDTO.getStartTime());
            t.setEndTime(tripDTO.getEndTime());
            t.setLocationCoordinates(tripDTO.getLocationCoordinates());
            t.setPrice(tripDTO.getPrice());
            t.setCategory(tripDTO.getCategory());

            // Hent guide hvis guideId != null
            if (tripDTO.getGuideId() != null) {
                Guide guide = em.find(Guide.class, tripDTO.getGuideId());
                t.setGuide(guide);
            }

            Trip mergedTrip = em.merge(t);
            em.getTransaction().commit();
            return new TripDTO(mergedTrip);
        }
    }

    @Override
    public void delete(Integer integer) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Trip trip = em.find(Trip.class, integer);
            if (trip != null) {
                if (trip.getGuide() != null) {
                    trip.getGuide().getTrips().remove(trip);
                }
                em.remove(trip);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }


    @Override
    public boolean validatePrimaryKey(Integer integer){
        try (EntityManager em = emf.createEntityManager()){
            Trip trip = em.find(Trip.class, integer);
            return trip != null;
        }
    }

}
