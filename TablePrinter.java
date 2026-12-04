import java.util.List;

public class TablePrinter {
    public static void printProductTable(List<ProductFactory> products) {
        if (products == null || products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("%-10s %-20s %-15s %-15s %-12s %-10s%n",
                "ID", "PRODUCT NAME", "CATEGORY", "PRICE", "QUANTITY", "REORDER");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (ProductFactory product : products) {
            if (product == null) continue;
            System.out.printf("%-10s %-20s %-15s PHP %-11.2f %-12d %-10d%n",
                    product.getId(), product.getName(), product.getCategory(),
                    product.getName(), product.getQuantity(), product.getReorderLevel());
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
    }

    public static void printTransactionHeader() {
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-8s %-12s %-15s %-10s %-20s%n",
                "TRANS ID", "PRODUCT ID", "TYPE", "QUANTITY", "DATE");
        System.out.println("--------------------------------------------------------------------------------");
    }

    public static void printCartHeader() {
        System.out.println("------------------------------------------------");
        System.out.printf("%-20s %-10s %-15s%n", "PRODUCT", "QUANTITY", "SUBTOTAL");
        System.out.println("------------------------------------------------");
    }
}
