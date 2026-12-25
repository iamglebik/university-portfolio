package videoLibrary;
import java.io.Serializable;

class DocumentaryFilm extends Film implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String subject;
    private boolean isEducational;
    
    public DocumentaryFilm(String title, String director, int year, 
                          int duration, String genre, String subject, boolean isEducational) {
        super(title, director, year, duration, genre);
        setSubject(subject);
        this.isEducational = isEducational;
    }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException(ResourceManager.getMessage("error.emptySubject"));
        }
        this.subject = subject.trim();
    }
    
    public boolean isEducational() { return isEducational; }
    public void setEducational(boolean educational) { isEducational = educational; }
    
    @Override
    public String getType() { return ResourceManager.getMessage("film.documentary"); }
    
    @Override
    public String toString() {
        return super.toString() + ", subject: " + subject + ", educational: " + isEducational;
    }
}