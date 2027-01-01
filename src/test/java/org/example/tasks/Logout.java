package org.example.tasks;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isPresent;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.example.ui.ProductsPage;

public class Logout implements Task {
    public static Logout now() { return Tasks.instrumented(Logout.class); }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                // opened at the very moment the app hides it, the menu stays invisible although it is open
                WaitUntil.the(ProductsPage.CLOSED_MENU, isPresent()),
                Click.on(ProductsPage.MENU_BUTTON),
                Click.on(ProductsPage.LOGOUT_LINK)
        );
    }
}
