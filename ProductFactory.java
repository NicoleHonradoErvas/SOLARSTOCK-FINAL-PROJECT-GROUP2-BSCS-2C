/** Creates the appropriate Product subclass based on its category. */
public class ProductFactory {
    public static Product createProduct(String category, String id, String name,
            double price, int quantity, int reorderLevel,
            Supplier supplier, String details) {

        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("Category is required.");
        if (details == null || details.trim().isEmpty())
            throw new IllegalArgumentException("Product details are required.");

        String normalizedCategory = category.trim().toLowerCase();
        String cleanDetails = details.trim();

        switch (normalizedCategory) {
            case "electronics":
                int warrantyMonths;
                try {
                    warrantyMonths = Integer.parseInt(cleanDetails);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Electronics details must be warranty months (whole number).", ex);
                }
                if (warrantyMonths < 0)
                    throw new IllegalArgumentException("Warranty months cannot be negative.");
                return new Electronics(id, name, price, quantity, reorderLevel, supplier, warrantyMonths);

            case "grocery":
                return new Grocery(id, name, price, quantity, reorderLevel, supplier, cleanDetails);

            case "clothing":
                return new Clothing(id, name, price, quantity, reorderLevel, supplier, cleanDetails);

            default:
                throw new IllegalArgumentException("Unsupported product category: " + category);
        }
    }

    public Object getId() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getId'");
    }

    public Object getId() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getId'");
    }

    public Object getName() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getName'");
    }

    public Object getCategory() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCategory'");
    }

    public Object getQuantity() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getQuantity'");
    }

    public Object getReorderLevel() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getReorderLevel'");
    }
}

class Electronics extends Product {
    private final int warrantyMonths;

    public Electronics(String id, String name, double price, int quantity,
            int reorderLevel, Supplier supplier, int warrantyMonths) {
        super(id, name, price, quantity, reorderLevel, supplier);
        if (warrantyMonths < 0) throw new IllegalArgumentException("Warranty months cannot be negative.");
        this.warrantyMonths = warrantyMonths;
    }

    public int getWarrantyMonths() { return warrantyMonths; }
    @Override public String getCategory() { return "Electronics"; }
}

class Grocery extends Product {
    private final String details;

    public Grocery(String id, String name, double price, int quantity,
            int reorderLevel, Supplier supplier, String details) {
        super(id, name, price, quantity, reorderLevel, supplier);
        this.details = requireDetails(details);
    }

    public String getDetails() { return details; }
    @Override public String getCategory() { return "Grocery"; }

    private static String requireDetails(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("Grocery details are required.");
        return value.trim();
    }
}

class Clothing extends Product {
    private final String details;

    public Clothing(String id, String name, double price, int quantity,
            int reorderLevel, Supplier supplier, String details) {
        super(id, name, price, quantity, reorderLevel, supplier);
        if (details == null || details.trim().isEmpty()) throw new IllegalArgumentException("Clothing details are required.");
        this.details = details.trim();
    }

    public String getDetails() { return details; }
    @Override public String getCategory() { return "Clothing"; }
}
