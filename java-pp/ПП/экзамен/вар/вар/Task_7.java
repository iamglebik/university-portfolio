import java.util.ArrayList;
import java.util.Scanner;
import java.util.StringTokenizer;

public class Task_7 {
	//Iz vhodnogo potoka prochitat' slova.
	//Te kotorye tol'ko iz cifr preobrazovat' v 16-yu zapis' i vyvesti 1 slovo/stroku
	//V tekste najti slova, sostoyashchie iz cifr, vyvesti ih shestnadcatirichnye zapisi, kazhduyu zapis' vyvodit' s novoj stroki

	static ArrayList<String> hexs = new ArrayList<String>();
	
	static void processLine (String line) {
		
		StringTokenizer sttok = new StringTokenizer(line);
		while (sttok.hasMoreTokens()) {
			String word = sttok.nextToken();
			if ( word.matches("[0-9]+") ) {
				try {
					String hex = Integer.toHexString(Integer.parseInt(word));
					hexs.add(word + ": " + hex);
				}
				catch (Exception e) {
					hexs.add(word + " can't be converted.");
				}
			}
		}
	}
	
	public static void main(String[] args) {
		
		System.out.println("Enter text or Ctrl+Z:");
		Scanner in = new Scanner(System.in);
		while (in.hasNextLine()) {
			String line = in.nextLine();
			if (line.equals("exit"))
				break;
			processLine(line);
		}
		in.close();
		System.out.println("Hexs:" + ((hexs.size() == 0)?" ...":""));
		for (String word: hexs)
			System.out.println(word);
		System.out.println("the end.");
		
	}
}

/*import java.util.*;

public class Task_6 {
	//najti v tekste slova sostoyashchie iz cifr i vyvesti
	
	public static boolean check(String userNameString) {
		for (int i = 0; i < userNameString.length(); i++)
			if (Character.isDigit(userNameString.charAt(i)) == false)
					return false;
			return true;
	}
	
	
	public static void main (String args[]) {
		
		Scanner in = new Scanner(System.in);
		ArrayList<String> List = new ArrayList<String>(); 
		
		System.out.println("Insert your text:");
		while (in.hasNextLine()) {
			
			String str = in.nextLine();
			if (str.equals("exit"))
				break;

			StringTokenizer strtok = new StringTokenizer(str);
			
			while (strtok.hasMoreTokens()) {
				String word = strtok.nextToken();
				if (check(word) == true) List.add(word);
			}	
		}
		
		if (List.isEmpty() == true) System.out.println("List is empty!");
		else {
		for (String i: List)
			System.out.println(i);
		}
		
		
		in.close();
		System.exit(0);
		
	}

}*/
