// Owner: Rose

// Parent class of Admin and Staff.
abstract class User {

    private String username;
    // >> No getter for the password: it can only be checked, never read
    private String password;
    private String fullName;

    public User(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public String getFullName() {
        return fullName;
    }

    // >> Compares both values; called by login() in SolarStock
    public boolean checkLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    // >> Abstract: every child class must write its own version
    public abstract String getRole();
    public abstract boolean canManageProducts();
}
