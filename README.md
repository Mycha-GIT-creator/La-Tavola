# 🍽️ La Tavola — Restaurant Ordering System

A polished, production-grade **JavaFX desktop application** for in-restaurant order management. Built with a warm Italian-bistro aesthetic, it enables staff or customers to browse a categorised menu, build an order, adjust quantities, and print a formatted bill — all from a single, responsive window.

---

## ✨ Features

| Feature | Details |
|---|---|
| **Categorised Menu** | Items grouped into Starters, Mains, Pasta & Rice, Desserts, Drinks |
| **Live Search** | Instantly filters menu by name, description, or category as you type |
| **Popular Highlights** | Badge on popular dishes; dedicated "⭐ Popular" filter tab |
| **Add / Remove / Adjust** | Inline ＋ / − buttons in the order table; remove single items with ✕ |
| **Real-time Totals** | Subtotal, 8% tax, grand total, and suggested 15% tip update instantly |
| **Special Instructions** | Per-order free-text notes field for allergies and preferences |
| **Table Selector** | Spinner (1–30); synced to the active order |
| **Guest Name** | Optional customer name recorded with each order |
| **Place Order** | Confirms and prints an order summary dialog |
| **Print Bill** | Generates a formatted ASCII receipt with all line items |
| **Live Clock** | Updates the status bar with the current date and time |
| **Dark Bistro Theme** | Custom CSS with warm terracotta, cream, and gold palette |

---

## 🖼️ Screenshots

> Screenshots will appear here after your first run. The layout is a horizontal split-pane:
> - **Left panel** — scrollable menu card grid with category tabs and search bar
> - **Right panel** — live order summary with adjustable quantities, notes, and totals

```
┌──────────────────────────────────────────────────────────────────────────┐
│  🍽 La Tavola   Fine Italian Dining    ⌕ Search…    Table [1]  🛒 Order  │
├───────────────────────────────────────────┬──────────────────────────────┤
│  [All] [Starters] [Mains] [Pasta] [+]    │  Current Order               │
│                                           │  Guest: ____________         │
│  ┌──────────────┐  ┌──────────────┐      │  ─────────────────────────── │
│  │ 🍅 Bruschetta│  │ 🧀 Burrata  │      │  Bruschetta  x2   $19.00     │
│  │  $9.50    [+]│  │  $16.00  [+]│      │  Osso Buco   x1   $44.00     │
│  └──────────────┘  └──────────────┘      │  ─────────────────────────── │
│  ┌──────────────┐  ┌──────────────┐      │  Subtotal          $63.00    │
│  │ 🦑 Calamari  │  │ 🍝 Cacio e  │      │  Tax (8%)           $5.04    │
│  │  $13.50   [+]│  │  $18.00  [+]│      │  TOTAL             $68.04    │
│  └──────────────┘  └──────────────┘      │                              │
│                                           │  [🧾 Place Order]            │
│                                           │  [   Print Bill   ]          │
├───────────────────────────────────────────┴──────────────────────────────┤
│  Ready — welcome to La Tavola                         Sat, May 23 · PM   │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| UI Framework | JavaFX 21.0.2 |
| Layout | FXML + JavaFX Scene Builder compatible |
| Styling | JavaFX CSS (custom design tokens) |
| Build tool | Apache Maven 3.8+ |
| Architecture | MVC — Model / FXML View / Controller |

---

## 📁 Project Structure

```
restaurant-ordering-system/
├── pom.xml                                   Maven build file
├── README.md
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java              Java module declaration
        │   └── com/restaurant/
        │       ├── Main.java                 Application entry point
        │       ├── controller/
        │       │   └── MainController.java   FXML controller (all UI logic)
        │       ├── model/
        │       │   ├── MenuItem.java         Immutable menu item data
        │       │   ├── OrderItem.java        Mutable order line (qty + instructions)
        │       │   └── Order.java            Order aggregate (items + totals)
        │       └── util/
        │           └── MenuData.java         Static menu catalogue & search helpers
        └── resources/
            └── com/restaurant/
                ├── main.fxml                 Root FXML layout
                └── styles.css               Full CSS theme
```

---

## ⚙️ Prerequisites

| Requirement | Version |
|---|---|
| JDK | 17 or later (21 recommended) |
| Maven | 3.8 or later |
| JavaFX | Bundled via Maven — no separate install needed |

> **Note:** JavaFX is declared as a Maven dependency, so it is downloaded automatically on first build. You do **not** need to install the JavaFX SDK separately.

---

## 🚀 Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/restaurant-ordering-system.git
cd restaurant-ordering-system
```

### 2. Build the project

```bash
mvn clean compile
```

### 3. Run the application

```bash
mvn javafx:run
```

That's it — the La Tavola window will open immediately.

---

## 🔧 Build Commands Reference

| Command | Purpose |
|---|---|
| `mvn clean compile` | Compile all sources |
| `mvn javafx:run` | Compile and launch the JavaFX application |
| `mvn package` | Build a JAR (note: JavaFX apps need the runtime on the classpath) |
| `mvn javafx:jlink` | Create a self-contained native image (`target/restaurant-app/`) |

### Running the jlink image (no JDK required on target machine)

```bash
mvn javafx:jlink
./target/restaurant-app/bin/restaurant-app   # Linux / macOS
target\restaurant-app\bin\restaurant-app.bat  # Windows
```

---

## 🏗️ Architecture Overview

The project follows a standard **MVC** pattern:

```
View  (main.fxml + styles.css)
  │  declarative layout + CSS styling
  │
Controller  (MainController.java)
  │  listens to FXML actions
  │  calls model methods
  │  updates labels / tables
  │
Model  (Order, OrderItem, MenuItem)
  │  pure business logic
  │  JavaFX ObservableList for live table binding
  │
Data Layer  (MenuData.java)
     static catalogue — replace with DB/REST call for production
```

### Key design decisions

- **`Order.getItems()` returns an `ObservableList<OrderItem>`** — bound directly to the `TableView`, so any add/remove automatically refreshes the UI without manual refresh calls.
- **`OrderItem` uses `IntegerProperty` for quantity** — enables future binding to spinners or other controls without additional listeners.
- **CSS custom properties (design tokens)** — all colours are defined as `-color-*` properties on `.root`, making a full theme swap a one-line change.
- **`MenuData` is stateless and replaceable** — swap `getAllItems()` with a JDBC or HTTP call and nothing else changes.

---

## 🎨 Customisation

### Changing the menu

Edit `MenuData.java`. Each item follows this constructor:

```java
new MenuItem(
    "ID",           // unique string ID
    "Name",         // display name
    "Description",  // shown on the card
    12.50,          // price (double)
    CAT_MAINS,      // category constant
    "🍝",           // emoji shown on card
    true            // mark as popular?
)
```

### Changing tax / tip rates

Open `Order.java` and adjust the constants at the top:

```java
private static final double TAX_RATE = 0.08;   // 8%
private static final double TIP_RATE = 0.15;   // 15%
```

### Changing the colour theme

All palette values live in `styles.css` under `.root`:

```css
.root {
    -color-accent:       #c8913a;   /* gold — change to brand colour */
    -color-bg:           #1a1208;   /* darkest background */
    -color-text-primary: #f5ead5;   /* main text */
    /* … */
}
```

### Adding a database backend

Replace the static list in `MenuData.java` with a JDBC query:

```java
public static List<MenuItem> getAllItems() {
    // Connect to your DB and return items
    return jdbcRepository.findAllMenuItems();
}
```

No other files need to change.

---

## 🗺️ Roadmap

Potential next features for contributors:

- [ ] SQLite / H2 persistence for orders
- [ ] Multiple concurrent order tabs
- [ ] Kitchen display / order queue screen
- [ ] Admin panel to add / edit menu items
- [ ] Receipt printing via `javax.print`
- [ ] Daily sales report export (CSV / PDF)
- [ ] Loyalty / discount coupon system
- [ ] Unit & integration tests with JUnit 5 + TestFX

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "feat: describe your change"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

Please follow the existing code style (Allman-adjacent braces, 4-space indent, Javadoc on public members).

---

## 📄 License

This project is licensed under the **MIT License** — see `LICENSE` for details.

---

## 🙏 Acknowledgements

- [OpenJFX](https://openjfx.io/) — the open-source JavaFX project
- [JavaFX Maven Plugin](https://github.com/openjfx/javafx-maven-plugin) — painless JavaFX builds
- Inspired by real point-of-sale systems used in hospitality
