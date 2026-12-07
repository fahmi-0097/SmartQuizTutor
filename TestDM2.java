
package smartquiztutor;

public class TestDM2 {
    public static void main(String[] args) {
        DataManager dm = new DataManager();
        dm.loadQuestions();
        System.out.println("Questions loaded: " + dm.getQuestionCount());

        // Add a valid question
        try {
            dm.addQuestion(new TrueFalseQuestion("The sun is a star.", "True", "The sun is a star."));
            System.out.println("Added question");
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // Invalid inputs: each one should be caught
        try {
            dm.addQuestion(new TrueFalseQuestion("", "True", ""));
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            dm.addQuestion(new TrueFalseQuestion("Is 2 > 1?", "Maybe", ""));
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            dm.addQuestion(new MCQQuestion("Test | question", "a", "b", "c", "d", "A", ""));
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // Search and delete
        int found = dm.searchQuestion("capital");
        System.out.println("Search 'capital' found at index: " + found);
        try {
            dm.deleteQuestion(found);
            System.out.println("Deleted. Now: " + dm.getQuestionCount());
        } catch (InvalidInputException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        dm.saveQuestions();
    }
}