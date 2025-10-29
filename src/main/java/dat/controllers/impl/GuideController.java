package dat.controllers.impl;

import dat.config.HibernateConfig;
import dat.controllers.IController;
import dat.daos.impl.GuideDAO;
import dat.dtos.GuideDTO;
import dat.entities.Guide;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class GuideController implements IController<GuideDTO, Integer> {

    private final GuideDAO dao;

    public GuideController(){
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory("trip");
        this.dao = GuideDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        GuideDTO guideDTO = dao.read(id);
        ctx.res().setStatus(200);
        ctx.json(guideDTO, GuideDTO.class);

    }

    @Override
    public void readAll(Context ctx){

        List<GuideDTO> guideDTOS = dao.readAll();
        ctx.res().setStatus(200);
        ctx.json(guideDTOS, GuideDTO.class);

    }

    @Override
    public void create(Context ctx){

        GuideDTO jsonRequest = ctx.bodyAsClass(GuideDTO.class);
        GuideDTO guideDTO = dao.create(jsonRequest);
        ctx.res().setStatus(201);
        ctx.json(guideDTO, GuideDTO.class);

    }

    @Override
    public void update(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey,"Not a valid id").get();
        GuideDTO guideDTO = dao.update(id, validateEntity(ctx));
        ctx.res().setStatus(200);
        ctx.json(guideDTO, Guide.class);

    }

    @Override
    public void delete(Context ctx){

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.res().setStatus(204);

    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        return dao.validatePrimaryKey(integer);
    }

    @Override
    public GuideDTO validateEntity(Context ctx){

        return ctx.bodyValidator(GuideDTO.class)
                .check(g -> g.getGuideName() != null && !g.getGuideName().isEmpty(), "Guide name must be set")
                .check(g -> g.getGuidePhoneNumber() != null && !g.getGuidePhoneNumber().isEmpty(), "Guide phone number must be set")
                .check(g -> g.getGuideEmail() != null && !g.getGuideEmail().isEmpty(),"Guide email must be set")
                .get();
    }

}
