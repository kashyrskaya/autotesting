package com.autotesting.model;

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
