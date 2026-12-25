import java.util.*;
//текст пл ширине 80
public class var18 {
    public static void main(String[] args) {
        String text = "";
        Scanner in = new Scanner(System.in);
        Character[] signs = {'.', ',', '!', '?'};
        List<String> StrList = new ArrayList<String>();
        while (in.hasNextLine()) {
            String buffer = in.nextLine();
            if (buffer.equals("exit"))
                break;
            text += buffer;
        }
        StringTokenizer str = new StringTokenizer(text, " \t", true);
        while (str.hasMoreTokens()) {
            String tok = str.nextToken();
            if(tok.equals("\t"))
                StrList.add(" ");
            else
                StrList.add(tok);
        }
        int amount = StrList.size();
        for (int i = 0; i < amount; i++) {
            String ch = StrList.get(i);
            if (i != amount - 1 && i!=0)
                if (ch.equals(" ") && StrList.get(i + 1).equals(" ")) {
                    StrList.remove(i + 1);
                    amount--;
                    i--;
                }
        }
        for (int i = 0; i < amount; i++)
            if (StrList.get(i).equals(" ") && i!=amount-1) {
            boolean flag = false;
            for (int k = 0; k < signs.length; k++)
                if (StrList.get(i+1).charAt(0) == signs[k]) {
                    flag = true;
                }
            if (flag) {
                StrList.remove(i);
                amount--;
                i--;
            }
        }
        String buffer="";
        int text_size = StrList.size();
        for(int i = 0 ; i < text_size; i++){
            if((buffer.length()+StrList.get(i).length())<=80) {
                buffer += StrList.get(i);
                if(buffer.charAt(0)==' ')
                    buffer = buffer.substring(1);
                if(i==text_size-1)
                    System.out.println(buffer);
            }
            else
            {
                if(buffer.charAt(buffer.length()-1)==' ')
                    buffer = buffer.substring(0, buffer.length()-2);
                System.out.println(buffer);
                buffer="";
                buffer+=StrList.get(i);
            }

        }
    }
}
/*import java.util.*;

public class TextFormatter {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        StringBuilder textBuilder = new StringBuilder();
        
        // Чтение текста
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.equals("exit")) break;
            textBuilder.append(line).append(" ");
        }
        
        String text = textBuilder.toString().trim();
        
        // Удаление лишних пробелов и обработка знаков препинания
        text = text.replaceAll("\\s+", " ");
        text = text.replaceAll("\\s+([.,!?])", "$1");
        
        // Форматирование по ширине
        List<String> lines = splitTextByWidth(text, 80);
        
        for (String line : lines) {
            System.out.println(line);
        }
    }
    
    static List<String> splitTextByWidth(String text, int width) {
        List<String> result = new ArrayList<>();
        String[] words = text.split(" ");
        
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            if (currentLine.length() + word.length() + 1 > width) {
                result.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            }
        }
        if (currentLine.length() > 0) {
            result.add(currentLine.toString());
        }
        return result;
    }
}*/