package oday.alqarra.gazapos_odayalqarra.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

public final class PosDatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "gaza_pos.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_CUSTOMERS = "customers";
    public static final String TABLE_INVOICES = "invoices";
    public static final String TABLE_INVOICE_ITEMS = "invoice_items";
    public static final String TABLE_PAYMENTS = "payments";
    public static final String TABLE_STOCK_MOVEMENTS = "stock_movements";

    public PosDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE CHECK(length(trim(name)) > 0)"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL CHECK(length(trim(name)) > 0), "
                + "code TEXT NOT NULL UNIQUE CHECK(length(trim(code)) > 0), "
                + "category_id INTEGER NOT NULL, "
                + "buy_price REAL NOT NULL CHECK(buy_price >= 0), "
                + "sell_price REAL NOT NULL CHECK(sell_price >= 0), "
                + "quantity REAL NOT NULL DEFAULT 0 CHECK(quantity >= 0), "
                + "unit TEXT NOT NULL CHECK(unit IN ('PIECE', 'KG', 'BOX')), "
                + "min_stock REAL NOT NULL DEFAULT 0 CHECK(min_stock >= 0), "
                + "is_active INTEGER NOT NULL DEFAULT 1 CHECK(is_active IN (0, 1)), "
                + "FOREIGN KEY(category_id) REFERENCES " + TABLE_CATEGORIES
                + "(id) ON UPDATE CASCADE ON DELETE RESTRICT"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_CUSTOMERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL CHECK(length(trim(name)) > 0), "
                + "phone TEXT NOT NULL, "
                + "notes TEXT, "
                + "debt_balance REAL NOT NULL DEFAULT 0 CHECK(debt_balance >= 0), "
                + "reminder_date INTEGER"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_INVOICES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "number TEXT NOT NULL UNIQUE, "
                + "date_time INTEGER NOT NULL, "
                + "customer_id INTEGER, "
                + "subtotal REAL NOT NULL CHECK(subtotal >= 0), "
                + "discount REAL NOT NULL DEFAULT 0 CHECK(discount >= 0), "
                + "total REAL NOT NULL CHECK(total >= 0), "
                + "payment_method TEXT NOT NULL "
                + "CHECK(payment_method IN ('CASH', 'BANK', 'WALLET', 'DEBT', 'SPLIT')), "
                + "status TEXT NOT NULL CHECK(status IN ('DONE', 'RETURNED')), "
                + "FOREIGN KEY(customer_id) REFERENCES " + TABLE_CUSTOMERS
                + "(id) ON UPDATE CASCADE ON DELETE SET NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_INVOICE_ITEMS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "invoice_id INTEGER NOT NULL, "
                + "product_id INTEGER NOT NULL, "
                + "product_name TEXT NOT NULL, "
                + "quantity REAL NOT NULL CHECK(quantity > 0), "
                + "unit_price REAL NOT NULL CHECK(unit_price >= 0), "
                + "buy_price REAL NOT NULL CHECK(buy_price >= 0), "
                + "FOREIGN KEY(invoice_id) REFERENCES " + TABLE_INVOICES
                + "(id) ON UPDATE CASCADE ON DELETE CASCADE, "
                + "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS
                + "(id) ON UPDATE CASCADE ON DELETE RESTRICT"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_PAYMENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "invoice_id INTEGER, "
                + "customer_id INTEGER, "
                + "amount REAL NOT NULL CHECK(amount > 0), "
                + "method TEXT NOT NULL CHECK(method IN ('CASH', 'BANK', 'WALLET')), "
                + "provider_name TEXT, "
                + "reference_no TEXT, "
                + "date_time INTEGER NOT NULL, "
                + "type TEXT NOT NULL CHECK(type IN ('SALE', 'DEBT_PAYMENT')), "
                + "FOREIGN KEY(invoice_id) REFERENCES " + TABLE_INVOICES
                + "(id) ON UPDATE CASCADE ON DELETE SET NULL, "
                + "FOREIGN KEY(customer_id) REFERENCES " + TABLE_CUSTOMERS
                + "(id) ON UPDATE CASCADE ON DELETE SET NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_STOCK_MOVEMENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "product_id INTEGER NOT NULL, "
                + "quantity_change REAL NOT NULL CHECK(quantity_change != 0), "
                + "reason TEXT NOT NULL CHECK(reason IN ('SALE', 'RESTOCK', 'RETURN', 'ADJUST')), "
                + "date_time INTEGER NOT NULL, "
                + "note TEXT, "
                + "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS
                + "(id) ON UPDATE CASCADE ON DELETE RESTRICT"
                + ")");

        db.execSQL("CREATE INDEX index_products_category_id ON " + TABLE_PRODUCTS
                + "(category_id)");
        db.execSQL("CREATE INDEX index_invoices_customer_id ON " + TABLE_INVOICES
                + "(customer_id)");
        db.execSQL("CREATE INDEX index_invoice_items_invoice_id ON " + TABLE_INVOICE_ITEMS
                + "(invoice_id)");
        db.execSQL("CREATE INDEX index_invoice_items_product_id ON " + TABLE_INVOICE_ITEMS
                + "(product_id)");
        db.execSQL("CREATE INDEX index_payments_invoice_id ON " + TABLE_PAYMENTS
                + "(invoice_id)");
        db.execSQL("CREATE INDEX index_payments_customer_id ON " + TABLE_PAYMENTS
                + "(customer_id)");
        db.execSQL("CREATE INDEX index_stock_movements_product_id ON " + TABLE_STOCK_MOVEMENTS
                + "(product_id)");

        db.execSQL("CREATE TRIGGER prevent_customer_deletion_with_debt "
                + "BEFORE DELETE ON " + TABLE_CUSTOMERS
                + " WHEN OLD.debt_balance > 0 "
                + "BEGIN SELECT RAISE(ABORT, 'Customer has an outstanding debt'); END");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2 && newVersion >= 2) {
            db.execSQL("ALTER TABLE " + TABLE_STOCK_MOVEMENTS + " ADD COLUMN note TEXT");
            oldVersion = 2;
        }
        if (oldVersion != newVersion) {
            throw new SQLiteException("Database migration required: " + oldVersion + " to "
                    + newVersion);
        }
    }
}
