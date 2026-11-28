package com.agenticcs.communication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

/** Exercises commons-text (StringSubstitutor). */
class MessageTemplatesTest {

    private final MessageTemplates templates = new MessageTemplates();

    @Test
    void rendersWelcomeMessage() {
        String text = templates.render("welcome", Map.of("firstName", "Ada", "product", "ACS Insurance"));
        assertThat(text).isEqualTo("Hello Ada, welcome to ACS Insurance!");
    }

    @Test
    void rendersPaymentReminder() {
        String text = templates.render("payment-reminder",
                Map.of("firstName", "Ada", "amount", "CHF 120.00", "dueDate", "2026-12-31"));
        assertThat(text).isEqualTo("Dear Ada, your payment of CHF 120.00 is due on 2026-12-31.");
    }

    @Test
    void missingVariableIsAnError() {
        assertThatThrownBy(() -> templates.render("welcome", Map.of("firstName", "Ada")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("product");
    }

    @Test
    void variableValuesAreNotInterpolated() {
        String text = templates.render("welcome", Map.of("firstName", "${sys:user.home}", "product", "x"));
        assertThat(text).isEqualTo("Hello ${sys:user.home}, welcome to x!");
    }

    @Test
    void unknownTemplateIsAnError() {
        assertThatThrownBy(() -> templates.render("nope", Map.of()))
                .isInstanceOf(NoSuchElementException.class);
    }
}
