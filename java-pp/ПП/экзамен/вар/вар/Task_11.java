package z11;
//В строке слова состоят только из букв, всё остальное — разделители.
//Найти палиндромы, отсортировать их и вернуть строку с правильно
//отсортированными палиндромами. Всё остальное оставить на месте,
//сохраняя пробелы.

import java.util.*;

class Palindrome implements Comparable<Palindrome> {
    String word;
    int startPos;
    
    public Palindrome(String word, int startPos) {
        this.word = word;
        this.startPos = startPos;
    }
    
    public int getEndPos() {
        return startPos + word.length() - 1;
    }
    
    @Override
    public int compareTo(Palindrome other) {
        return this.word.compareTo(other.word);
    }
    
    public static boolean isPalindrome(String word) {
        if (word == null || word.length() < 2) {
            return false;
        }
        int left = 0;
        int right = word.length() - 1;
        while (left < right) {
            if (word.charAt(left) != word.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}

public class z11 {
    
    /**
     * Обрабатывает строку: находит палиндромы, сортирует их лексикографически
     * и заменяет в исходных позициях, сохраняя разделители.
     */
    public static String processLine(String line) {
        if (line == null || line.isEmpty()) {
            return line;
        }
        
        // Находим все палиндромы с их позициями
        List<Palindrome> palindromes = new ArrayList<>();
        StringBuilder result = new StringBuilder(line);
        
        int index = 0;
        while (index < line.length()) {
            // Пропускаем разделители
            if (!Character.isLetter(line.charAt(index))) {
                index++;
                continue;
            }
            
            // Находим начало и конец слова
            int wordStart = index;
            while (index < line.length() && Character.isLetter(line.charAt(index))) {
                index++;
            }
            int wordEnd = index;
            
            String word = line.substring(wordStart, wordEnd);
            if (Palindrome.isPalindrome(word)) {
                palindromes.add(new Palindrome(word, wordStart));
            }
        }
        
        // Если нет палиндромов, возвращаем исходную строку
        if (palindromes.isEmpty()) {
            return line;
        }
        
        // Сортируем палиндромы
        List<Palindrome> sortedPalindromes = new ArrayList<>(palindromes);
        Collections.sort(sortedPalindromes);
        
     // Заменяем палиндромы в исходных позициях отсортированными — СПРАВА НАЛЕВО
        for (int i = palindromes.size() - 1; i >= 0; i--) {
            Palindrome original = palindromes.get(i);
            Palindrome sorted = sortedPalindromes.get(i);
            result.replace(original.startPos, original.getEndPos() + 1, sorted.word);
        }

        
        return result.toString();
    }
    
    public static void main(String[] args) {
        System.out.println("Введите текст (для завершения введите 'exit' или Ctrl+Z/D):");
        System.out.println("----------------------------------------------------------");
        
        List<String> processedLines = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) {
                break;
            }
            processedLines.add(processLine(line));
        }
        scanner.close();
        
        System.out.println("\nРезультат обработки:");
        System.out.println("====================");
        
        if (processedLines.isEmpty()) {
            System.out.println("(текст не введен)");
        } else {
            for (String line : processedLines) {
                System.out.println(line);
            }
        }
        
        System.out.println("\nОбработка завершена.");
    }
}