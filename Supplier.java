public class Supplier {
    private final String supplierId;
    private String supplierName;
    private String contactNumber;
    private String address;

    public Supplier(String supplierId, String supplierName, String contactNumber, String address) {
        if (supplierId == null || supplierId.trim().isEmpty()) throw new IllegalArgumentException("Supplier ID is required.");
        if (supplierName == null || supplierName.trim().isEmpty()) throw new IllegalArgumentException("Supplier name is required.");
        this.supplierId = supplierId.trim();
        this.supplierName = supplierName.trim();
        this.contactNumber = contactNumber == null ? "" : contactNumber.trim();
        this.address = address == null ? "" : address.trim();
    }

    public String getSupplierId() { return supplierId; }
    public String getSupplierName() { return supplierName; }
    public String getContactNumber() { return contactNumber; }
    public String getAddress() { return address; }

    public void setSupplierName(String supplierName) {
        if (supplierName != null && !supplierName.trim().isEmpty()) this.supplierName = supplierName.trim();
    }
    public void setContactNumber(String contactNumber) {
        if (contactNumber != null && !contactNumber.trim().isEmpty()) this.contactNumber = contactNumber.trim();
    }
    public void setAddress(String address) {
        if (address != null && !address.trim().isEmpty()) this.address = address.trim();
    }
    public void displaySupplier() {
        System.out.println("Supplier ID: " + supplierId);
        System.out.println("Name: " + supplierName);
        System.out.println("Contact: " + contactNumber);
        System.out.println("Address: " + address);
    }
}
