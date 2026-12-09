package java.de.evaluation.loan;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class FrontendController {
    @GetMapping({"/geraete", "/geraete/", "/geraete/{segment:[a-zA-Z0-9-]+}", "/geraete/{segment:[a-zA-Z0-9-]+}/",
            "/ausleihen", "/ausleihen/", "/ausleihen/{segment:[a-zA-Z0-9-]+}", "/ausleihen/{segment:[a-zA-Z0-9-]+}/",
            "/statistik", "/statistik/"})
    String forwardToAngular() {
        return "forward:/index.html";
    }
}
