import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Task_8 {
	
	//Slova razdeleny probelami. Vse slova v stroke kotorye sostoyat 
	//tol'ko iz bukv otsortirovat' i sohranyat' kolichestvo probelov

	public static void main(String[] args) {

		Scanner in=new Scanner(System.in);
		
		ArrayList <String> result= new ArrayList <String>();
		
        while (in.hasNext()) {
        	
        	String stroka = in.nextLine();
        	
        	if(stroka.equals("exit"))
        		break;
        	
        	ArrayList <String> str= new ArrayList <String>();
            String[] arr = stroka.split(" ");
            
            for (int i = 0; i < arr.length; i++)
                if (isWord(arr[i])) {
                    str.add(arr[i]);
                    arr[i] = null;
                }
                 
            Collections.sort(str,new Comparator <String> () {
                public int compare(String o1, String o2) { return o1.compareTo(o2); }  });
            
            int j = 0;
            String s = "";
            
            for (String i : arr) {
                if (i == null)
                    s += str.get(j++);
                else
                    s += i;
                s += " ";
            }
            result.add(s);       
        }
        
        for(String i : result)
        	System.out.println(i);
	}


private static boolean isWord(String word) {
    Pattern p = Pattern.compile("^[A-z,À-ÿ]+"); //может велючать не то
    Matcher m = p.matcher(word);
    return m.matches();
}
}

/*import java.util.*;

public class Task_8_Improved {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<String> results = new ArrayList<>();
        
        System.out.println("Введите строки (exit для выхода):");
        
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if ("exit".equals(line)) break;
            
            results.add(processLine(line));
        }
        scanner.close();
        
        results.forEach(System.out::println);
    }
    
    private static String processLine(String line) {
        // Разбиваем строку на части, сохраняя разделители
        String[] parts = line.split(" ");
        List<String> words = new ArrayList<>();
        
        // Собираем слова из букв
        for (int i = 0; i < parts.length; i++) {
            if (isWord(parts[i])) {
                words.add(parts[i]);
                parts[i] = null;  // метка для замены
            }
        }
        
        // Сортируем слова
        Collections.sort(words);
        
        // Собираем результат
        StringBuilder result = new StringBuilder();
        int wordIndex = 0;
        
        for (String part : parts) {
            if (part == null) {
                result.append(words.get(wordIndex++));
            } else {
                result.append(part);
            }
            result.append(" ");
        }
        
        // Убираем последний пробел
        if (result.length() > 0) {
            result.setLength(result.length() - 1);
        }
        
        return result.toString();
    }
    
    private static boolean isWord(String str) {
        if (str == null || str.isEmpty()) return false;
        
        // Проверяем, что все символы - буквы (включая Unicode)
        for (char c : str.toCharArray()) {
            if (!Character.isLetter(c)) {
                return false;
            }
        }
        return true;
    }
}*/

////


/*import java.util.*;

public class Task_8_Clean {
    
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
}*/