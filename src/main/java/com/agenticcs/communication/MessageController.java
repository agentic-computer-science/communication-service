package com.agenticcs.communication;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {

    private final MessageTemplates templates;

    public MessageController(MessageTemplates templates) {
        this.templates = templates;
    }

    public record RenderedMessage(String template, String text) {}

    @PostMapping("/messages/{template}/render")
    public RenderedMessage render(@PathVariable String template, @RequestBody Map<String, String> variables) {
        return new RenderedMessage(template, templates.render(template, variables));
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> unknownTemplate(NoSuchElementException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> missingVariable(IllegalArgumentException e) {
        return Map.of("error", e.getMessage());
    }
}
