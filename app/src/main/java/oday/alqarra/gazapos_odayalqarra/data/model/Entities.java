package oday.alqarra.gazapos_odayalqarra.data.model;

public final class Entities {
    private Entities() {
    }

    public static final class Category {
        public final long id;
        public final String name;

        public Category(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final class Product {
        public final long id;
        public final String name;
        public final String code;
        public final long categoryId;
        public final double buyPrice;
        public final double sellPrice;
        public final double quantity;
        public final String unit;
        public final double minStock;
        public final boolean isActive;

        public Product(long id, String name, String code, long categoryId, double buyPrice,
                       double sellPrice, double quantity, String unit, double minStock,
                       boolean isActive) {
            this.id = id;
            this.name = name;
            this.code = code;
            this.categoryId = categoryId;
            this.buyPrice = buyPrice;
            this.sellPrice = sellPrice;
            this.quantity = quantity;
            this.unit = unit;
            this.minStock = minStock;
            this.isActive = isActive;
        }
    }

    public static final class Customer {
        public final long id;
        public final String name;
        public final String phone;
        public final String notes;
        public final double debtBalance;
        public final Long reminderDate;

        public Customer(long id, String name, String phone, String notes, double debtBalance,
                        Long reminderDate) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.notes = notes;
            this.debtBalance = debtBalance;
            this.reminderDate = reminderDate;
        }
    }

    public static final class Invoice {
        public final long id;
        public final String number;
        public final long dateTime;
        public final Long customerId;
        public final double subtotal;
        public final double discount;
        public final double total;
        public final String paymentMethod;
        public final String status;

        public Invoice(long id, String number, long dateTime, Long customerId, double subtotal,
                       double discount, double total, String paymentMethod, String status) {
            this.id = id;
            this.number = number;
            this.dateTime = dateTime;
            this.customerId = customerId;
            this.subtotal = subtotal;
            this.discount = discount;
            this.total = total;
            this.paymentMethod = paymentMethod;
            this.status = status;
        }
    }

    public static final class InvoiceItem {
        public final long id;
        public final long invoiceId;
        public final long productId;
        public final String productName;
        public final double quantity;
        public final double unitPrice;
        public final double buyPrice;

        public InvoiceItem(long id, long invoiceId, long productId, String productName,
                           double quantity, double unitPrice, double buyPrice) {
            this.id = id;
            this.invoiceId = invoiceId;
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.buyPrice = buyPrice;
        }
    }

    public static final class Payment {
        public final long id;
        public final Long invoiceId;
        public final Long customerId;
        public final double amount;
        public final String method;
        public final String providerName;
        public final String referenceNo;
        public final long dateTime;
        public final String type;

        public Payment(long id, Long invoiceId, Long customerId, double amount, String method,
                       String providerName, String referenceNo, long dateTime, String type) {
            this.id = id;
            this.invoiceId = invoiceId;
            this.customerId = customerId;
            this.amount = amount;
            this.method = method;
            this.providerName = providerName;
            this.referenceNo = referenceNo;
            this.dateTime = dateTime;
            this.type = type;
        }
    }

    public static final class StockMovement {
        public final long id;
        public final long productId;
        public final double quantityChange;
        public final String reason;
        public final long dateTime;
        public final String note;

        public StockMovement(long id, long productId, double quantityChange, String reason,
                             long dateTime, String note) {
            this.id = id;
            this.productId = productId;
            this.quantityChange = quantityChange;
            this.reason = reason;
            this.dateTime = dateTime;
            this.note = note;
        }
    }
}
