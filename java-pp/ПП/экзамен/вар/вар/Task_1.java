package z1;
//Iz standartnogo vhodnogo potoka prochitat' tekst
	//i v standartnyj vyhodnoj potok vyvesti vse citaty.
	//Citata — ehto tekst mezhdu dvojnymi kavychkami

import java.util.ArrayList;
import java.util.Scanner;

public class Task_1 {
    static ArrayList<String> ql = new ArrayList<String>();

    static void procLine(String line) {
        boolean inQuote = false;
        StringBuilder currentQuote = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuote) {
                    // Закрывающая кавычка
                    ql.add(currentQuote.toString());
                    currentQuote.setLength(0);
                    inQuote = false;
                } else {
                    // Открывающая кавычка
                    inQuote = true;
                }
            } else if (inQuote) {
                // Символ внутри цитаты
                currentQuote.append(c);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        System.out.println("Insert your text with quotes by line (type 'exit' to finish):");
        while (sc.hasNextLine()) {
            String str = sc.nextLine();
            if (str.equals("exit"))
                break;
            procLine(str);
        }
        sc.close();
        
        System.out.println("\nAll quotes:");
        for (String s : ql) {
            System.out.println(s);
        }
        System.out.println("----end----");
    }
}