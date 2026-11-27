package com.mckevin.warehousetwin.domain.model;

import java.util.List;

/** Paramètres de scénario incohérents : la liste décrit chaque problème, en français. */
public class InvalidScenarioException extends RuntimeException {

    private final List<String> errors;

    public InvalidScenarioException(List<String> errors) {
        super(String.join(" ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> errors() {
        return errors;
    }
}
