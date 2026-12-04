public class CartItem {

    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (quantity > product.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock available.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    public void displayCartItem() {
        System.out.println("--------------------------------");
        System.out.println("Product ID: " + product.getId());
        System.out.println("Product Name: " + product.getName());
        System.out.println("Quantity: " + quantity);
        System.out.printf("Unit Price: PHP %.2f%n", product.getPrice());
        System.out.printf("Subtotal: PHP %.2f%n", getSubtotal());
        System.out.println("--------------------------------");
    }
}   