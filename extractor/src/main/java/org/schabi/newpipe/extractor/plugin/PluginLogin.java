package org.schabi.newpipe.extractor.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Account declared by a plugin in {@code plugin.json}. Cookie accounts open a web view and
 * store the whole cookie header once the named cookie is present. Token accounts let users
 * enter a raw access token without a web view. Both store credentials in the plugin's
 * {@link PluginPreferences} under {@link #getKey()}; logging out stores an empty string.
 * The host forwards effective credentials to StreamingService.setTokens and selected uses
 * to StreamingService.setCookieFunctions. Plugins implement how requests use these values.
 */
public final class PluginLogin {

    public enum Type {
        COOKIE, TOKEN
    }

    /** Preference key used when a cookie account omits {@code login.key}. */
    public static final String DEFAULT_KEY = "login_cookies";
    /** Preference key used when a token account omits {@code login.key}. */
    public static final String DEFAULT_TOKEN_KEY = "login_token";

    /** Host account preferences, stored in the plugin's own preferences file. */
    public static final String OVERRIDE_ENABLED_KEY = "pipepipe_override_cookies";
    public static final String OVERRIDE_VALUE_KEY = "pipepipe_override_cookies_value";
    public static final String FUNCTIONS_KEY = "pipepipe_cookie_functions";

    @Nonnull
    private final Type type;
    @Nonnull
    private final List<PluginSetting.Option> functions;
    @Nullable
    private final String url;
    @Nullable
    private final String cookie;
    @Nonnull
    private final String key;
    @Nullable
    private final String title;
    @Nullable
    private final String summary;

    public PluginLogin(@Nonnull final String url,
                       @Nonnull final String cookie,
                       @Nonnull final String key) {
        this(url, cookie, key, Collections.emptyList());
    }

    public PluginLogin(@Nonnull final String url,
                       @Nonnull final String cookie,
                       @Nonnull final String key,
                       @Nonnull final List<PluginSetting.Option> functions) {
        this(Type.COOKIE, url, cookie, key, functions, null, null);
    }

    public PluginLogin(@Nonnull final Type type,
                       @Nullable final String url,
                       @Nullable final String cookie,
                       @Nonnull final String key,
                       @Nonnull final List<PluginSetting.Option> functions,
                       @Nullable final String title,
                       @Nullable final String summary) {
        this.type = type;
        this.functions = Collections.unmodifiableList(new ArrayList<>(functions));
        this.url = url;
        this.cookie = cookie;
        this.key = key;
        this.title = title;
        this.summary = summary;
    }

    @Nonnull
    public Type getType() {
        return type;
    }

    /**
     * @return uses of the credentials users may enable, all enabled by default
     */
    @Nonnull
    public List<PluginSetting.Option> getFunctions() {
        return functions;
    }

    /**
     * @return the https page the web view opens, null for token accounts
     */
    @Nullable
    public String getUrl() {
        return url;
    }

    /**
     * @return the cookie indicating successful login, null for token accounts
     */
    @Nullable
    public String getCookie() {
        return cookie;
    }

    /**
     * @return the preference key storing the cookie header or raw token
     */
    @Nonnull
    public String getKey() {
        return key;
    }

    /**
     * @return an optional title for the login action and token input dialog
     */
    @Nullable
    public String getTitle() {
        return title;
    }

    /**
     * @return optional instructions shown with the login action and token input dialog
     */
    @Nullable
    public String getSummary() {
        return summary;
    }
}
