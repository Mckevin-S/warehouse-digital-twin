package com.mckevin.warehousetwin.domain.model;

/**
 * État de l'entrepôt relevé à intervalle régulier.
 *
 * @param minute          instant du relevé, en minutes depuis le début
 * @param stock           palettes en stock
 * @param trucksWaiting   camions en attente d'un quai
 * @param busyDocks       quais occupés
 * @param ordersBacklog   commandes en attente de préparation
 * @param busyPickers     préparateurs occupés
 */
public record TimelinePoint(int minute, int stock, int trucksWaiting, int busyDocks, int ordersBacklog, int busyPickers) {
}
