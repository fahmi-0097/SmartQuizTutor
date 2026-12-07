package smartquiztutor;

public class TestDM {
    public static void main(String[] args) {
        DataManager dm = new DataManager();
        dm.loadUsers();
        System.out.println("Users loaded: " + dm.getUserCount());

        try {
            dm.addUser(new Student("S001", "Ali"), "1234");
            System.out.println("Added Ali");
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        dm.saveUsers();

        try {
            User u = dm.login("S001", "1234");
            System.out.println("Login OK: " + u.getName() + " - " + u.getDashboardTitle());
            dm.login("S001", "wrong");
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}