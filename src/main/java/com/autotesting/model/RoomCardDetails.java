package com.autotesting.model;

/**
 * Immutable snapshot of a room card's displayed content and interactive state.
 */
public record RoomCardDetails(
        boolean cardDisplayed,
        boolean imageVisible,
        String title,
        String description,
        String priceText,
        boolean bookButtonDisplayed,
        boolean bookButtonEnabled,
        String bookButtonText
) {
}
