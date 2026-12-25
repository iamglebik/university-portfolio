import com.sun.org.apache.xpath.internal.SourceTree;

import java.util.*;

public class var11 {
    public static class Word implements Comparable<Word>{
        String word;
        Boolean pal;
        Word(String str, boolean palin) {
            word = str;
            pal = palin;
        }

        @Override
        public int compareTo(Word o) {
            return word.compareTo(o.word);
        }
    }
    public static void main(String[] args){
        Scanner in = new Scanner(System.in);
        List<Word> Words = new ArrayList<Word>();
        List<Word> Palins = new ArrayList<Word>();

        while(in.hasNextLine()){
            Words.clear();
            Palins.clear();
            String buffer = in.nextLine();
            if(buffer.equals("exit"))
                break;
            if(buffer.length()==0)
                continue;
            StringTokenizer str = new StringTokenizer(buffer,getDelim(buffer),true);
            while(str.hasMoreTokens())
            {
                String tok = str.nextToken();
                boolean flag = isPalindrome(tok);
                Word w = new Word(tok, flag);
                Words.add(w);
                if(flag) Palins.add(w);
            }
            int p_i = 0;
            Collections.sort(Palins);
            for(int i = 0 ; i< Words.size();i++)
                if(Words.get(i).pal) {
                    Words.set(i, Palins.get(p_i));
                    p_i++;
                }
            for(Word s : Words)
                System.out.print(s.word);
        }
    }

    public static Boolean isPalindrome(String s) {
        if(s.length()==0 || (s.length()==1 && !Character.isLetter(s.charAt(0))))
            return false;
        return s.equals((new StringBuilder(s)).reverse().toString());
    }
    public static String getDelim(String str){
        String delim = "";
        for(int i = 0; i < str.length(); i++)
            if(!Character.isLetter(str.charAt(i)))
                delim = delim.concat("" + str.charAt(i));
        return delim;
    }
}