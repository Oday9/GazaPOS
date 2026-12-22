package oday.alqarra.gazapos_odayalqarra.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Category;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Customer;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Invoice;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.InvoiceItem;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Payment;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Product;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.StockMovement;

public final class PosRepository implements AutoCloseable {
    public interface WriteCallback {
        void onSuccess(long rowId);

        void onError(String message);
    }

    private interface WriteOperation {
        long execute(SQLiteDatabase db);
    }

    private interface RowMapper<T> {
        T map(Cursor cursor);
    }

    private final PosDatabaseHelper databaseHelper;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<List<Customer>> customers = new MutableLiveData<>();
    private final MutableLiveData<List<Invoice>> invoices = new MutableLiveData<>();
    private final MutableLiveData<List<InvoiceItem>> invoiceItems = new MutableLiveData<>();
    private final MutableLiveData<List<Payment>> payments = new MutableLiveData<>();
    private final MutableLiveData<List<StockMovement>> stockMovements = new MutableLiveData<>();
    private final MutableLiveData<String> databaseErrors = new MutableLiveData<>();

    public PosRepository(Context context) {
        databaseHelper = new PosDatabaseHelper(context.getApplicationContext());
        databaseExecutor.execute(this::refreshAllSafely);
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<List<Customer>> getCustomers() {
        return customers;
    }

    public LiveData<List<Invoice>> getInvoices() {
        return invoices;
    }

    public LiveData<List<InvoiceItem>> getInvoiceItems() {
        return invoiceItems;
    }

    public LiveData<List<Payment>> getPayments() {
        return payments;
    }

    public LiveData<List<StockMovement>> getStockMovements() {
        return stockMovements;
    }

    public LiveData<String> getDatabaseErrors() {
        return databaseErrors;
    }

    public void insertCategory(String name, WriteCallback callback) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_CATEGORIES, null, values),
                callback);
    }

    public void updateCategory(Category category, WriteCallback callback) {
        ContentValues values = new ContentValues();
        values.put("name", category.name);
        updateById(PosDatabaseHelper.TABLE_CATEGORIES, category.id, values, callback);
    }

    public void deleteCategory(long id, WriteCallback callback) {
        deleteById(PosDatabaseHelper.TABLE_CATEGORIES, id, callback);
    }

    public void insertProduct(Product product, WriteCallback callback) {
        ContentValues values = productValues(product);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_PRODUCTS, null, values),
                callback);
    }

    public void updateProduct(Product product, WriteCallback callback) {
        updateById(PosDatabaseHelper.TABLE_PRODUCTS, product.id, productValues(product), callback);
    }

    public void deleteProduct(long id, WriteCallback callback) {
        deleteById(PosDatabaseHelper.TABLE_PRODUCTS, id, callback);
    }

    public void insertCustomer(Customer customer, WriteCallback callback) {
        ContentValues values = customerValues(customer);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_CUSTOMERS, null, values),
                callback);
    }

    public void updateCustomer(Customer customer, WriteCallback callback) {
        updateById(PosDatabaseHelper.TABLE_CUSTOMERS, customer.id, customerValues(customer),
                callback);
    }

    public void deleteCustomer(long id, WriteCallback callback) {
        deleteById(PosDatabaseHelper.TABLE_CUSTOMERS, id, callback);
    }

    public void insertInvoice(Invoice invoice, WriteCallback callback) {
        ContentValues values = invoiceValues(invoice);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_INVOICES, null, values),
                callback);
    }

    public void updateInvoice(Invoice invoice, WriteCallback callback) {
        updateById(PosDatabaseHelper.TABLE_INVOICES, invoice.id, invoiceValues(invoice), callback);
    }

    public void insertInvoiceItem(InvoiceItem item, WriteCallback callback) {
        ContentValues values = invoiceItemValues(item);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_INVOICE_ITEMS, null, values),
                callback);
    }

    public void insertPayment(Payment payment, WriteCallback callback) {
        ContentValues values = paymentValues(payment);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_PAYMENTS, null, values),
                callback);
    }

    public void insertStockMovement(StockMovement movement, WriteCallback callback) {
        ContentValues values = stockMovementValues(movement);
        executeWrite(db -> db.insertOrThrow(PosDatabaseHelper.TABLE_STOCK_MOVEMENTS, null, values),
                callback);
    }

    private void updateById(String table, long id, ContentValues values, WriteCallback callback) {
        executeWrite(db -> {
            int updated = db.update(table, values, "id = ?", new String[]{String.valueOf(id)});
            if (updated == 0) {
                throw new IllegalArgumentException("No row with id " + id + " in " + table);
            }
            return id;
        }, callback);
    }

    private void deleteById(String table, long id, WriteCallback callback) {
        executeWrite(db -> {
            int deleted = db.delete(table, "id = ?", new String[]{String.valueOf(id)});
            if (deleted == 0) {
                throw new IllegalArgumentException("No row with id " + id + " in " + table);
            }
            return deleted;
        }, callback);
    }

    private void executeWrite(WriteOperation operation, WriteCallback callback) {
        databaseExecutor.execute(() -> {
            try {
                long result = operation.execute(databaseHelper.getWritableDatabase());
                refreshAllSafely();
                if (callback != null) {
                    mainThreadHandler.post(() -> callback.onSuccess(result));
                }
            } catch (SQLiteException | IllegalArgumentException exception) {
                String message = exception.getMessage() == null
                        ? "Database operation failed" : exception.getMessage();
                databaseErrors.postValue(message);
                if (callback != null) {
                    mainThreadHandler.post(() -> callback.onError(message));
                }
            }
        });
    }

    private void refreshAllSafely() {
        try {
            SQLiteDatabase db = databaseHelper.getReadableDatabase();
            categories.postValue(queryAll(db, PosDatabaseHelper.TABLE_CATEGORIES, "name",
                    cursor -> new Category(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                            cursor.getString(cursor.getColumnIndexOrThrow("name")))));
            products.postValue(queryAll(db, PosDatabaseHelper.TABLE_PRODUCTS, "name",
                    PosRepository::readProduct));
            customers.postValue(queryAll(db, PosDatabaseHelper.TABLE_CUSTOMERS, "name",
                    PosRepository::readCustomer));
            invoices.postValue(queryAll(db, PosDatabaseHelper.TABLE_INVOICES, "date_time DESC",
                    PosRepository::readInvoice));
            invoiceItems.postValue(queryAll(db, PosDatabaseHelper.TABLE_INVOICE_ITEMS, "id",
                    PosRepository::readInvoiceItem));
            payments.postValue(queryAll(db, PosDatabaseHelper.TABLE_PAYMENTS, "date_time DESC",
                    PosRepository::readPayment));
            stockMovements.postValue(queryAll(db, PosDatabaseHelper.TABLE_STOCK_MOVEMENTS,
                    "date_time DESC", PosRepository::readStockMovement));
            databaseErrors.postValue(null);
        } catch (SQLiteException exception) {
            databaseErrors.postValue(exception.getMessage() == null
                    ? "Database read failed" : exception.getMessage());
        }
    }

    private static <T> List<T> queryAll(SQLiteDatabase db, String table, String orderBy,
                                        RowMapper<T> mapper) {
        List<T> rows = new ArrayList<>();
        try (Cursor cursor = db.query(table, null, null, null, null, null, orderBy)) {
            while (cursor.moveToNext()) {
                rows.add(mapper.map(cursor));
            }
        }
        return rows;
    }

    private static Product readProduct(Cursor cursor) {
        return new Product(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("code")),
                cursor.getLong(cursor.getColumnIndexOrThrow("category_id")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("buy_price")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("sell_price")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
                cursor.getString(cursor.getColumnIndexOrThrow("unit")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("min_stock")),
                cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
    }

    private static Customer readCustomer(Cursor cursor) {
        int reminderColumn = cursor.getColumnIndexOrThrow("reminder_date");
        Long reminderDate = cursor.isNull(reminderColumn) ? null : cursor.getLong(reminderColumn);
        return new Customer(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                cursor.getString(cursor.getColumnIndexOrThrow("notes")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("debt_balance")), reminderDate);
    }

    private static Invoice readInvoice(Cursor cursor) {
        int customerColumn = cursor.getColumnIndexOrThrow("customer_id");
        Long customerId = cursor.isNull(customerColumn) ? null : cursor.getLong(customerColumn);
        return new Invoice(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("number")),
                cursor.getLong(cursor.getColumnIndexOrThrow("date_time")), customerId,
                cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("discount")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("total")),
                cursor.getString(cursor.getColumnIndexOrThrow("payment_method")),
                cursor.getString(cursor.getColumnIndexOrThrow("status")));
    }

    private static InvoiceItem readInvoiceItem(Cursor cursor) {
        return new InvoiceItem(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("invoice_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("product_name")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("buy_price")));
    }

    private static Payment readPayment(Cursor cursor) {
        int invoiceColumn = cursor.getColumnIndexOrThrow("invoice_id");
        int customerColumn = cursor.getColumnIndexOrThrow("customer_id");
        Long invoiceId = cursor.isNull(invoiceColumn) ? null : cursor.getLong(invoiceColumn);
        Long customerId = cursor.isNull(customerColumn) ? null : cursor.getLong(customerColumn);
        return new Payment(cursor.getLong(cursor.getColumnIndexOrThrow("id")), invoiceId, customerId,
                cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                cursor.getString(cursor.getColumnIndexOrThrow("method")),
                cursor.getString(cursor.getColumnIndexOrThrow("provider_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("reference_no")),
                cursor.getLong(cursor.getColumnIndexOrThrow("date_time")),
                cursor.getString(cursor.getColumnIndexOrThrow("type")));
    }

    private static StockMovement readStockMovement(Cursor cursor) {
        return new StockMovement(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("product_id")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("quantity_change")),
                cursor.getString(cursor.getColumnIndexOrThrow("reason")),
                cursor.getLong(cursor.getColumnIndexOrThrow("date_time")));
    }

    private static ContentValues productValues(Product product) {
        ContentValues values = new ContentValues();
        values.put("name", product.name);
        values.put("code", product.code);
        values.put("category_id", product.categoryId);
        values.put("buy_price", product.buyPrice);
        values.put("sell_price", product.sellPrice);
        values.put("quantity", product.quantity);
        values.put("unit", product.unit);
        values.put("min_stock", product.minStock);
        values.put("is_active", product.isActive ? 1 : 0);
        return values;
    }

    private static ContentValues customerValues(Customer customer) {
        ContentValues values = new ContentValues();
        values.put("name", customer.name);
        values.put("phone", customer.phone);
        values.put("notes", customer.notes);
        values.put("debt_balance", customer.debtBalance);
        values.put("reminder_date", customer.reminderDate);
        return values;
    }

    private static ContentValues invoiceValues(Invoice invoice) {
        ContentValues values = new ContentValues();
        values.put("number", invoice.number);
        values.put("date_time", invoice.dateTime);
        values.put("customer_id", invoice.customerId);
        values.put("subtotal", invoice.subtotal);
        values.put("discount", invoice.discount);
        values.put("total", invoice.total);
        values.put("payment_method", invoice.paymentMethod);
        values.put("status", invoice.status);
        return values;
    }

    private static ContentValues invoiceItemValues(InvoiceItem item) {
        ContentValues values = new ContentValues();
        values.put("invoice_id", item.invoiceId);
        values.put("product_id", item.productId);
        values.put("product_name", item.productName);
        values.put("quantity", item.quantity);
        values.put("unit_price", item.unitPrice);
        values.put("buy_price", item.buyPrice);
        return values;
    }

    private static ContentValues paymentValues(Payment payment) {
        ContentValues values = new ContentValues();
        values.put("invoice_id", payment.invoiceId);
        values.put("customer_id", payment.customerId);
        values.put("amount", payment.amount);
        values.put("method", payment.method);
        values.put("provider_name", payment.providerName);
        values.put("reference_no", payment.referenceNo);
        values.put("date_time", payment.dateTime);
        values.put("type", payment.type);
        return values;
    }

    private static ContentValues stockMovementValues(StockMovement movement) {
        ContentValues values = new ContentValues();
        values.put("product_id", movement.productId);
        values.put("quantity_change", movement.quantityChange);
        values.put("reason", movement.reason);
        values.put("date_time", movement.dateTime);
        return values;
    }

    @Override
    public void close() {
        if (!databaseExecutor.isShutdown()) {
            databaseExecutor.execute(databaseHelper::close);
            databaseExecutor.shutdown();
        }
    }
}
