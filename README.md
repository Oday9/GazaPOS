# Gaza POS & Debt Manager

This is our Android app project for a small shop. It is made to keep track of products, sales, and customer debts, and it can store its data on the phone without needing internet.

## Phase 1

In Phase 1, we worked on the database and its design. In Phase 2, we added the PIN screen, navigation, and the product, stock, category, and customer screens. Some features, such as sales and reports, are still placeholders for the next phase.

- The database diagram is in `docs/erd.svg`.
- `PosDatabaseHelper.java` creates the SQLite tables and their relationships.
- `PosRepository.java` contains the code for reading and writing data. It uses a background thread and provides LiveData lists for the tables.
- Stock restocks and count adjustments update the product quantity and add a stock movement together.
- The app creates sample categories, products, and customers the first time it opens on an empty database.
- The PIN is saved as a salted hash, not as plain text. Five incorrect attempts lock the screen for 30 seconds.
- Products can be searched by name or code and filtered by category or low stock. Stock changes are saved in the movement history.
- Customers can be added, edited, and viewed in all-customer or debtor tabs.
- `Entities.java` contains the Java classes used for the database records.
- `MainActivity.java` contains the bottom navigation and side menu. The later-phase screens open as placeholders for now.
- The app asks for a PIN on startup. It also asks again after the app is sent to the background.

## Database tables

| Table | Primary key | Foreign keys |
| --- | --- | --- |
| Category | `id` | — |
| Product | `id` | `category_id` → Category |
| Customer | `id` | — |
| Invoice | `id` | `customer_id` → Customer (optional) |
| InvoiceItem | `id` | `invoice_id` → Invoice; `product_id` → Product |
| Payment | `id` | `invoice_id` → Invoice (optional); `customer_id` → Customer (optional) |
| StockMovement | `id` | `product_id` → Product |

A category can have many products. A customer can have many invoices and payments. An invoice can contain several items and payments, and a product can appear in many invoice items and stock movements.

## Run the project

Open this project in Android Studio, wait for Gradle sync to finish, and run the `app` configuration on an emulator or Android phone. The local `gaza_pos.db` database and sample data are created the first time the app opens.
