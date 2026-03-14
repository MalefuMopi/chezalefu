package com.example.chezmopi.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * MODEL — All menu data in one place.
 * Single source of truth for the menu.
 */
public class MenuData {

    public static final List<MenuItem> STARTERS = Arrays.asList(
        new MenuItem("Soup of the Day",        "Chef's fresh daily creation",          28.00, "Starters"),
        new MenuItem("Prawn Cocktail",          "Chilled prawns, Marie Rose sauce",     45.00, "Starters"),
        new MenuItem("Bruschetta al Pomodoro",  "Toasted bread, tomato, fresh basil",   35.00, "Starters"),
        new MenuItem("Caesar Salad",            "Romaine, croutons, parmesan",          38.00, "Starters")
    );

    public static final List<MenuItem> MAINS = Arrays.asList(
        new MenuItem("Grilled Rib-Eye Steak",  "250g, herb butter, seasonal veg",      120.00, "Mains"),
        new MenuItem("Roasted Herb Chicken",   "Free-range, garlic jus, roast potato",  75.00, "Mains"),
        new MenuItem("Grilled Lemon Sole",     "Pan-seared, capers, beurre blanc",       95.00, "Mains"),
        new MenuItem("Pasta Bolognese",        "Slow-cooked beef ragu, pappardelle",     70.00, "Mains"),
        new MenuItem("Beef & Fragrant Rice",   "Braised beef, jasmine rice, herbs",      85.00, "Mains"),
        new MenuItem("Vegetable Risotto",      "Arborio rice, wild mushrooms, truffle",  65.00, "Mains")
    );

    public static final List<MenuItem> DESSERTS = Arrays.asList(
        new MenuItem("Creme Brulee",       "Vanilla custard, caramelised sugar",    35.00, "Desserts"),
        new MenuItem("Chocolate Fondant",  "Warm, served with vanilla ice cream",   38.00, "Desserts"),
        new MenuItem("Mille-Feuille",      "Puff pastry, pastry cream, berries",    30.00, "Desserts"),
        new MenuItem("Vanilla Ice Cream",  "Three scoops, berry coulis",            28.00, "Desserts")
    );

    public static final List<MenuItem> DRINKS = Arrays.asList(
        new MenuItem("Still Water",        "500ml chilled",               10.00, "Drinks"),
        new MenuItem("Sparkling Water",    "500ml chilled",               12.00, "Drinks"),
        new MenuItem("Coca-Cola",          "330ml, glass served",         15.00, "Drinks"),
        new MenuItem("Fresh Orange Juice", "Freshly squeezed",            20.00, "Drinks"),
        new MenuItem("Lemonade",           "House-made, mint",            15.00, "Drinks"),
        new MenuItem("Mango Juice",        "Tropical blend",              22.00, "Drinks"),
        new MenuItem("Black Coffee",       "Single origin espresso",      18.00, "Drinks"),
        new MenuItem("Red Wine",           "Glass — house Cabernet",      55.00, "Drinks"),
        new MenuItem("Champagne",          "Glass — Moet & Chandon",      85.00, "Drinks")
    );

    public static List<MenuItem> allItems() {
        List<MenuItem> all = new ArrayList<>();
        all.addAll(STARTERS);
        all.addAll(MAINS);
        all.addAll(DESSERTS);
        all.addAll(DRINKS);
        return all;
    }
}
