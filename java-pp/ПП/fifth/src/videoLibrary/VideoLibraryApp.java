package videoLibrary;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VideoLibraryApp {
    public static void main(String[] args) {
        try {
        	if (args.length >= 2) {
        	    String language = args[0];
        	    String country = args[1];
        	    Locale locale = Locale.of(language, country);
        	    ResourceManager.setLocale(locale);
        	}
            
            System.out.println(ResourceManager.getMessage("message.welcome"));
            
            FilmConnector connector = new FilmConnector("films.dat");
            
            DocumentaryFilm doc1 = new DocumentaryFilm("Planet Earth", "David Attenborough", 
                                                      2006, 550, "Nature", "Wildlife", true);
            
            FeatureFilm feature1 = new FeatureFilm("Interstellar", "Christopher Nolan", 
                                                  2014, 169, "Sci-Fi", 165000000);
            feature1.addActor("Matthew McConaughey");
            feature1.addActor("Anne Hathaway");
            
            List<Film> films = new ArrayList<>();
            films.add(doc1);
            films.add(feature1);
            
            connector.saveFilms(films);
            
            System.out.println(ResourceManager.getMessage("message.allFilms"));
            List<Film> loadedFilms = connector.loadFilms();
            for (Film film : loadedFilms) {
                System.out.println(film);
            }
            
            int totalDuration = connector.calculateTotalDuration();
            System.out.println(String.format(
                ResourceManager.getMessage("message.totalDuration"), totalDuration));
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}