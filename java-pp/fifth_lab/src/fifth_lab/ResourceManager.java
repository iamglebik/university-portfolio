package fifth_lab;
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
            bundle = ResourceBundle.getBundle("fifth_lab.messages", locale);
        } catch (MissingResourceException e1) {
            try {
                bundle = ResourceBundle.getBundle("messages", locale);
            } catch (MissingResourceException e2) {
                bundle = new ResourceBundle() {
                    @Override
                    protected Object handleGetObject(String key) {
                        return "[" + key + "]";
                    }
                    
                    @Override
                    public java.util.Enumeration<String> getKeys() {
                        return java.util.Collections.emptyEnumeration();
                    }
                };
            }
        }
    }
    
    public static Locale getLocale() {
        return currentLocale;
    }
    
    public static String getMessage(String key) {
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            return "[" + key + "]";
        }
    }
}