package software.ulpgc.katas;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.katas.architecture.domain.CalculateFibonacciSeriesUseCase;
import software.ulpgc.katas.architecture.ports.Output;
import software.ulpgc.katas.infraestructure.adapters.JavalinContextInput;
import software.ulpgc.katas.infraestructure.adapters.JsonSeriesSerializer;

public class Main {
    static void main() {
        Javalin.create(Main::init).start(8081);
    }

    private static void init(JavalinConfig config) {
        config.routes.get("/fibonacci", Main::fibonacci);
    }

    private static void fibonacci(Context context) {
        try {
            Output output = new CalculateFibonacciSeriesUseCase(new JsonSeriesSerializer())
                    .execute(new JavalinContextInput(context));
            context.result(output.result());
        } catch (Exception e) {
            context.status(400);
            context.redirect("error: n must be an integer between 0 and 100");
        }
    }
}
