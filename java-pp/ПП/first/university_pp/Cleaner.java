package university_pp;
import java.util.Scanner;

public class Cleaner {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		StringBuilder result = new StringBuilder();
		while (scanner.hasNextLine()) {
			String line = scanner.nextLine().trim();
			processline(line, result);
		}
		System.out.print(result.toString());
		scanner.close();
	}
	
	private static void processline(String line, StringBuilder result) {
		String[] words = line.split("\\s+");
		for (String word : words) {
			String cleaned = word.replaceAll("[^a-zA-Z0-9]", "");
			if(!cleaned.isEmpty()) result.append(cleaned).append(" ");
		}
		result.append("\n");
	}

}
