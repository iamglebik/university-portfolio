
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import java.util.StringTokenizer;
//25
/*прочитать все данные с входного потока, разделить на слов,
выделить лексемы Java,представляющие собой дробные числа(float) со знаком.
Хранить эти значения с номерами входных строк. Вывести, предварительно отсортировав
в порядке убывания значений.
Слова разделены пробелами. Найти знаковые литералы float и вывести в убывающей порядке с номером строки, в которой встречаются
*/


class MyFloat implements Comparable<MyFloat> {
    String str;
    int lineNumber;
    
    public MyFloat(String str, int lineNumber) {
        this.str = str;
        this.lineNumber = lineNumber;
    }
    
    public int compareTo(MyFloat mf) {
        double d1 = Double.parseDouble(str.replaceAll("[fF]", ""));
        double d2 = Double.parseDouble(mf.str.replaceAll("[fF]", ""));
        // Безопасное сравнение double с учетом погрешности
        final double EPS = 1e-10;
        if (Math.abs(d1 - d2) < EPS) {
            return 0;
        }
        return Double.compare(d2, d1); // обратный порядок для убывания
    }
    
    public static boolean isFloat(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        
        // Убираем возможные f/F в конце для проверки
        String toCheck = str;
        if (str.charAt(str.length() - 1) == 'f' || str.charAt(str.length() - 1) == 'F') {
            toCheck = str.substring(0, str.length() - 1);
        }
        
        try {
            // Пробуем распарсить как float
            Float.parseFloat(toCheck);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public String toString() {
        return str + " в строке " + lineNumber;
    }
}

public class Task_25 {
    static ArrayList<MyFloat> floats = new ArrayList<MyFloat>();
    
    static void processLine(String line, int lineNumber) {
        StringTokenizer sttok = new StringTokenizer(line);
        while (sttok.hasMoreTokens()) {
            String word = sttok.nextToken();
            if (MyFloat.isFloat(word)) {
                floats.add(new MyFloat(word, lineNumber));
            }
        }
    }
    
    public static void main(String[] args) {
        System.out.println("Введите текст (Ctrl+Z или 'exit' для завершения):");
        Scanner in = new Scanner(System.in);
        int lineNumber = 1;
        
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.equalsIgnoreCase("exit")) {
                break;
            }
            processLine(line, lineNumber++);
        }
        in.close();
        
        System.out.println("Найденные float-литералы:" + 
                          (floats.isEmpty() ? " не найдены" : ""));
        
        Collections.sort(floats);
        
        for (MyFloat fl : floats) {
            System.out.println(fl);
        }
        
        System.out.println("Конец.");
    }
}