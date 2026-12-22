# Gaza POS & Debt Manager

This is our Android app project for a small shop. It is made to keep track of products, sales, and customer debts, and it can store its data on the phone without needing internet.

## Phase 1

For this phase, we worked on the database and its design. The app currently opens to a simple screen; the other screens and features will be added in later phases.

- The database diagram is in `docs/erd.svg`.
- `PosDatabaseHelper.java` creates the SQLite tables and their relationships.
- `PosRepository.java` contains the code for reading and writing data. It uses a background thread and provides LiveData lists for the tables.
- `Entities.java` contains the Java classes used for the database records.
- `MainActivity.java` is the app's starting screen and observes the category list.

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

Open this project in Android Studio, wait for Gradle sync to finish, and run the `app` configuration on an emulator or Android phone. The local `gaza_pos.db` database is created when the app first opens.
