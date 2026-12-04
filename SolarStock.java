// Owner: Rose

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * SOLARSTOCK - Solar Panel Distribution and Inventory Management System
 *
 * Compile: javac SolarStock.java
 * Run:     java SolarStock
 *
 * Accounts:  Admin -> admin / admin123
 *            Staff -> staff / staff123
 *
 * This is the USER INTERFACE class: it shows the menu, reads the input and
 * calls the Inventory methods. The inventory rules are inside Inventory.java.
 */
public class SolarStock {

    public static void main(String[] args) {
        // ----- Declare the objects here -----
        // >> Create the objects the whole program shares
        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);
        Inventory inventory = new Inventory();
        FileManager fileManager = new FileManager();
        List<User> users = new ArrayList<>();      // interface type on the left, ArrayList on the right

        // >> Admin and Staff are stored as the parent type User (polymorphism)
        users.add(new Admin("admin", "admin123", "System Administrator"));
        users.add(new Staff("staff", "staff123", "Warehouse Staff"));

        // Load saved files. If there are none (or they are damaged), use the sample data.
        // >> Try the saved CSV files first; fall back to sample data
        boolean dataLoaded = fileManager.loadAll(inventory);
        if (!dataLoaded) {
            loadSampleData(inventory);
        }

        printHeading("SOLARSTOCK DISTRIBUTION SYSTEM");

        // >> login() returns null after 3 wrong attempts
        User currentUser = login(input, users);
        if (currentUser == null) {
            System.out.println("Too many wrong attempts. Goodbye.");
            return;
        }

        // ----- Main menu (do-while and switch) -----
        int choice;
        // >> Main menu loop: repeats until the user chooses 0
        do {
            showMenu(currentUser);
            choice = input.readInt(fieldPrompt("Choose option"), 0, 19);

            try {
                // >> Each menu number is sent to its own handler method
                switch (choice) {
                    case 1:
                        if (canManage(currentUser)) {
                            handleAddProduct(inventory, input);
                        }
                        break;
                    case 2:
                        printHeading("ALL PRODUCTS");
                        TablePrinter.printProducts(inventory.getProducts());
                        break;
                    case 3:
                        handleSearchProduct(inventory, input);
                        break;
                    case 4:
                        if (canManage(currentUser)) {
                            handleUpdateProduct(inventory, input);
                        }
                        break;
                    case 5:
                        if (canManage(currentUser)) {
                            handleDeleteProduct(inventory, input);
                        }
                        break;
                    case 6:
                        handleStockIn(inventory, input);
                        break;
                    case 7:
                        handleStockOut(inventory, input);
                        break;
                    case 8:
                        handleLowStock(inventory);
                        break;
                    case 9:
                        handleSortProducts(inventory, input);
                        break;
                    case 10:
                        handleSummary(inventory);
                        break;
                    case 11:
                        printHeading("TRANSACTION HISTORY");
                        TablePrinter.printTransactions(inventory.getTransactions());
                        break;
                    case 12:
                        handleSupplierMenu(inventory, input, currentUser);
                        break;
                    case 13:
                        handlePointOfSale(inventory, input);
                        break;
                    case 14:
                        handleAdvancedFilter(inventory, input);
                        break;
                    case 15:
                        handleDateAlerts(inventory);
                        break;
                    case 16:
                        handleUndo(inventory, input);
                        break;
                    case 17:
                        handleAnalytics(inventory);
                        break;
                    case 18:
                        handleExport(inventory, input, fileManager);
                        break;
                    case 19:
                        if (fileManager.saveAll(inventory)) {
                            System.out.println(" [SUCCESS] Data saved.");
                        }
                        break;
                    default:
                        break;
                }
            // >> Any rule broken inside Inventory or Product lands here
            } catch (InventoryException error) {
                // Any rule that is broken inside Inventory ends up here
                System.out.println(" [ERROR] " + error.getMessage());
            }

            // Save after every action so no data is lost
            fileManager.saveAll(inventory);
        } while (choice != 0);

        System.out.println("Data saved. Thank you for using SolarStock!");
    }

    // =================================================================
    // MENU AND LOGIN
    // =================================================================
    private static final String BORDER = "================================================================";
    private static final String LINE = "----------------------------------------------------------------";

    private static void showMenu(User currentUser) {
        printHeading("SOLARSTOCK DISTRIBUTION");
        System.out.println(" User: " + currentUser.getFullName() + " | Role: " + currentUser.getRole());
        System.out.println(LINE);
        System.out.printf(" %-31s%s%n", "PRODUCTS & STOCK", "SALES & OTHER TOOLS");
        System.out.println(LINE);
        printMenuRow("[1] Add Product", "[11] Transaction History");
        printMenuRow("[2] View Products", "[12] Supplier Management");
        printMenuRow("[3] Search Product", "[13] Point of Sale");
        printMenuRow("[4] Update Product", "[14] Product Filters");
        printMenuRow("[5] Delete Product", "[15] Expiry/Warranty Alerts");
        printMenuRow("[6] Stock In", "[16] Undo Stock Movement");
        printMenuRow("[7] Stock Out", "[17] Analytics Report");
        printMenuRow("[8] Low-Stock Alerts", "[18] Export Reports");
        printMenuRow("[9] Sort Products", "[19] Save Data");
        printMenuRow("[10] Inventory Summary", "[0] Exit");
        System.out.println(BORDER);
    }

    private static String fieldPrompt(String label) {
        return String.format(" %-27s : ", label);
    }

    private static void printMenuRow(String left, String right) {
        System.out.printf(" %-31s%s%n", left, right);
    }

    private static void printHeading(String title) {
        System.out.println();
        System.out.println(BORDER);
        int padding = Math.max(0, (64 - title.length()) / 2);
        System.out.printf("%" + (padding + title.length()) + "s%n", title);
        System.out.println(BORDER);
    }

    // >> Three attempts; checkLogin() is called on each User
    private static User login(InputHelper input, List<User> users) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            printHeading("LOGIN | Attempt " + attempt + " of 3");
            String username = input.readText(fieldPrompt("Username"));
            String password = input.readText(fieldPrompt("Password"));

            for (User user : users) {
                if (user.checkLogin(username, password)) {
                    System.out.println("Welcome, " + user.getFullName() + "!");
                    return user;
                }
            }
            System.out.println(" [ERROR] Incorrect username or password.");
        }
        return null;
    }

    // >> Asks the User object, so Admin and Staff each answer for themselves
    private static boolean canManage(User user) {
        if (user.canManageProducts()) {
            return true;
        }
        System.out.println(" [ERROR] Access denied. Only Admin users can do this.");
        return false;
    }

    // =================================================================
    // PRODUCT FEATURES
    // =================================================================
    // >> Collect input, build the product with the factory, hand it to Inventory
    private static void handleAddProduct(Inventory inventory, InputHelper input) {
        String[] specificationPrompts = {
            fieldPrompt("Panel wattage (W)"),
            fieldPrompt("Inverter capacity (kW)"),
            fieldPrompt("Battery capacity (Ah)")
        };

        printHeading("ADD PRODUCT");
        System.out.println(" [1] Solar Panel   [2] Inverter   [3] Battery");
        int categoryChoice = input.readInt(fieldPrompt("Choose category"), 1, 3);
        String category = ProductFactory.CATEGORY_NAMES[categoryChoice - 1];

        // Keep asking until the ID is not a duplicate
        String productId;
        while (true) {
            productId = input.readText(fieldPrompt("Product ID")).toUpperCase();
            if (inventory.findProductById(productId) == null) {
                break;
            }
            System.out.println(" [ERROR] That product ID already exists. Try another ID.");
        }

        String name = input.readText(fieldPrompt("Product name"));
        double unitPrice = input.readDouble(fieldPrompt("Unit price (PHP)"), 0.01, 100000000);
        int quantity = input.readInt(fieldPrompt("Initial quantity"), 0, 1000000);
        int reorderLevel = input.readInt(fieldPrompt("Reorder level"), 0, 1000000);
        String supplierId = askSupplierId(inventory, input);
        System.out.println(" Dates: YYYY-MM-DD (expiry may be left blank).");
        LocalDate warrantyEndDate = input.readDate(fieldPrompt("Warranty date"));
        LocalDate expiryDate = input.readOptionalDate(fieldPrompt("Expiry date"));

        // Keep asking for the specification until the product can be created
        String specification = input.readText(specificationPrompts[categoryChoice - 1]);
        Product product;
        while (true) {
            try {
                product = ProductFactory.createProduct(category, productId, name, unitPrice,
                        quantity, reorderLevel, supplierId, warrantyEndDate, expiryDate, specification);
                break;
            } catch (InventoryException error) {
                System.out.println(error.getMessage() + " Try again.");
                specification = input.readText(specificationPrompts[categoryChoice - 1]);
            }
        }

        inventory.addProduct(product);
        System.out.println(" [SUCCESS] Product added successfully.");
    }

    private static String askSupplierId(Inventory inventory, InputHelper input) {
        while (true) {
            System.out.println(" Type NONE if there is no supplier.");
            String supplierId = input.readText(fieldPrompt("Supplier ID")).toUpperCase();
            if (supplierId.equals("NONE")) {
                return "";
            }
            if (inventory.findSupplierById(supplierId) != null) {
                return supplierId;
            }
            System.out.println("Supplier not found. Add it in Supplier Management first, or type NONE.");
        }
    }

    private static void handleSearchProduct(Inventory inventory, InputHelper input) {
        printHeading("SEARCH PRODUCT");
        printMenuRow("[1] Search by ID", "[2] Search by name");
        System.out.println(" Name search accepts partial names.");
        int choice = input.readInt(fieldPrompt("Choose option"), 1, 2);

        List<Product> results = new ArrayList<>();
        if (choice == 1) {
            Product product = inventory.findProductById(input.readText(fieldPrompt("Enter product ID")));
            if (product != null) {
                results.add(product);
            }
        } else {
            results = inventory.searchByName(input.readText(fieldPrompt("Enter name or part of the name")));
        }

        if (results.isEmpty()) {
            System.out.println("No product found.");
        } else {
            TablePrinter.printProducts(results);
        }
    }

    private static void handleUpdateProduct(Inventory inventory, InputHelper input) {
        printHeading("UPDATE PRODUCT");
        Product product = inventory.findProductById(input.readText(fieldPrompt("Enter product ID to update")));
        if (product == null) {
            System.out.println(" [ERROR] Product not found.");
            return;
        }

        System.out.println("Current record:");
        showOneProduct(product);

        String newName = input.readText(fieldPrompt("New name"));
        double newPrice = input.readDouble(fieldPrompt("New price"), 0.01, 100000000);
        int newReorderLevel = input.readInt(fieldPrompt("New reorder level"), 0, 1000000);
        System.out.println(" Enter the new specification as a number.");
        String prompt = fieldPrompt(product.getCategory() + " specification");
        String newSpecification = input.readText(prompt);

        // Keep asking until the specification is accepted
        while (true) {
            try {
                inventory.updateProduct(product.getProductId(), newName, newPrice,
                        newReorderLevel, newSpecification);
                break;
            } catch (InventoryException error) {
                System.out.println(error.getMessage() + " Try again.");
                newSpecification = input.readText(prompt);
            }
        }

        System.out.println("Product updated:");
        showOneProduct(product);
    }

    private static void showOneProduct(Product product) {
        List<Product> single = new ArrayList<>();
        single.add(product);
        TablePrinter.printProducts(single);
    }

    private static void handleDeleteProduct(Inventory inventory, InputHelper input) {
        printHeading("DELETE PRODUCT");
        Product product = inventory.findProductById(input.readText(fieldPrompt("Enter product ID to delete")));
        if (product == null) {
            System.out.println(" [ERROR] Product not found.");
            return;
        }
        showOneProduct(product);
        if (input.readYesNo(fieldPrompt("Delete this product? (Y/N)"))) {
            inventory.deleteProduct(product.getProductId());
            System.out.println(" [SUCCESS] Product deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // =================================================================
    // STOCK MOVEMENTS
    // =================================================================
    private static void handleStockIn(Inventory inventory, InputHelper input) {
        printHeading("STOCK IN");
        Product product = inventory.findProductById(input.readText(fieldPrompt("Product ID")));
        if (product == null) {
            System.out.println(" [ERROR] Product not found.");
            return;
        }
        int amount = input.readInt(fieldPrompt("Quantity to receive"), 1, 1000000);
        Product updated = inventory.stockIn(product.getProductId(), amount);
        System.out.println(" [SUCCESS] Stock received. New quantity: " + updated.getQuantity());
    }

    // >> Retries until the amount is accepted; removeStock() throws if stock is not enough
    private static void handleStockOut(Inventory inventory, InputHelper input) {
        printHeading("STOCK OUT");
        Product product = inventory.findProductById(input.readText(fieldPrompt("Product ID")));
        if (product == null) {
            System.out.println(" [ERROR] Product not found.");
            return;
        }
        System.out.println(fieldPrompt("Available quantity") + product.getQuantity());

        // Keep asking until the amount is accepted (0 cancels)
        while (true) {
            int amount = input.readInt(fieldPrompt("Quantity to issue (0 to cancel)"), 0, 1000000);
            if (amount == 0) {
                System.out.println("Stock out cancelled.");
                return;
            }
            try {
                Product updated = inventory.stockOut(product.getProductId(), amount);
                System.out.println(" [SUCCESS] Stock issued. Remaining quantity: " + updated.getQuantity());
                if (updated.isLowStock()) {
                    System.out.println(" [WARNING] Low stock: " + updated.getName()
                            + " is at or below its reorder level (" + updated.getReorderLevel() + ").");
                }
                return;
            } catch (InventoryException error) {
                System.out.println(error.getMessage() + " Try again.");
            }
        }
    }

    private static void handleLowStock(Inventory inventory) {
        printHeading("LOW-STOCK PRODUCTS");
        List<Product> lowStockList = inventory.getLowStockProducts();
        if (lowStockList.isEmpty()) {
            System.out.println("No low-stock products.");
        } else {
            TablePrinter.printProducts(lowStockList);
        }
    }

    private static void handleSortProducts(Inventory inventory, InputHelper input) {
        printHeading("SORT PRODUCTS");
        System.out.println(" [1] Name          [2] Price      [3] Quantity");
        int field = input.readInt(fieldPrompt("Choose option"), 1, 3);
        System.out.println(" [1] Ascending     [2] Descending");
        int direction = input.readInt(fieldPrompt("Choose direction"), 1, 2);
        TablePrinter.printProducts(inventory.getSortedProducts(field, direction == 1));
    }

    // =================================================================
    // REPORTS
    // =================================================================
    private static void handleSummary(Inventory inventory) {
        printHeading("INVENTORY SUMMARY REPORT");
        System.out.println("Total products : " + inventory.getProductCount());
        System.out.println("Total units    : " + inventory.getTotalUnits());
        System.out.printf("Total value    : PHP %,.2f%n", inventory.getTotalValue());

        printHeading("COUNT AND VALUE PER CATEGORY");
        TablePrinter.printCategorySummary(inventory.getCategorySummaryTable());

        handleLowStock(inventory);
    }

    private static void handleAdvancedFilter(Inventory inventory, InputHelper input) {
        printHeading("ADVANCED PRODUCT FILTER");
        System.out.println(" [0] All           [1] Solar Panel");
        System.out.println(" [2] Inverter      [3] Battery");
        int categoryChoice = input.readInt(fieldPrompt("Choose category"), 0, 3);
        String categoryName = "";
        if (categoryChoice > 0) {
            categoryName = ProductFactory.CATEGORY_NAMES[categoryChoice - 1];
        }
        double minPrice = input.readDouble(fieldPrompt("Minimum price"), 0, 100000000);
        double maxPrice = input.readDouble(fieldPrompt("Maximum price"), minPrice, 100000000);
        System.out.println(" [0] All           [1] Low stock   [2] In stock");
        int stockStatus = input.readInt(fieldPrompt("Choose status"), 0, 2);

        List<Product> results = inventory.filterProducts(categoryName, minPrice, maxPrice, stockStatus);
        if (results.isEmpty()) {
            System.out.println("No products match those filters.");
        } else {
            TablePrinter.printProducts(results);
        }
    }

    private static void handleDateAlerts(Inventory inventory) {
        int daysAhead = 30;
        printHeading("EXPIRY / WARRANTY ALERTS - " + daysAhead + " DAYS");
        List<Product> alerts = inventory.getProductsWithDateAlerts(daysAhead);
        if (alerts.isEmpty()) {
            System.out.println("No expired, expiring, or out-of-warranty products.");
        } else {
            TablePrinter.printDateAlerts(alerts, daysAhead);
        }
    }

    private static void handleUndo(Inventory inventory, InputHelper input) {
        printHeading("UNDO STOCK MOVEMENT");
        StockTransaction last = inventory.getLastUndoableTransaction();
        if (last == null) {
            System.out.println("There is no stock movement to undo.");
            return;
        }
        System.out.println("Last stock movement: #" + last.getSequenceNumber() + " " + last.getType()
                + " | Product: " + last.getProductId() + " | Qty: " + last.getQuantity());
        if (input.readYesNo(fieldPrompt("Reverse this movement? (Y/N)"))) {
            inventory.undoLastStockMovement();
            System.out.println(" [SUCCESS] Stock movement reversed and recorded in the history.");
        } else {
            System.out.println("Undo cancelled.");
        }
    }

    private static void handleAnalytics(Inventory inventory) {
        printHeading("ANALYTICS REPORT");

        printHeading("TOP 5 BEST-SELLING PRODUCTS (POS sales)");
        TablePrinter.printRanking(inventory.getTopProducts("SALE", 5));

        printHeading("TOP 5 MOST-ISSUED PRODUCTS (stock out)");
        TablePrinter.printRanking(inventory.getTopProducts("STOCK_OUT", 5));

        printHeading("TOP 5 MOST VALUABLE PRODUCTS IN STOCK");
        TablePrinter.printValueAndRisk(inventory.getMostValuableProducts(5));

        printHeading("SLOW MOVERS (no POS sale recorded)");
        List<Product> slowMovers = inventory.getSlowMovers();
        if (slowMovers.isEmpty()) {
            System.out.println("No slow movers.");
        } else {
            TablePrinter.printProducts(slowMovers);
        }

        printHeading("STORAGE RISK SCORES (each product type calculates its own)");
        TablePrinter.printValueAndRisk(inventory.getProducts());
    }

    // =================================================================
    // SUPPLIERS
    // =================================================================
    // >> A sub-menu with its own do-while loop
    private static void handleSupplierMenu(Inventory inventory, InputHelper input, User currentUser) {
        int choice;
        do {
            printHeading("SUPPLIER MANAGEMENT");
            printMenuRow("[1] Add Supplier (Admin)", "[4] Products by Supplier");
            printMenuRow("[2] View Suppliers", "[5] Restock List");
            printMenuRow("[3] Search Supplier", "[0] Back");
            System.out.println(LINE);
            choice = input.readInt(fieldPrompt("Choose option"), 0, 5);

            try {
                switch (choice) {
                    case 1:
                        if (canManage(currentUser)) {
                            String supplierId = input.readText(fieldPrompt("Supplier ID"));
                            String name = input.readText(fieldPrompt("Supplier name"));
                            String contact = input.readText(fieldPrompt("Contact (number or email)"));
                            inventory.addSupplier(new Supplier(supplierId, name, contact));
                            System.out.println(" [SUCCESS] Supplier added.");
                        }
                        break;
                    case 2:
                        TablePrinter.printSuppliers(inventory.getSuppliers());
                        break;
                    case 3:
                        TablePrinter.printSuppliers(
                                inventory.searchSuppliers(input.readText(fieldPrompt("Supplier ID or name"))));
                        break;
                    case 4:
                        String searchId = input.readText(fieldPrompt("Supplier ID"));
                        TablePrinter.printProducts(inventory.getProductsBySupplier(searchId));
                        break;
                    case 5:
                        String restockId = input.readText(fieldPrompt("Supplier ID"));
                        System.out.println("RESTOCK LIST FOR " + restockId.toUpperCase());
                        List<Product> restockList = inventory.getRestockList(restockId);
                        if (restockList.isEmpty()) {
                            System.out.println("No products need restocking.");
                        } else {
                            TablePrinter.printProducts(restockList);
                        }
                        break;
                    default:
                        break;
                }
            } catch (InventoryException error) {
                System.out.println(" [ERROR] " + error.getMessage());
            }
        } while (choice != 0);
    }

    // =================================================================
    // POINT OF SALE
    // =================================================================
    // >> Build a cart (List<CartItem>), apply discounts, then Inventory.processSale() updates stock
    private static void handlePointOfSale(Inventory inventory, InputHelper input) {
        List<CartItem> cart = new ArrayList<>();
        printHeading("POINT OF SALE");

        while (true) {
            System.out.println(" Type DONE to checkout.");
            String productId = input.readText(fieldPrompt("Product ID"));
            if (productId.equalsIgnoreCase("DONE")) {
                break;
            }
            Product product = inventory.findProductById(productId);
            if (product == null) {
                System.out.println(" [ERROR] Product not found.");
                continue;
            }
            int quantity = input.readInt(fieldPrompt("Quantity"), 1, 100000);
            try {
                inventory.checkCartQuantity(cart, product, quantity);
                cart.add(new CartItem(product, quantity));
                System.out.println(" [SUCCESS] Added to cart.");
            } catch (InventoryException error) {
                System.out.println(error.getMessage());
            }
        }

        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        boolean loyaltyMember = input.readYesNo(fieldPrompt("Loyalty member? (Y/N)"));
        double subtotal = inventory.calculateSubtotal(cart);
        // >> Discount rules live in Inventory, not in the menu class
        double discountPercent = inventory.calculateDiscountPercent(cart, loyaltyMember);
        double discount = inventory.calculateDiscountAmount(subtotal, discountPercent);
        double total = subtotal - discount;

        printHeading("RECEIPT");
        TablePrinter.printReceipt(cart);
        System.out.println(LINE);
        System.out.printf(" Subtotal : PHP %,.2f%n", subtotal);
        System.out.printf(" Discount : PHP %,.2f (%.0f%%)%n", discount, discountPercent);
        System.out.printf(" TOTAL    : PHP %,.2f%n", total);

        double cash = input.readDouble(fieldPrompt("Cash received"), total, 1000000000);
        System.out.printf(" CHANGE   : PHP %,.2f%n", cash - total);

        inventory.processSale(cart);
        for (CartItem item : cart) {
            if (item.getProduct().isLowStock()) {
                System.out.println(" [WARNING] Low stock: " + item.getProduct().getName());
            }
        }
        System.out.println(" [SUCCESS] Sale completed. Inventory updated.");
    }

    // =================================================================
    // EXPORT
    // =================================================================
    private static void handleExport(Inventory inventory, InputHelper input, FileManager fileManager) {
        printHeading("EXPORT REPORTS");
        printMenuRow("[1] Inventory (CSV)", "[2] Transactions (CSV)");
        printMenuRow("[3] Summary (TXT)", "[0] Cancel");
        System.out.println(LINE);
        int choice = input.readInt(fieldPrompt("Choose report"), 0, 3);
        if (choice == 0) {
            System.out.println("Export cancelled.");
            return;
        }

        String extension = ".csv";
        if (choice == 3) {
            extension = ".txt";
        }
        String fileName = askExportFileName(input, fileManager, extension);

        try {
            if (choice == 1) {
                fileManager.exportInventoryCsv(fileName, inventory);
            } else if (choice == 2) {
                fileManager.exportTransactionsCsv(fileName, inventory);
            } else {
                fileManager.exportSummaryTxt(fileName, inventory);
            }
            System.out.println(" [SUCCESS] Export completed!");
            System.out.println("Saved to: " + fileManager.getFullPath(fileName));
        } catch (IOException error) {
            System.out.println("Could not export the report: " + error.getMessage());
        }
    }

    // >> Validates the file name and asks before overwriting
    private static String askExportFileName(InputHelper input, FileManager fileManager, String extension) {
        while (true) {
            String name = input.readText(fieldPrompt("File name (without extension)"));

            if (name.matches(".*[\\\\/:*?\"<>|].*")) {
                System.out.println("Invalid file name. Do not use slashes or the characters : * ? \" < > |");
                continue;
            }
            if (name.toLowerCase().endsWith(extension)) {
                name = name.substring(0, name.length() - extension.length()).trim();
            }
            if (name.isEmpty() || name.equals(".") || name.equals("..")) {
                System.out.println("Please enter a valid file name.");
                continue;
            }

            String fileName = name + extension;
            if (fileManager.fileExists(fileName)) {
                System.out.println(" That file already exists.");
                if (!input.readYesNo(fieldPrompt("Overwrite? (Y/N)"))) {
                    continue;
                }
            }
            return fileName;
        }
    }

    // =================================================================
    // SAMPLE DATA (uses a 2D array)
    // =================================================================
    // >> Demo data in a 2D array; dates are relative to today so alerts always show
    private static void loadSampleData(Inventory inventory) {
        inventory.addSupplier(new Supplier("SUP001", "SunPower Trading", "0917-111-2222"));
        inventory.addSupplier(new Supplier("SUP002", "Green Energy Supply", "sales@greenenergy.example"));

        // Each row is one product:
        // category, id, name, price, quantity, reorder level, supplier, specification,
        // warranty ends in (days from today), expires in (days from today, blank = none)
        String[][] sampleData = {
            {"Solar Panel", "SP001",  "Jinko Monocrystalline 550W", "8500",  "100", "20", "SUP001", "550", "1825", ""},
            {"Solar Panel", "SP002",  "Longi Solar Panel 450W",     "7200",  "80",  "15", "SUP001", "450", "20",   ""},
            {"Solar Panel", "SP003",  "Canadian Solar 600W",        "9500",  "50",  "10", "SUP002", "600", "1825", ""},
            {"Inverter",    "INV001", "Hybrid Inverter 5kW",        "35000", "25",  "5",  "SUP002", "5",   "1825", ""},
            {"Inverter",    "INV002", "Grid-Tie Inverter 3kW",      "22000", "15",  "5",  "SUP001", "3",   "-5",   ""},
            {"Inverter",    "INV003", "Hybrid Inverter 10kW",       "65000", "3",   "3",  "SUP002", "10",  "1825", ""},
            {"Battery",     "BAT001", "Lithium Battery 10kWh",      "85000", "15",  "5",  "SUP002", "200", "1825", "2920"},
            {"Battery",     "BAT002", "Gel Battery 200Ah",          "18000", "30",  "8",  "SUP001", "200", "1825", "15"}
        };

        for (int row = 0; row < sampleData.length; row++) {
            LocalDate warrantyEndDate = LocalDate.now().plusDays(Integer.parseInt(sampleData[row][8]));
            LocalDate expiryDate = null;
            if (!sampleData[row][9].isEmpty()) {
                expiryDate = LocalDate.now().plusDays(Integer.parseInt(sampleData[row][9]));
            }
            Product product = ProductFactory.createProduct(
                    sampleData[row][0], sampleData[row][1], sampleData[row][2],
                    Double.parseDouble(sampleData[row][3]), Integer.parseInt(sampleData[row][4]),
                    Integer.parseInt(sampleData[row][5]), sampleData[row][6],
                    warrantyEndDate, expiryDate, sampleData[row][7]);
            inventory.addProduct(product);
        }
    }
}
