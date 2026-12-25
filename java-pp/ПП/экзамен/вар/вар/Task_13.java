import java.util.ArrayList;
import java.util.Scanner;

//zamenit' v stroke 8 probelov stoyashchih podryad na simvol tabulyacii

public class Task_13 {

	static ArrayList<String> list = new ArrayList<String>();
	
	public static void main(String[] args) {
		
		System.out.println("start:");
		Scanner in = new Scanner(System.in);
		while (in.hasNextLine()) {
			
			String str = in.nextLine();
			if (str.equals("exit"))
				break;
			
			StringBuilder res = new StringBuilder(str);
			String spaces = "        ";
			int pos = res.indexOf(spaces);
			while ( pos != -1 ) {
				res.replace(pos, pos + 8, "\t");
				pos = res.indexOf(spaces);
			}
			list.add(res.toString());
		}
		in.close();
		System.out.println("Text:");
		if ( list.size() == 0 )
			System.out.println("...");
		for (String line: list)
			System.out.println(line);
	}

}