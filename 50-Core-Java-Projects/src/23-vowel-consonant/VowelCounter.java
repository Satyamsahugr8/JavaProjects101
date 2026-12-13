public class VowelCounter {
    public static void main(String[] args) {
        String text = "ByteMart Digital 2026!";
        int vowels = 0, consonants = 0, digits = 0, spaces = 0;

        for (char c : text.toLowerCase().toCharArray()) {
            if ("aeiou".indexOf(c) >= 0) vowels++;
            else if (Character.isLetter(c)) consonants++;
            else if (Character.isDigit(c)) digits++;
            else if (c == ' ') spaces++;
        }

        System.out.println("Text       : " + text);
        System.out.println("Vowels     : " + vowels);
        System.out.println("Consonants : " + consonants);
        System.out.println("Digits     : " + digits);
        System.out.println("Spaces     : " + spaces);
    }
}
