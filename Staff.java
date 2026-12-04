// Owner: Rose

class Staff extends User {

    public Staff(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    @Override
    public String getRole() {
        return "STAFF";
    }

    @Override
    public boolean canManageProducts() {
        // >> Staff cannot add, update or delete products
        return false;
    }
}
