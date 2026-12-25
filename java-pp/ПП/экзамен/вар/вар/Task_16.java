package z16;
import java.util.*;

//Содержимое стандартного входного потока скопировать в выходной,
//преобразуя строки входного файла следующим образом:
//каждая входная строка состоит из слов, разделённых одним или несколькими пробелами.
//Переставить в ней слова, состоящие только из букв, так, чтобы они были
//упорядочены по алфавиту.
//При этом другие слова должны оставаться на месте,
//количество пробелов должно оставаться таким же, как в исходной строке.


public class z16 {
    
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Введите текст построчно (exit для завершения):");
            
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if ("exit".equals(line)) break;
                
                System.out.println(processLine(line));
            }
        }
    }
    
    private static String processLine(String line) {
        String[] parts = line.split(" ");
        
        // 1. Найти и отсортировать слова
        List<String> words = new ArrayList<>();
        for (String part : parts) {
            if (containsOnlyLetters(part)) {
                words.add(part);
            }
        }
        Collections.sort(words);
        
        // 2. Собрать результат
        StringBuilder result = new StringBuilder();
        int wordIndex = 0;
        
        for (String part : parts) {
            if (containsOnlyLetters(part)) {
                result.append(words.get(wordIndex++));
            } else {
                result.append(part);
            }
            result.append(" ");
        }
        
        return result.toString().trim();
    }
    
    private static boolean containsOnlyLetters(String str) {
        if (str == null || str.isEmpty()) return false;
        
        // Используем Character.isLetter() для поддержки Unicode
        return str.chars().allMatch(Character::isLetter);
    }
}