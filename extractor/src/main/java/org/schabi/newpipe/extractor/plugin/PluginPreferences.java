package org.schabi.newpipe.extractor.plugin;

import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Platform independent key-value storage for a single plugin.
 * Implementations must be thread safe.
 */
public interface PluginPreferences {

    /**
     * @return the stored value, or the default declared for this key in {@code plugin.json};
     * {@code null} if neither exists. For a {@code select} setting a stored value that is no
     * longer declared in {@code values} is ignored.
     */
    @Nullable
    String getString(@Nonnull String key);

    /**
     * @return the stored value, or the default declared for this key in {@code plugin.json};
     * {@code false} if neither exists
     */
    boolean getBoolean(@Nonnull String key);

    /**
     * @return the stored values, or the defaults declared for this key in {@code plugin.json};
     * empty if neither exists. For a {@code multiselect} setting values no longer declared in
     * {@code values} are left out. The set has no order, use the declaration order of
     * {@link PluginSetting#getValues()} when it matters.
     * @since API 1.2
     */
    @Nonnull
    Set<String> getStringSet(@Nonnull String key);

    void putString(@Nonnull String key, @Nullable String value);

    void putBoolean(@Nonnull String key, boolean value);

    /**
     * @since API 1.2
     */
    void putStringSet(@Nonnull String key, @Nonnull Set<String> value);

    /**
     * Register a listener that is called with the changed key whenever a value of this plugin
     * changes, including changes made by the host settings UI.
     */
    void addChangeListener(@Nonnull ChangeListener listener);

    interface ChangeListener {
        void onChanged(@Nonnull String key);
    }
}
