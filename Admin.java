// Owner: Rose

class Admin extends User {

    public Admin(String username, String password, String fullName) {
        super(username, password, fullName);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public boolean canManageProducts() {
        // >> Admin can add, update and delete products
        return true;
    }
}
