package com.restaurant.util;

import com.restaurant.model.MenuItem;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Static factory that provides the restaurant's full menu data.
 * In a production app this would load from a database or REST API.
 */
public class MenuData {

    private MenuData() {}   // utility class

    public static final String CAT_STARTERS  = "Starters";
    public static final String CAT_MAINS     = "Mains";
    public static final String CAT_PASTA     = "Pasta & Rice";
    public static final String CAT_DESSERTS  = "Desserts";
    public static final String CAT_DRINKS    = "Drinks";

    private static final List<MenuItem> ALL_ITEMS = Arrays.asList(

        // ── Starters ──────────────────────────────────────────────────────────
        new MenuItem("S001", "Bruschetta al Pomodoro",
            "Grilled sourdough, heirloom tomatoes, fresh basil, aged balsamic",
            9.50, CAT_STARTERS, "🍅", true),
        new MenuItem("S002", "Burrata & Prosciutto",
            "Creamy burrata, San Daniele prosciutto, rocket, truffle oil",
            16.00, CAT_STARTERS, "🧀", true),
        new MenuItem("S003", "Calamari Fritti",
            "Crispy squid rings, spicy arrabbiata dip, lemon wedge",
            13.50, CAT_STARTERS, "🦑", false),
        new MenuItem("S004", "Soup of the Day",
            "Ask your server for today's seasonal creation",
            8.00, CAT_STARTERS, "🥣", false),
        new MenuItem("S005", "Antipasto Platter",
            "Cured meats, marinated olives, pickled vegetables, grissini — serves two",
            22.00, CAT_STARTERS, "🫒", false),

        // ── Mains ─────────────────────────────────────────────────────────────
        new MenuItem("M001", "Bistecca Fiorentina",
            "28-day dry-aged T-bone, rosemary butter, roasted potatoes",
            52.00, CAT_MAINS, "🥩", true),
        new MenuItem("M002", "Branzino al Forno",
            "Whole roasted sea bass, capers, lemon, cherry tomatoes",
            34.00, CAT_MAINS, "🐟", true),
        new MenuItem("M003", "Pollo alla Parmigiana",
            "Breaded chicken breast, San Marzano tomato, mozzarella, basil",
            26.00, CAT_MAINS, "🍗", false),
        new MenuItem("M004", "Melanzane alla Parmigiana",
            "Layered aubergine, tomato ragù, mozzarella, Parmigiano Reggiano (V)",
            22.00, CAT_MAINS, "🍆", false),
        new MenuItem("M005", "Osso Buco Milanese",
            "Braised veal shank, gremolata, saffron risotto",
            44.00, CAT_MAINS, "🍖", true),

        // ── Pasta & Rice ──────────────────────────────────────────────────────
        new MenuItem("P001", "Cacio e Pepe",
            "Tonnarelli pasta, Pecorino Romano, Parmigiano, black pepper",
            18.00, CAT_PASTA, "🍝", true),
        new MenuItem("P002", "Pappardelle al Ragù",
            "Slow-cooked beef & pork ragù, wide ribbons, shaved Parmigiano",
            22.00, CAT_PASTA, "🍝", true),
        new MenuItem("P003", "Risotto ai Funghi",
            "Arborio rice, porcini & wild mushrooms, truffle oil, Parmigiano",
            24.00, CAT_PASTA, "🍚", false),
        new MenuItem("P004", "Spaghetti alle Vongole",
            "Clams, white wine, garlic, chilli, flat-leaf parsley",
            26.00, CAT_PASTA, "🍝", false),
        new MenuItem("P005", "Gnocchi al Pesto",
            "Homemade potato gnocchi, Ligurian basil pesto, pine nuts (V)",
            20.00, CAT_PASTA, "🌿", false),

        // ── Desserts ──────────────────────────────────────────────────────────
        new MenuItem("D001", "Tiramisù Classico",
            "Savoiardo biscuits, mascarpone, espresso, cocoa — our signature",
            11.00, CAT_DESSERTS, "☕", true),
        new MenuItem("D002", "Panna Cotta al Limone",
            "Vanilla panna cotta, Amalfi lemon curd, candied zest",
            10.00, CAT_DESSERTS, "🍋", false),
        new MenuItem("D003", "Cioccolato Fondente",
            "Warm dark chocolate fondant, salted caramel gelato",
            12.00, CAT_DESSERTS, "🍫", true),
        new MenuItem("D004", "Affogato",
            "Double espresso poured over Fior di Latte gelato",
            9.00, CAT_DESSERTS, "🍦", false),
        new MenuItem("D005", "Gelato Misto",
            "Three scoops: choose from today's flavours",
            8.00, CAT_DESSERTS, "🍨", false),

        // ── Drinks ────────────────────────────────────────────────────────────
        new MenuItem("R001", "Sparkling Water (750 ml)",
            "San Pellegrino",
            5.00, CAT_DRINKS, "💧", false),
        new MenuItem("R002", "Still Water (750 ml)",
            "Acqua Panna",
            5.00, CAT_DRINKS, "🫗", false),
        new MenuItem("R003", "Soft Drinks",
            "Cola, Diet Cola, Lemonade, Orange Juice",
            4.50, CAT_DRINKS, "🥤", false),
        new MenuItem("R004", "Espresso",
            "Single or double shot — Ethiopian single origin",
            3.50, CAT_DRINKS, "☕", false),
        new MenuItem("R005", "Cocktail of the Day",
            "Ask your server for today's seasonal creation",
            14.00, CAT_DRINKS, "🍹", true),
        new MenuItem("R006", "House Wine (glass)",
            "Red, White or Rosé — ask your server for the current selection",
            9.00, CAT_DRINKS, "🍷", false)
    );

    public static List<MenuItem> getAllItems() {
        return ALL_ITEMS;
    }

    public static List<String> getCategories() {
        return ALL_ITEMS.stream()
            .map(MenuItem::getCategory)
            .distinct()
            .collect(Collectors.toList());
    }

    public static List<MenuItem> getByCategory(String category) {
        return ALL_ITEMS.stream()
            .filter(item -> item.getCategory().equals(category))
            .collect(Collectors.toList());
    }

    public static List<MenuItem> getPopularItems() {
        return ALL_ITEMS.stream()
            .filter(MenuItem::isPopular)
            .collect(Collectors.toList());
    }

    public static List<MenuItem> search(String query) {
        String lower = query.toLowerCase();
        return ALL_ITEMS.stream()
            .filter(item ->
                item.getName().toLowerCase().contains(lower) ||
                item.getDescription().toLowerCase().contains(lower) ||
                item.getCategory().toLowerCase().contains(lower))
            .collect(Collectors.toList());
    }
}
