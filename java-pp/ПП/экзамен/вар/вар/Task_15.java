import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.util.TreeMap;

//najti dlinnye chisla, otsortirovat' i vyvesti s nomerami strok, v kotoryh oni vstrechalis'

public class Task_15{
	
	public static void main(String[] args) {
		
		Scanner n = new Scanner (System.in);
		try {
			int number = 1;
			HashMap<Long, StringBuilder> longs = new HashMap<Long, StringBuilder>();
			while(n.hasNext()) {
				String m = n.nextLine();
				if (m.equals("exit"))
					break;
				StringTokenizer st = new StringTokenizer( m," ");
				while(st.hasMoreTokens()) {
					String division = st.nextToken();	
					if(division.charAt(division.length()-1)=='L' || division.charAt(division.length()-1)=='l') {
						String nw  = division.substring(0, division.length()-1);
						try {
						    if(!longs.containsKey(Long.valueOf(nw)))
						    	longs.put(Long.valueOf(nw), new StringBuilder("" + number));
						    else
								longs.put(Long.valueOf(nw), new StringBuilder( longs.get(Long.valueOf(nw))+" "+number));
						} 
						catch(Exception e){}
					}		
				} 
				number++;
			}
			Map<Long, StringBuilder> treeMap = new TreeMap<Long, StringBuilder>(longs);
			System.out.println(treeMap.toString());
		} catch(Exception c) {
			System.out.println(c.toString());
		}finally{
			n.close();
		}
	}
}

/*import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.util.Vector;

public class Task_5 {
	//najti dlinnye chisla, otsortirovat' i vyvesti s nomerami strok, v kotoryh oni vstrechalis'
	
	public static class Word {
		private int pos;
		private String word;
		
		protected Word(String _word,int _pos){
			pos = _pos;
			word = _word;
		}
		public String toString(){
			return new String(word+"("+pos+")");
		}
	}
	public static class WLongInt extends Word implements Comparable<WLongInt>,Comparator<Long>{
		protected long value;
		
		protected WLongInt(String _word,int _pos,long _value){
			super(_word,_pos);
			value = _value;
		}

		public int compareTo(WLongInt wli){
			return (new Long(value)).compareTo(wli.value);
		}

		public int compare(Long arg0, Long arg1) {
			return (int)(arg0 - arg1);
		}
		public static WLongInt parseLong(String _word,int _pos){
			try{
				long _value;
				if(_word.charAt(_word.length()-1) == 'l' ||
						_word.charAt(_word.length()-1) == 'L')
					_value = Long.parseLong(_word.substring(0, _word.length()-1));
				else
					_value = Long.parseLong(_word);
				return new WLongInt(_word,_pos,_value);
			}catch(Exception e){}
			return null;
		}
	}
	
	static void procLine(String line,int pos){
		StringTokenizer st = new StringTokenizer(line," \n\t");
		while(st.hasMoreTokens()){
			String word = new String(st.nextToken());
			Object obj = WLongInt.parseLong(word,pos);
			if(obj != null){
				li.add((WLongInt) obj);
			}
		}
	}
	static List<WLongInt> li = new Vector<WLongInt>(); 
	
	public static void main(String[] args){
		
		Scanner sc = new Scanner(System.in);
		System.out.println("Insert your text line by line:");
		int n=0;
		while(sc.hasNextLine()){
			String str = sc.nextLine();
			if (str.equals("exit"))
				break;
			procLine(str,n++);
		}
		sc.close();
		li.sort(null);
		System.out.println("---All long nums---: ");
		for(WLongInt i:li)
			System.out.print(i);
		System.out.println("---End---: ");
	}
}

*/

/////
///
///
///
/*import java.util.*;

public class EvenSimpler {
    
    public static void main(String[] args) {
        // Используем TreeMap для автоматической сортировки
        Map<Long, List<Integer>> numbersWithLines = new TreeMap<>();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Введите текст построчно (для завершения введите 'exit'):");
        
        int lineNumber = 0;
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if ("exit".equals(line)) break;
            
            // Используем регулярное выражение для поиска чисел
            String[] tokens = line.split("\\s+");
            for (String token : tokens) {
                try {
                    // Пробуем разные форматы
                    String numStr = token.replaceAll("[Ll]$", "");
                    long num = Long.parseLong(numStr);
                    
                    // Добавляем в map
                    numbersWithLines.computeIfAbsent(num, k -> new ArrayList<>())
                                     .add(lineNumber);
                } catch (NumberFormatException e) {
                    // Игнорируем не-числа
                }
            }
            lineNumber++;
        }
        scanner.close();
        
        // Вывод результатов
        System.out.println("--- Long числа с номерами строк ---");
        for (Map.Entry<Long, List<Integer>> entry : numbersWithLines.entrySet()) {
            System.out.print(entry.getKey() + " в строках: ");
            for (int lineNum : entry.getValue()) {
                System.out.print(lineNum + " ");
            }
            System.out.println();
        }
    }
}*/