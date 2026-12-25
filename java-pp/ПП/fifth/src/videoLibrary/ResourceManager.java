package videoLibrary;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

class ResourceManager {
    private static ResourceBundle bundle;
    private static Locale currentLocale;
    
    static {
        setLocale(Locale.of("ru", "RU"));
    }
    
    public static void setLocale(Locale locale) {
        currentLocale = locale;
        try {
            bundle = ResourceBundle.getBundle("messages", locale);
        } catch (MissingResourceException e) {
            bundle = ResourceBundle.getBundle("messages", Locale.of("ru", "RU"));
        }
    }
    
    public static Locale getLocale() {
        return currentLocale;
    }
    
    public static String getMessage(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "[" + key + "]";
        }
    }
}
