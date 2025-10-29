package dat.routes;

import dat.controllers.impl.GuideController;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

public class GuideRoute {

    private final GuideController guideController = new GuideController();

    protected EndpointGroup getRoutes() {
        return () -> {

            post("/", guideController::create);
            get("/", guideController::readAll);
            get("/{id}", guideController::read);
            put("/{id}", guideController::update);
            delete("/{id}", guideController::delete);

        };
    }
}
