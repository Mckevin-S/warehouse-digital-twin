package com.mckevin.warehousetwin.domain.model;

import java.util.UUID;

/** Scénario ou exécution introuvable. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, UUID id) {
        super(what + " introuvable : " + id);
    }
}
