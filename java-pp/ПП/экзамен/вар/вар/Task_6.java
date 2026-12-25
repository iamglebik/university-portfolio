import java.util.*;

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

}