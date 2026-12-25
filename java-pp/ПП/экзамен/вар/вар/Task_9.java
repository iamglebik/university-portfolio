package z9;
// сдова в предложении в обратном порядке
import java.util.*;
import java.util.regex.*;

public class Task_9_Sentences_Simple {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Введите текст (exit для выхода):");
        
        while (scanner.hasNextLine()) {
            String text = scanner.nextLine();
            if ("exit".equals(text)) break;
            
            System.out.println(processText(text));
        }
        scanner.close();
    }
    
    private static String processText(String text) {
        // Улучшенное разбиение на предложения:
        // 1. Ищем конец предложения: .!? (может повторяться несколько раз)
        // 2. После них могут идти пробелы или сразу следующее предложение
        
        String[] sentences = text.split("(?<=[.!?]+)");
        
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < sentences.length; i++) {
            if (!sentences[i].trim().isEmpty()) {
                result.append(reverseWords(sentences[i]));
                
                if (i < sentences.length - 1 && !sentences[i+1].trim().isEmpty()) {
                    result.append(" ");
                }
            }
        }
        
        return result.toString();
    }

    private static String reverseWords(String sentence) {
        // Используем регулярное выражение для разделения на слова и не-слова
        Pattern pattern = Pattern.compile("([\\p{L}\\p{N}'-]+)|([^\\p{L}\\p{N}'-]+)");
        Matcher matcher = pattern.matcher(sentence);
        
        Stack<String> wordStack = new Stack<>();
        List<String> allElements = new ArrayList<>();
        
        // Собираем все элементы и слова отдельно
        while (matcher.find()) {
            String element = matcher.group();
            allElements.add(element);
            
            // Если это слово (буквы, цифры, апострофы, дефисы)
            if (element.matches("[\\p{L}\\p{N}'-]+")) {
                wordStack.push(element);
            }
        }
        
        // Собираем результат
        StringBuilder result = new StringBuilder();
        for (String element : allElements) {
            if (element.matches("[\\p{L}\\p{N}'-]+") && !wordStack.isEmpty()) {
                result.append(wordStack.pop());
            } else {
                result.append(element);
            }
        }
        
        return result.toString();
    }
}