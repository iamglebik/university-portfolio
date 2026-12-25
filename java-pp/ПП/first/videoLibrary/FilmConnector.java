package videoLibrary;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

class FilmConnector {
    private String filename;
    
    public FilmConnector(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }
        this.filename = filename.trim();
    }
    
    public void saveFilms(List<Film> films) {
        if (films == null) {
            throw new IllegalArgumentException("Film list cannot be null");
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
             new FileOutputStream(filename))) {
            oos.writeObject(films);
            System.out.println("Films saved to: " + filename);
        } catch (IOException e) {
            throw new RuntimeException("Save error: " + e.getMessage(), e);
        }
    }
    
    @SuppressWarnings("unchecked")
    public List<Film> loadFilms() {
        try (ObjectInputStream ois = new ObjectInputStream(
             new FileInputStream(filename))) {
            return (List<Film>) ois.readObject();
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found: " + filename, e);
        } catch (IOException e) {
            throw new RuntimeException("Read error: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Format error: " + e.getMessage(), e);
        }
    }
    
    public void addFilm(Film film) {
        if (film == null) {
            throw new IllegalArgumentException("Film cannot be null");
        }
        
        List<Film> films;
        try {
            films = loadFilms();
        } catch (RuntimeException e) {
            films = new ArrayList<>();
        }
        
        films.add(film);
        saveFilms(films);
    }
    
    public Film findFilmByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Search title cannot be empty");
        }
        
        List<Film> films = loadFilms();
        for (Film film : films) {
            if (film.getTitle().equalsIgnoreCase(title.trim())) {
                return film;
            }
        }
        throw new RuntimeException("Film '" + title + "' not found");
    }
    
    public int calculateTotalDuration() {
        List<Film> films = loadFilms();
        int total = 0;
        for (Film film : films) {
            total += film.getDuration();
        }
        return total;
    }
}
