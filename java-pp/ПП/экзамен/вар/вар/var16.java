import java.util.*;
public class var16 {
    public static void main(String[] args){
        String text="";
        Scanner in = new Scanner(System.in);
        List<String> Calc = new ArrayList<String>();
        System.out.println("Enter the string: ");

        while(in.hasNextLine()) {

            Calc.clear();
            String buffer = in.nextLine();
            if (buffer.equals("exit"))
                break;

            StringTokenizer str = new StringTokenizer(buffer, " +-*/", true);
            while (str.hasMoreTokens()) {
                String tok = str.nextToken();
                if (!tok.equals(" ")) {

                    Calc.add(tok);
                }
            }

            try {
                System.out.println(Count(Calc));
            }
            catch (Exception e){
                System.out.println("?");
            }
            System.out.println("Enter the string: ");

            int i = 3233433;
            String is = Integer.toOctalString(i);
            System.out.println(is);
        }
        System.exit(0);
    }

    public static boolean tryParseDouble(String str){
        Double d;
        try {
            d = Double.parseDouble(str);
            return true;
        } catch (Exception e){
            return false;
        }
    }
    public static double Count(List<String> Calc) throws Exception{
        if(Calc.get(0).equals("-")) {
            Calc.set(1, Calc.get(0) + Calc.get(1));
            Calc.remove(0);
        }
        int size = Calc.size();

        for(int i = 0; i < size - 1; i++)
        {
            if(tryParseDouble(Calc.get(i))&&tryParseDouble(Calc.get(i+1)) && i+1<size) {
                Calc.set(i, Calc.get(i) + Calc.get(i + 1));
                Calc.remove(i+1);
                size--;
                if(i!=0) i--;
            }
        }
        for(int i = 1; i < size; i++)
            if(Calc.get(i).equals("*") && i+1<size)
            {

                Calc.set(i, String.valueOf(Double.parseDouble(Calc.get(i-1)) * Double.parseDouble(Calc.get(i+1))));
                size-=2;
                Calc.remove(i+1);
                Calc.remove(i-1);
                i--;
            }

        for(int i = 1; i < size; i++)
            if(Calc.get(i).equals("/") && i+1<size)
            {

                if(Double.parseDouble(Calc.get(i+1))==0)
                    throw new Exception("?");
                Calc.set(i, String.valueOf(Double.parseDouble(Calc.get(i-1)) / Double.parseDouble(Calc.get(i+1))));

                size-=2;
                Calc.remove(i+1);
                Calc.remove(i-1);
                i--;
            }
        for(int i = 1; i < size; i++)
            if(Calc.get(i).equals("-") && i+1<size)
            {
                Calc.set(i, String.valueOf(Double.parseDouble(Calc.get(i-1)) - Double.parseDouble(Calc.get(i+1))));
                size-=2;
                Calc.remove(i+1);
                Calc.remove(i-1);
                i--;
            }
        for(int i = 1; i < size; i++)
            if(Calc.get(i).equals("+") && i+1<size)
            {
                Calc.set(i, String.valueOf(Double.parseDouble(Calc.get(i-1)) + Double.parseDouble(Calc.get(i+1))));
                size-=2;
                Calc.remove(i+1);
                Calc.remove(i-1);
                i--;
            }

        return Double.parseDouble(Calc.get(0));
    }
}
