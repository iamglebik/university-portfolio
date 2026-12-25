import java.util.ArrayList;
import java.util.Scanner;

class Task_10 {
	//* Sozdat' programmu, kotoraya chitaet tekst iz standartnogo vhodnogo potoka
	//* i pechataet v vyhodnoj potok predlozheniya iskhodnogo teksta, v kotoryh vstrechaetsya fraza,
	//* ukazannaya kak obyazatel'nyj parametr programmy.
	
	static ArrayList<String> tl = new ArrayList<String>(); //list of lines
	
	static void procLine(String text, String arg){
		
		int idx = 0;
		while(idx<text.length()){
			
			if(text.charAt(idx) == '.' || text.charAt(idx) == '?' || text.charAt(idx) == '!'){
				
				if(text.substring(0, idx+1).contains(arg))
					tl.add(text.substring(0, idx+1));
				text = text.substring(idx+1);
				idx = 0;
			}
			idx++;
		}
	}
	
	public static void main(String[] args){
		
		if ( args.length != 1 )
			throw new IllegalArgumentException("You don't enter one argument.");
		
		Scanner sc = new Scanner(System.in);
		
		System.out.println("Insert your text line by line:");
		String text = "";
		while(sc.hasNextLine()){
			String str = sc.nextLine();
			if (str.equals("exit"))
				break;
			text = text +str;
		}
		procLine(text, args[0]);

		sc.close();
		
		System.out.println("---Full text---: ");
		for(String s : tl){
			System.out.println(s);
		}
		System.out.println("------end------\n");
	}
}