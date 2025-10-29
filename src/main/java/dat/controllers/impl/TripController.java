package dat.controllers.impl;

import dat.config.HibernateConfig;
import dat.controllers.IController;
import dat.daos.impl.GuideDAO;
import dat.daos.impl.TripDAO;
import dat.dtos.GuideDTO;
import dat.dtos.TripDTO;
import dat.entities.Guide;
import dat.entities.Trip;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class TripController implements IController<TripDTO, Integer> {

    private TripDAO dao;

    public TripController(){

        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory("trip");
        this.dao = TripDAO.getInstance(emf);

    }

    @Override
    public void read(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey,"Not a valid id").get();
        TripDTO tripDTO = dao.read(id);
        ctx.res().setStatus(200);
        ctx.json(tripDTO, TripDTO.class);

    }

    @Override
    public void readAll(Context ctx){

        List<TripDTO> tripDTOS = dao.readAll();
        ctx.res().setStatus(200);
        ctx.json(tripDTOS, TripDTO.class);

    }

    @Override
    public void create(Context ctx) {
        TripDTO jsonRequest = ctx.bodyAsClass(TripDTO.class);

        // Hent guide fra databasen ud fra guideId
        GuideDAO guideDAO = GuideDAO.getInstance(HibernateConfig.getEntityManagerFactory("trip"));
        Guide guide = null;

        if (jsonRequest.getGuideId() != null) {
            guide = guideDAO.getGuideEntityById(jsonRequest.getGuideId());
        }

        // Lav Trip fra DTO og sæt guiden
        Trip trip = new Trip(jsonRequest);
        trip.setGuide(guide);

        // Gem Trip
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory("trip");
        TripDAO tripDAO = TripDAO.getInstance(emf);

        TripDTO createdTrip = tripDAO.create(new TripDTO(trip));
        ctx.res().setStatus(201);
        ctx.json(createdTrip, TripDTO.class);
    }

    @Override
    public void update(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        TripDTO tripDTO = dao.update(id, validateEntity(ctx));
        ctx.res().setStatus(200);
        ctx.json(tripDTO, TripDTO.class);

    }

    @Override
    public void delete(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.res().setStatus(204);

    }

    @Override
    public boolean validatePrimaryKey(Integer integer){ return dao.validatePrimaryKey(integer); }

    @Override
    public TripDTO validateEntity(Context ctx){

        return ctx.bodyValidator(TripDTO.class)
                .check(t -> t.getTripName() != null && !t.getTripName().isEmpty(), "Trip name is required")
                .check(t -> t.getStartTime() != null, "Start time is required")
                .check(t -> t.getEndTime() != null, "End time is required")
                .check(t -> t.getEndTime().isAfter(t.getStartTime()), "End time must be after start time")
                .check(t -> t.getLocationCoordinates() != null && !t.getLocationCoordinates().isEmpty(), "Location coordinates are required")
                .check(t -> t.getPrice() > 0, "Price must be greater than 0")
                .check(t -> t.getCategory() != null, "Category is required")
                .check(t -> t.getGuideId() != null, "Guide is required")
                .get();
    }

}
