package smartquiztutor;

public class TestDM3 {
    public static void main(String[] args) {
        DataManager dm = new DataManager();
        dm.loadAll();

        try {
            if (dm.findUser("S001") == null) {
                dm.addUser(new Student("S001", "Ali"), "1234");
            }
            dm.addAttempt(new QuizAttempt("S001", 8, 10, DataManager.today(), "Q3,Q7"));
            Student s = (Student) dm.findUser("S001");
            System.out.println("Quizzes taken: " + s.getQuizzesTaken());
            System.out.println("Average: " + s.getAverageScore());
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // Invalid attempts: each should be caught
        try {
            dm.addAttempt(new QuizAttempt("S999", 5, 10, "2026-12-05", ""));
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            dm.addAttempt(new QuizAttempt("S001", 15, 10, "2026-12-05", ""));
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        dm.logAI("Test explanation from AI.");
        dm.saveAll();

        try {
            System.out.println(dm.generateReport());
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}