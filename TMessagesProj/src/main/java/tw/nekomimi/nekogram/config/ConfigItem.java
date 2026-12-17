package tw.nekomimi.nekogram.config;

import android.content.Context;
import android.content.SharedPreferences;
import org.telegram.messenger.ApplicationLoader;

public class ConfigItem {
    public static final int configTypeBool = 0;
    public static final int configTypeInt = 1;
    public static final int configTypeString = 2;

    private static volatile SharedPreferences prefs;

    public final String key;
    public final int type;
    public final Object defaultValue;
    public Object value;

    public ConfigItem(String key, int type, Object defaultValue) {
        this.key = key;
        this.type = type;
        this.defaultValue = defaultValue;
        this.value = loadValue(key, type, defaultValue);
    }

    private static SharedPreferences prefs() {
        if (prefs == null) {
            prefs = ApplicationLoader.applicationContext.getSharedPreferences("bradar_oe_player", Context.MODE_PRIVATE);
        }
        return prefs;
    }

    private static Object loadValue(String key, int type, Object def) {
        SharedPreferences p = prefs();
        if (type == configTypeBool) {
            return p.getBoolean(key, Boolean.TRUE.equals(def));
        } else if (type == configTypeInt) {
            return p.getInt(key, def instanceof Integer ? (Integer) def : 0);
        } else if (type == configTypeString) {
            return p.getString(key, def instanceof String ? (String) def : "");
        }
        return def;
    }

    public boolean Bool() {
        return value instanceof Boolean ? (Boolean) value : Boolean.TRUE.equals(defaultValue);
    }

    public int Int() {
        return value instanceof Integer ? (Integer) value : (defaultValue instanceof Integer ? (Integer) defaultValue : 0);
    }

    public String String() {
        return value instanceof String ? (String) value : (defaultValue instanceof String ? (String) defaultValue : "");
    }

    public void setConfigBool(boolean v) {
        value = v;
        prefs().edit().putBoolean(key, v).apply();
    }

    public void setConfigInt(int v) {
        value = v;
        prefs().edit().putInt(key, v).apply();
    }

    public void setConfigString(String v) {
        value = v != null ? v : "";
        prefs().edit().putString(key, (String) value).apply();
    }

    public boolean toggleConfigBool() {
        boolean next = !Bool();
        setConfigBool(next);
        return next;
    }
}
