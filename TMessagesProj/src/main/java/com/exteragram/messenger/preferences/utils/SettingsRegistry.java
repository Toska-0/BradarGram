package com.exteragram.messenger.preferences.utils;

import org.telegram.messenger.R;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.LaunchActivity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SettingsRegistry {
    public static final String SHRUG_MAN = "¯\\_(ツ)_/¯";
    public static final String deeplinkPrefix = "bradarsettings";
    public static final String deeplinkPluginIdQueryKey = "plugin_id";
    public static final String deeplinkSettingQueryKey = "setting";

    private static final SettingsRegistry INSTANCE = new SettingsRegistry();
    private final Set<String> newFeatures = new HashSet<>();
    private final Map<String, String> primaryAliases = new HashMap<>();

    public static SettingsRegistry getInstance() {
        return INSTANCE;
    }

    public static boolean isValidForSearch(UItem item) {
        return item != null && item.text != null;
    }

    public static boolean isValidForLinkAliases(UItem item) {
        return item != null && item.id != 0;
    }

    public static boolean markAsNewFeature(String alias) {
        return alias != null && INSTANCE.newFeatures.contains(alias);
    }

    public boolean isNewFeature(String key) {
        return newFeatures.contains(key);
    }

    public void addSearchEntry(BasePreferencesActivity fragment, UItem item) {
    }

    public void addLinkAliasForOption(String alias, BasePreferencesActivity fragment, UItem item) {
        if (fragment != null && item != null && alias != null) {
            primaryAliases.putIfAbsent(fragment.getClass().getName() + "#" + item.id, alias);
        }
    }

    public String getFirstSettingLink(Class<? extends BaseFragment> fragmentClass, UItem item) {
        if (fragmentClass == null || item == null) return null;
        String alias = primaryAliases.get(fragmentClass.getName() + "#" + item.id);
        if (alias == null) return null;
        return "https://t.me/" + deeplinkPrefix + "?" + deeplinkSettingQueryKey + "=" + alias;
    }

    public void onSettingNotFound() {
        onSettingNotFound(LaunchActivity.getLastFragment());
    }

    public void onSettingNotFound(BaseFragment fragment) {
        if (fragment != null) {
            BulletinFactory.of(fragment).createEmojiBulletin(SHRUG_MAN, LocaleController.getString(R.string.UserNotFound)).show();
        }
    }
}
