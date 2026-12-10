package org.schabi.newpipe.extractor.plugin;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A user facing setting declared by a plugin in {@code plugin.json}. The host renders it and
 * stores the value in the plugin's {@link PluginPreferences} under {@link #getKey()}.
 */
public final class PluginSetting {

    public enum Type {
        STRING, BOOLEAN,
        /** One of {@link #getValues()}, read with {@link PluginPreferences#getString}. */
        SELECT,
        /** Any subset of {@link #getValues()}, read with {@link PluginPreferences#getStringSet}. */
        MULTISELECT
    }

    /** A choice of a {@link Type#SELECT} or {@link Type#MULTISELECT} setting. */
    public static final class Option {
        @Nonnull
        private final String value;
        @Nonnull
        private final String title;

        public Option(@Nonnull final String value, @Nonnull final String title) {
            this.value = value;
            this.title = title;
        }

        /**
         * @return the value stored in the preferences
         */
        @Nonnull
        public String getValue() {
            return value;
        }

        /**
         * @return the text shown to the user
         */
        @Nonnull
        public String getTitle() {
            return title;
        }
    }

    @Nonnull
    private final String key;
    @Nonnull
    private final Type type;
    @Nonnull
    private final String title;
    @Nullable
    private final String summary;
    @Nullable
    private final String defaultValue;
    @Nonnull
    private final List<Option> values;
    @Nonnull
    private final List<String> defaultValues;

    public PluginSetting(@Nonnull final String key,
                         @Nonnull final Type type,
                         @Nonnull final String title,
                         @Nullable final String summary,
                         @Nullable final String defaultValue) {
        this(key, type, title, summary, defaultValue,
                Collections.emptyList(), Collections.emptyList());
    }

    public PluginSetting(@Nonnull final String key,
                         @Nonnull final Type type,
                         @Nonnull final String title,
                         @Nullable final String summary,
                         @Nullable final String defaultValue,
                         @Nonnull final List<Option> values,
                         @Nonnull final List<String> defaultValues) {
        this.key = key;
        this.type = type;
        this.title = title;
        this.summary = summary;
        this.defaultValue = defaultValue;
        this.values = Collections.unmodifiableList(values);
        this.defaultValues = Collections.unmodifiableList(defaultValues);
    }

    @Nonnull
    public String getKey() {
        return key;
    }

    @Nonnull
    public Type getType() {
        return type;
    }

    @Nonnull
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getSummary() {
        return summary;
    }

    /**
     * @return the default value as string; {@code "true"}/{@code "false"} for booleans,
     * one of {@link #getValues()} or null for {@link Type#SELECT}, null for
     * {@link Type#MULTISELECT}
     */
    @Nullable
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * @return the choices of a {@link Type#SELECT} or {@link Type#MULTISELECT} setting in
     * declaration order, empty for other types
     */
    @Nonnull
    public List<Option> getValues() {
        return values;
    }

    /**
     * @return the values selected by default of a {@link Type#MULTISELECT} setting, empty for
     * other types
     */
    @Nonnull
    public List<String> getDefaultValues() {
        return defaultValues;
    }

    /**
     * @return whether {@code value} is one of {@link #getValues()}
     */
    public boolean hasValue(@Nullable final String value) {
        for (final Option option : values) {
            if (option.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
