import java.util.*;

record Question(String prompt, String[] options, int correct) {}

public class QuizEngine {
    private final List<Question> questions;
    QuizEngine(List<Question> questions) { this.questions = questions; }

    int grade(int[] answers) {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            boolean right = i < answers.length && answers[i] == q.correct();
            if (right) score++;
            System.out.printf("Q%d: %s -> %s%n", i + 1, q.prompt(),
                right ? "correct" : "wrong (answer: " + q.options()[q.correct()] + ")");
        }
        return score;
    }

    public static void main(String[] args) {
        List<Question> qs = List.of(
            new Question("Which keyword creates a subclass?",
                new String[]{"implements", "extends", "inherits"}, 1),
            new Question("What does JVM stand for?",
                new String[]{"Java Virtual Machine", "Java Verified Module", "Just Valid Memory"}, 0),
            new Question("Which collection forbids duplicates?",
                new String[]{"List", "Set", "Map"}, 1)
        );

        QuizEngine engine = new QuizEngine(qs);
        int[] submitted = {1, 0, 2};                 // a scripted attempt
        int score = engine.grade(submitted);
        System.out.printf("Score: %d / %d%n", score, qs.size());
    }
}
