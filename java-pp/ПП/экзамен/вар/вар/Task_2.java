package z2;

//Programma chitaet tekst iz standartnogo vhodnogo potoka, nahodit slova,
	//nachinayushchiesya s zaglavnoj bukvy i vyvodit v standartnyj vyhodnoj potok
	//s novoj stroki
import java.util.*;

public class Task_2 {
	

	static ArrayList<String> tl = new ArrayList<String>(); //list of lines
	
	static void procLine(String line)
	{
		String delimiters = " \t\n\r\f,.:;!?\"'()[]{}<>-–—…";
		StringTokenizer st = new StringTokenizer(line, delimiters);
		int idx = 0;
		while(st.hasMoreElements())
		{
			String s = st.nextToken();
			if(Character.isUpperCase(s.charAt(idx)))
			{
				tl.add(s);
			}
		}
	}
	public static void main(String[] args) {
	    Scanner sc = new Scanner(System.in);
	    
	    System.out.println("Insert your text line by line (type 'END' to finish):");
	    String text = "";
	    
	    while (sc.hasNextLine()) {
	        String line = sc.nextLine();
	        
	        if (line.equals("END")) {
	            break;
	        }
	        
	        text = text + " " + line;
	    }
	    
	    sc.close();
	    procLine(text);
	    
	    System.out.println("---Words starting with uppercase---: ");
	    for (String s : tl) {
	        System.out.println(s);
	    }
	    System.out.println("------end------\n");
	}
}

