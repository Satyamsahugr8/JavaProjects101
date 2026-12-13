/** One subject on the syllabus. Credits decide how much it pulls on a GPA. */
public record Course(int id, String code, String title, int credits) {
    @Override
    public String toString() {
        return code + " - " + title + " (" + credits + " cr)";
    }
}
