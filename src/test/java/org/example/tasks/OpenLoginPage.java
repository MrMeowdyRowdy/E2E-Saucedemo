package org.example.tasks;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogType;

/**
 * Opens the login page. Chrome can reload its certificate verifier about a second after a fresh start and then
 * cancels the requests in flight; if that hits the app's only script, the page stays blank. That one browser error
 * is answered with another load. Anything else (site down, script error) is left alone and fails the scenario.
 */
public class OpenLoginPage implements Interaction {

    private static final String STARTUP_RACE = "ERR_CERT_VERIFIER_CHANGED";
    private static final int ATTEMPTS = 3;

    public static OpenLoginPage now() {
        return Tasks.instrumented(OpenLoginPage.class);
    }

    @Override
    @Step("{0} opens the login page")
    public <T extends Actor> void performAs(T actor) {
        for (int attempt = 1; attempt < ATTEMPTS; attempt++) {
            if (loadedWithoutStartupRace(actor)) return;
        }
        BrowseTheWeb.as(actor).openAt("/");
    }

    private static boolean loadedWithoutStartupRace(Actor actor) {
        try {
            BrowseTheWeb.as(actor).openAt("/");
        } catch (WebDriverException e) {
            if (String.valueOf(e.getMessage()).contains(STARTUP_RACE)) return false;
            throw e;
        }
        return BrowseTheWeb.as(actor).getDriver().manage().logs().get(LogType.BROWSER).getAll().stream()
                .noneMatch(entry -> entry.getMessage().contains(STARTUP_RACE));
    }
}
