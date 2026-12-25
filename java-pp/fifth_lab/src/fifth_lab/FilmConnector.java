package fifth_lab;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

class FilmConnector {
    private String filename;
    
    public FilmConnector(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.emptyFilename"));
        }
        this.filename = filename.trim();
    }
    
    public void saveFilms(List<Film> films) {
        if (films == null) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.filmListNull"));
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
             new FileOutputStream(filename))) {
            oos.writeObject(films);
            System.out.println(String.format(
                ResourceManager.getMessage("message.filmSaved"), filename));
        } catch (IOException e) {
            throw new RuntimeException(
                ResourceManager.getMessage("error.saveError") + e.getMessage(), e);
        }
    }
    
    @SuppressWarnings("unchecked")
    public List<Film> loadFilms() {
        try (ObjectInputStream ois = new ObjectInputStream(
             new FileInputStream(filename))) {
            return (List<Film>) ois.readObject();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(
                String.format(ResourceManager.getMessage("error.fileNotFound"), filename), e);
        } catch (IOException e) {
            throw new RuntimeException(
                ResourceManager.getMessage("error.readError") + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                ResourceManager.getMessage("error.formatError") + e.getMessage(), e);
        }
    }
    
    public void addFilm(Film film) {
        if (film == null) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.filmNull"));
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
            throw new IllegalArgumentException(ResourceManager.getMessage("error.searchTitleEmpty"));
        }
        
        List<Film> films = loadFilms();
        for (Film film : films) {
            if (film.getTitle().equalsIgnoreCase(title.trim())) {
                return film;
            }
        }
        throw new RuntimeException(String.format(
            ResourceManager.getMessage("error.filmNotFound"), title));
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