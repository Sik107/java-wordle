import java.io.*;
import java.util.*;

public class Main {
    enum LetterState {
        CORRECT,
        PRESENT,
        ABSENT
    }

    public static void main(String[] args) {
        List<String> words = loadWords("words.txt");
        if (words.isEmpty()) {
            System.out.println("Список слов пуст или файл не найден!");
            return;
        }

        Random rand = new Random();
        String target = words.get(rand.nextInt(words.size())).toUpperCase();

        Scanner scanner = new Scanner(System.in);
        int maxAttempts = 5;
        char[][] guesses = new char[maxAttempts][5];
        LetterState[][] states = new LetterState[maxAttempts][5];

        System.out.println("Игра Wordle! Угадайте слово из 5 букв.");

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            System.out.print("Попытка " + (attempt + 1) + ": ");
            String guess = scanner.nextLine().trim().toUpperCase();
            while (guess.length() != 5) {
                System.out.print("Введите слово из 5 букв: ");
                guess = scanner.nextLine().trim().toUpperCase();
            }

            boolean[] used = new boolean[5];

            for (int i = 0; i < 5; i++) {
                guesses[attempt][i] = guess.charAt(i);
                if (guess.charAt(i) == target.charAt(i)) {
                    states[attempt][i] = LetterState.CORRECT;
                    used[i] = true;
                } else {
                    states[attempt][i] = LetterState.ABSENT;
                }
            }

            // Теперь проверяем буквы в слове, но не на месте
            for (int i = 0; i < 5; i++) {
                if (states[attempt][i] == LetterState.ABSENT) {
                    for (int j = 0; j < 5; j++) {
                        if (!used[j] && guess.charAt(i) == target.charAt(j)) {
                            states[attempt][i] = LetterState.PRESENT;
                            used[j] = true;
                            break;
                        }
                    }
                }
            }

            printBoard(guesses, states, attempt + 1);

            if (guess.equals(target)) {
                System.out.println("Поздравляем! Вы угадали слово!");
                return;
            }
        }

        System.out.println("Вы проиграли. Слово было: " + target);
    }

    private static List<String> loadWords(String filename) {
        List<String> words = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().length() == 5) {
                    words.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return words;
    }

    private static void printBoard(char[][] guesses, LetterState[][] states, int attempts) {
        for (int i = 0; i < attempts; i++) {
            for (int j = 0; j < 5; j++) {
                switch (states[i][j]) {
                    case CORRECT -> System.out.print("\u001B[42m" + guesses[i][j] + "\u001B[0m "); // зеленый
                    case PRESENT -> System.out.print("\u001B[43m" + guesses[i][j] + "\u001B[0m "); // желтый
                    case ABSENT -> System.out.print("\u001B[47m" + guesses[i][j] + "\u001B[0m ");  // серый
                }
            }
            System.out.println();
        }
    }
}