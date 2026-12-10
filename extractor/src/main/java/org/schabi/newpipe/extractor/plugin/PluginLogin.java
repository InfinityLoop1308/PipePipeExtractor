package org.schabi.newpipe.extractor.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

/**
 * Cookie based web login declared by a plugin in {@code plugin.json}. The host opens
 * {@link #getUrl()} in a web view and, once the cookie named {@link #getCookie()} is set,
 * stores the whole cookie header of the page in the plugin's {@link PluginPreferences} under
 * {@link #getKey()}. Logging out stores an empty string. Plugins read the value and observe
 * changes through {@link PluginPreferences#addChangeListener}.
 */
public final class PluginLogin {

    /** Preference key used when {@code login.key} is omitted. */
    public static final String DEFAULT_KEY = "login_cookies";

    /** Host account preferences, stored in the plugin's own preferences file. */
    public static final String OVERRIDE_ENABLED_KEY = "pipepipe_override_cookies";
    public static final String OVERRIDE_VALUE_KEY = "pipepipe_override_cookies_value";
    public static final String FUNCTIONS_KEY = "pipepipe_cookie_functions";

    @Nonnull
    private final List<PluginSetting.Option> functions;
    @Nonnull
    private final String url;
    @Nonnull
    private final String cookie;
    @Nonnull
    private final String key;

    public PluginLogin(@Nonnull final String url,
                       @Nonnull final String cookie,
                       @Nonnull final String key) {
        this(url, cookie, key, Collections.emptyList());
    }

    public PluginLogin(@Nonnull final String url,
                       @Nonnull final String cookie,
                       @Nonnull final String key,
                       @Nonnull final List<PluginSetting.Option> functions) {
        this.functions = Collections.unmodifiableList(new ArrayList<>(functions));
        this.url = url;
        this.cookie = cookie;
        this.key = key;
    }

    /**
     * @return uses of the credentials users may enable, all enabled by default. The host
     * forwards the selection to StreamingService.setCookieFunctions, and the effective
     * credentials (including a manual override) to StreamingService.setTokens.
     */
    @Nonnull
    public List<PluginSetting.Option> getFunctions() {
        return functions;
    }

    /**
     * @return the https page the web view opens
     */
    @Nonnull
    public String getUrl() {
        return url;
    }

    /**
     * @return the name of the cookie whose presence means the login succeeded
     */
    @Nonnull
    public String getCookie() {
        return cookie;
    }

    /**
     * @return the preference key the cookie header is stored under
     */
    @Nonnull
    public String getKey() {
        return key;
    }
}
