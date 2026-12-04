import java.util.ArrayList;
import java.util.Comparator;

public class Inventory {
    private final ArrayList<Product> products;
    private final ArrayList<StockTransaction> transactions;
    private int nextTransactionId;

    public Inventory() {
        products = new ArrayList<>();
        transactions = new ArrayList<>();
        nextTransactionId = 1;
    }

    public ArrayList<Product> getProducts() { return new ArrayList<>(products); }
    public ArrayList<StockTransaction> getTransactions() { return new ArrayList<>(transactions); }

    public boolean addProduct(Product product) {
        if (product == null) {
            System.out.println("Invalid product.");
            return false;
        }
        if (searchProductById(product.getId()) != null) {
            System.out.println("Product ID already exists.");
            return false;
        }
        products.add(product);
        recordTransaction(product.getId(), "ADD", product.getQuantity());
        System.out.println("Product added successfully.");
        return true;
    }

    public Product searchProductById(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        String targetId = id.trim();
        for (Product product : products) {
            if (product != null && product.getId().equalsIgnoreCase(targetId)) return product;
        }
        return null;
    }

    public Product recursiveSearch(String id, int index) {
        if (id == null || id.trim().isEmpty() || index < 0 || index >= products.size()) return null;
        Product current = products.get(index);
        if (current != null && current.getId().equalsIgnoreCase(id.trim())) return current;
        return recursiveSearch(id, index + 1);
    }

    public void displayProducts() { TablePrinter.printProductTable(products); }

    public boolean stockIn(String id, int quantity) {
        Product product = searchProductById(id);
        if (product == null || quantity <= 0) {
            System.out.println("Invalid product or quantity.");
            return false;
        }
        try {
            product.setQuantity(Math.addExact(product.getQuantity(), quantity));
        } catch (ArithmeticException ex) {
            System.out.println("Stock quantity is too large.");
            return false;
        }
        recordTransaction(product.getId(), "STOCK IN", quantity);
        System.out.println("Stock-in successful.");
        return true;
    }

    public boolean stockOut(String id, int quantity) {
        Product product = searchProductById(id);
        if (product == null || quantity <= 0) {
            System.out.println("Invalid product or quantity.");
            return false;
        }
        if (quantity > product.getQuantity()) {
            System.out.println("Insufficient stock.");
            return false;
        }
        product.setQuantity(product.getQuantity() - quantity);
        recordTransaction(product.getId(), "STOCK OUT", quantity);
        System.out.println("Stock-out successful.");
        System.out.printf("Subtotal: PHP %.2f%n", product.getPrice() * quantity);
        if (product.getQuantity() <= product.getReorderLevel())
            System.out.println("WARNING: Product has reached low-stock level!");
        return true;
    }

    public boolean deleteProduct(String id) {
        Product product = searchProductById(id);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        products.remove(product);
        recordTransaction(product.getId(), "DELETE", product.getQuantity());
        System.out.println("Product deleted successfully.");
        return true;
    }

    public void sortByName() {
        products.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
    }
    public void sortByPrice() { products.sort(Comparator.comparingDouble(Product::getPrice)); }
    public void sortByQuantity() { products.sort(Comparator.comparingInt(Product::getQuantity)); }

    public void displayLowStock() {
        boolean found = false;
        System.out.println("\n===== LOW STOCK PRODUCTS =====");
        for (Product product : products) {
            if (product.getQuantity() <= product.getReorderLevel()) {
                System.out.println(product.getName() + " | Current stock: " + product.getQuantity()
                        + " | Reorder level: " + product.getReorderLevel());
                found = true;
            }
        }
        if (!found) System.out.println("No low-stock products.");
    }

    private void recordTransaction(String productId, String type, int quantity) {
        transactions.add(new StockTransaction(nextTransactionId++, productId, type, quantity));
    }

    public void displayTransactionHistory() {
        if (transactions.isEmpty()) {
            System.out.println("No transaction history.");
            return;
        }
        TablePrinter.printTransactionHeader();
        for (StockTransaction transaction : transactions) transaction.displayTransaction();
    }

    public void displaySummaryReport() {
        int totalProducts = products.size();
        long totalQuantity = 0;
        double totalValue = 0;
        for (Product product : products) {
            totalQuantity += product.getQuantity();
            totalValue += product.getPrice() * product.getQuantity();
        }
        System.out.println("\n===== INVENTORY SUMMARY =====");
        System.out.println("Total product types: " + totalProducts);
        System.out.println("Total units: " + totalQuantity);
        System.out.printf("Total inventory value: PHP %.2f%n", totalValue);
        displayLowStock();
    }
}