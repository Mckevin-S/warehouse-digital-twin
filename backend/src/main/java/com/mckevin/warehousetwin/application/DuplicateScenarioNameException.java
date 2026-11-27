package com.mckevin.warehousetwin.application;

/** Un autre scénario porte déjà ce nom. */
public class DuplicateScenarioNameException extends RuntimeException {

    public DuplicateScenarioNameException(String name) {
        super("Un scénario nommé « " + name + " » existe déjà.");
    }
}
