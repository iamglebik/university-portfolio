import java.util.ArrayList;
import java.util.Scanner;

//Vvesti cherez standartnyj potok tekst,
//najti slovo maksimal'noj dliny i vyvesti slovo i skol'ko raz vstrechaetsya

public class Task_14 {

    public static int maxCount=0;
    public static int maxLength = 0;
    public static String maxString;
  
    public static void main(String[] args){
        System.out.println("Begining of the work:");
        try (Scanner in = new Scanner(System.in)){
            read(in);
            System.out.println(maxString+" "+maxCount);
        }catch (Exception e){
            System.err.println(e);
        }
    }

    private static void read(Scanner in) throws Exception {
    	
    	class Word {
    	    String s;
    	    int count;
            public Word(String s, int c){
    	        this.s = new String(s);
    	        this.count=c;
            }
    	}
        ArrayList<Word> words = new ArrayList<Word>();
        while (in.hasNext()) {
        	
        		String str = in.nextLine();
        		if (str.equals("exit"))
				break;
			
            String[] arr = str.split(" ");
            boolean f = true;
            for (int i = 0; i < arr.length; i++){
                for (int j=0;j<words.size();j++){//bili li takie slova
                    if(arr[i].equals(words.get(j).s)){
                        words.get(j).count++;
                        f=false;
                        break;
                    }
                }
                if(f){//slovo novoe
                	words.add(new Word(arr[i],1));
                }
                f=true;
            }
        }
        for (int i=0;i<words.size();i++){
            if(words.get(i).s.length() > maxLength && words.get(i).s.compareTo("")!=0){
                maxLength = words.get(i).s.length();
            	    maxString=words.get(i).s;
                maxCount=words.get(i).count;
            }
        }
    }
}

/*import java.util.ArrayList;
import java.util.Scanner;

public class Task_14 {
    public static void main(String[] args) {
        System.out.println("Введите текст (для завершения введите 'exit'):");
        
        try (Scanner in = new Scanner(System.in)) {
            ArrayList<WordInfo> words = processInput(in);
            
            if (words.isEmpty()) {
                System.out.println("Не введено ни одного слова.");
                return;
            }
            
            WordInfo maxLengthWord = findMaxLengthWord(words);
            System.out.println("Самое длинное слово: \"" + maxLengthWord.text + 
                             "\", длина: " + maxLengthWord.text.length() + 
                             ", встречается: " + maxLengthWord.count + " раз(а)");
            
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }

    private static ArrayList<WordInfo> processInput(Scanner scanner) {
        ArrayList<WordInfo> words = new ArrayList<>();
        
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            
            if (line.equalsIgnoreCase("exit")) {
                break;
            }
            
            if (line.isEmpty()) {
                continue;
            }
            
            // Убираем знаки препинания и разбиваем на слова
            String[] tokens = line.split("[\\s\\p{Punct}]+");
            
            for (String token : tokens) {
                if (token.isEmpty()) {
                    continue;
                }
                
                boolean found = false;
                for (WordInfo word : words) {
                    if (word.text.equalsIgnoreCase(token)) {
                        word.count++;
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    words.add(new WordInfo(token, 1));
                }
            }
        }
        
        return words;
    }

    private static WordInfo findMaxLengthWord(ArrayList<WordInfo> words) {
        if (words.isEmpty()) {
            return null;
        }
        
        WordInfo maxWord = words.get(0);
        
        for (WordInfo word : words) {
            if (word.text.length() > maxWord.text.length()) {
                maxWord = word;
            }
            // Если длины равны, можно добавить дополнительную логику
            // например, выбрать слово с большим количеством вхождений
        }
        
        return maxWord;
    }

    static class WordInfo {
        String text;
        int count;
        
        public WordInfo(String text, int count) {
            this.text = text;
            this.count = count;
        }
    }
}*/
