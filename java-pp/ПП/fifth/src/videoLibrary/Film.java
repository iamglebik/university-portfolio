package videoLibrary;
import java.io.Serializable;
import java.util.Date;

abstract class Film implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String title;
    private String director;
    private int year;
    private int duration;
    private String genre;
    private Date creationDate;
    
    public Film(String title, String director, int year, int duration, String genre) {
        setTitle(title);
        setDirector(director);
        setYear(year);
        setDuration(duration);
        setGenre(genre);
        this.creationDate = new Date();
    }
    
    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.emptyTitle"));
        }
        this.title = title.trim();
    }
    
    public String getDirector() { return director; }
    public void setDirector(String director) {
        if (director == null || director.trim().isEmpty()) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.emptyDirector"));
        }
        this.director = director.trim();
    }
    
    public int getYear() { return year; }
    public void setYear(int year) {
        if (year < 1888 || year > 2030) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.invalidYear"));
        }
        this.year = year;
    }
    
    public int getDuration() { return duration; }
    public void setDuration(int duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.invalidDuration"));
        }
        this.duration = duration;
    }
    
    public String getGenre() { return genre; }
    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.emptyGenre"));
        }
        this.genre = genre.trim();
    }
    
    public Date getCreationDate() { return creationDate; }
    
    public abstract String getType();
    
    @Override
    public String toString() {
        return String.format(ResourceManager.getMessage("film.format"), 
                           getType(), title, year, duration, genre, creationDate);
    }
}