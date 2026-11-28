package com.agenticcs.communication;

import java.util.Map;
import java.util.NoSuchElementException;

import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Component;

/** Renders customer messages from named templates with ${placeholder} variables. */
@Component
public class MessageTemplates {

    private static final Map<String, String> TEMPLATES = Map.of(
            "welcome", "Hello ${firstName}, welcome to ${product}!",
            "payment-reminder", "Dear ${firstName}, your payment of ${amount} is due on ${dueDate}.",
            "password-reset", "Hi ${firstName}, use code ${code} to reset your password.");

    public String render(String templateName, Map<String, String> variables) {
        String template = TEMPLATES.get(templateName);
        if (template == null) {
            throw new NoSuchElementException("Unknown template: " + templateName);
        }
        StringSubstitutor substitutor = new StringSubstitutor(variables);
        substitutor.setEnableUndefinedVariableException(true);
        substitutor.setDisableSubstitutionInValues(true);
        return substitutor.replace(template);
    }
}
