// Owner: Jomar

import java.time.LocalDate;

// Creates the correct kind of Product from a category name.
// It is used by the menu, by the file loader and by the sample data.
class ProductFactory {

    // >> The menu uses this to turn choice 1-3 into a category name
    public static final String[] CATEGORY_NAMES = {"Solar Panel", "Inverter", "Battery"};

    // >> Returns the parent type Product, but the object is a SolarPanel, Inverter or Battery
    public static Product createProduct(String category, String productId, String name,
                                        double unitPrice, int quantity, int reorderLevel,
                                        String supplierId, LocalDate warrantyEndDate,
                                        LocalDate expiryDate, String specification) {
        try {
            if (category.equals("Solar Panel")) {
                return new SolarPanel(productId, name, unitPrice, quantity, reorderLevel,
                        supplierId, warrantyEndDate, expiryDate,
                        Integer.parseInt(specification.trim()));
            } else if (category.equals("Inverter")) {
                return new Inverter(productId, name, unitPrice, quantity, reorderLevel,
                        supplierId, warrantyEndDate, expiryDate,
                        Double.parseDouble(specification.trim()));
            } else if (category.equals("Battery")) {
                return new Battery(productId, name, unitPrice, quantity, reorderLevel,
                        supplierId, warrantyEndDate, expiryDate,
                        Integer.parseInt(specification.trim()));
            }
        // >> Text that is not a number becomes a friendly error
        } catch (NumberFormatException error) {
            throw new InventoryException("The specification must be a number.");
        }
        throw new InventoryException("Unknown category: " + category);
    }
}
