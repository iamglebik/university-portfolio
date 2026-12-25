package z3;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Программа читает текст из стандартного входного потока,
 * разбивает его на предложения и выводит их в стандартный выходной
 * поток по одному предложению в строке, переводя все слова восклицательных
 * предложений в верхний регистр.
 */
public class Task_3 {
    
    private static final char[] SENTENCE_DELIMITERS = {'.', '?', '!'};
    
    /**
     * Разбивает текст на предложения
     * @param text исходный текст
     * @return список предложений
     */
    private static List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        StringBuilder currentSentence = new StringBuilder();
        
        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            currentSentence.append(currentChar);
            
            if (isSentenceDelimiter(currentChar)) {
                String sentence = currentSentence.toString().trim();
                if (!sentence.isEmpty()) {
                    // Если предложение восклицательное, переводим в верхний регистр
                    if (currentChar == '!') {
                        sentences.add(sentence.toUpperCase());
                    } else {
                        sentences.add(sentence);
                    }
                }
                currentSentence.setLength(0); // Очищаем StringBuilder
            }
        }
        
        // Добавляем последнее предложение, если оно есть
        String lastSentence = currentSentence.toString().trim();
        if (!lastSentence.isEmpty()) {
            sentences.add(lastSentence);
        }
        
        return sentences;
    }
    
    /**
     * Проверяет, является ли символ разделителем предложений
     */
    private static boolean isSentenceDelimiter(char c) {
        for (char delimiter : SENTENCE_DELIMITERS) {
            if (c == delimiter) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Читает многострочный текст из стандартного ввода
     */
    private static String readMultiLineText(Scanner scanner) {
        StringBuilder text = new StringBuilder();
        System.out.println("Введите текст (для завершения ввода введите пустую строку):");
        
        while (true) {
            String line = scanner.nextLine();
            if (line.isEmpty()) {
                break;
            }
            text.append(line).append(" ");
        }
        
        return text.toString().trim();
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Чтение текста
        String text = readMultiLineText(scanner);
        
        // Разбиение на предложения
        List<String> sentences = splitIntoSentences(text);
        
        // Вывод результата
        System.out.println("\n---Результат---");
        for (String sentence : sentences) {
            System.out.println(sentence);
        }
        System.out.println("------end------");
        
        scanner.close();
    }
}