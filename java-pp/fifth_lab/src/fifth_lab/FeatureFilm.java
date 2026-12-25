package fifth_lab;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

class FeatureFilm extends Film implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private double budget;
    private List<String> mainActors;
    
    public FeatureFilm(String title, String director, int year, 
                      int duration, String genre, double budget) {
        super(title, director, year, duration, genre);
        setBudget(budget);
        this.mainActors = new ArrayList<>();
    }
    
    public double getBudget() { return budget; }
    public void setBudget(double budget) {
        if (budget < 0) {
        	throw new IllegalArgumentException(ResourceManager.getMessage("error.negativeBudget"));
        }
        this.budget = budget;
    }
    
    public List<String> getMainActors() { return new ArrayList<>(mainActors); }
    
    public void addActor(String actor) {
        if (actor == null || actor.trim().isEmpty()) {
        	throw new IllegalArgumentException(ResourceManager.getMessage("error.emptyActor"));
        }
        mainActors.add(actor.trim());
    }
    
    public void removeActor(String actor) {
        mainActors.remove(actor);
    }
    
    @Override
    public String getType() { return ResourceManager.getMessage("film.feature"); }
    
    @Override
    public String toString() {
        return super.toString() + String.format(", %s: $%.2f, %s: %s", 
               ResourceManager.getMessage("film.budget"), 
               budget, 
               ResourceManager.getMessage("film.actors"), 
               mainActors);
    }
}
