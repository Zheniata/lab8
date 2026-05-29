package org.example.client_gui.services;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.ArrayList;
import java.util.List;

public class ResourceManager {
    private static Locale currentLocale = new Locale("ru", "RU");
    private static ResourceBundle bundle;
    private static final List<LocaleChangeListener> listeners = new ArrayList<>();

    public static final Locale RUSSIAN = new Locale("ru", "RU");
    public static final Locale DUTCH = new Locale("nl", "NL");
    public static final Locale POLISH = new Locale("pl", "PL");
    public static final Locale ENGLISH_IRELAND = new Locale("en", "IE");

    static {
        loadBundle();
    }

    private static void loadBundle() {
        try {
            ResourceBundle.clearCache(); // сброс кеша — без этого Java возвращает старый бандл
            bundle = ResourceBundle.getBundle("bundles.messages", currentLocale);
            System.out.println("✓ Bundle loaded for locale: " + currentLocale);
        } catch (Exception e) {
            System.err.println("✗ FAILED to load bundle: " + e.getMessage());
        }
    }

    public static void setLocale(Locale locale) {
        if (locale != null && !locale.equals(currentLocale)) {
            currentLocale = locale;
            loadBundle();
            notifyListeners();
        }
    }

    public static Locale getCurrentLocale() { return currentLocale; }

    public static String getString(String key) {
        if (bundle == null) return "!" + key + "!";
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            return "!" + key + "!";
        }
    }

    public static String getString(String key, Object... args) {
        String value = getString(key);
        if (value.startsWith("!") && value.endsWith("!")) return value;
        try {
            return String.format(value, args);
        } catch (Exception e) {
            return value;
        }
    }

    public interface LocaleChangeListener {
        void onLocaleChanged();
    }

    public static void addLocaleChangeListener(LocaleChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void removeLocaleChangeListener(LocaleChangeListener listener) {
        listeners.remove(listener);
    }

    private static void notifyListeners() {
        // копируем список, чтобы избежать ConcurrentModificationException
        List<LocaleChangeListener> copy = new ArrayList<>(listeners);
        for (LocaleChangeListener listener : copy) {
            try {
                if (listener != null) listener.onLocaleChanged();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}