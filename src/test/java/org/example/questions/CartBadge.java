package org.example.questions;

import java.time.Duration;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;
import org.example.ui.ProductsPage;

public class CartBadge {

    public static Question<Integer> count() {
        return actor -> Integer.parseInt(Text.of(ProductsPage.CART_BADGE).answeredBy(actor).trim());
    }

    /** Answers at once, without the implicit wait: "not shown" would otherwise always cost the full 5 s. */
    public static Question<Boolean> isShown() {
        return actor -> !ProductsPage.CART_BADGE.waitingForNoMoreThan(Duration.ZERO).resolveAllFor(actor).isEmpty();
    }
}
