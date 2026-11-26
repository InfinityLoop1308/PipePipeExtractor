package org.schabi.newpipe.extractor.plugin;

import com.grack.nanojson.JsonArray;
import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A plugin repository index ({@code index.json}), a static file listing installable plugins.
 *
 * <pre>
 * {
 *   "formatVersion": 1,
 *   "name": "PipePipe Official",
 *   "plugins": [{
 *     "pluginId": "org.example.myservice",
 *     "name": "MyService",
 *     "versionCode": 3,
 *     "versionName": "1.2.0",
 *     "apiVersion": "1.0",
 *     "author": "Jane Doe",
 *     "package": "myservice-3.ppp",           // absolute or relative to the index url
 *     "sha256": "hex",
 *     "signature": "base64 Ed25519 signature of the raw sha256 digest",
 *     "publicKey": "base64 raw Ed25519 public key",
 *     "description": "...",                   // optional
 *     "nsfw": false                           // optional
 *   }],
 *   "revoked": [{                           // optional
 *     "pluginId": "org.example.bad",
 *     "maxVersionCode": 5,                    // optional, all versions when missing
 *     "reason": "..."                         // optional
 *   }]
 * }
 * </pre>
 */
public final class PluginRepository {

    public static final int FORMAT_VERSION = 1;
    private static final Pattern SHA256_HEX = Pattern.compile("^[0-9a-fA-F]{64}$");

    @Nonnull
    private final String url;
    @Nonnull
    private final String name;
    @Nonnull
    private final List<Entry> plugins;
    @Nonnull
    private final List<Revocation> revoked;

    private PluginRepository(@Nonnull final String url,
                             @Nonnull final String name,
                             @Nonnull final List<Entry> plugins,
                             @Nonnull final List<Revocation> revoked) {
        this.url = url;
        this.name = name;
        this.plugins = plugins;
        this.revoked = revoked;
    }

    /**
     * Parse an index. Malformed plugin entries are skipped, so that one broken entry does
     * not hide the rest of the repository.
     *
     * @param indexUrl the url the index was downloaded from, used to resolve relative
     *                 package urls
     */
    @Nonnull
    public static PluginRepository parse(@Nonnull final String indexUrl,
                                         @Nonnull final String json) throws PluginException {
        final JsonObject o;
        try {
            o = JsonParser.object().from(json);
        } catch (final JsonParserException e) {
            throw new PluginException("Invalid repository index", e);
        }
        final int format = o.getInt("formatVersion", -1);
        if (format != FORMAT_VERSION) {
            throw new PluginException("Unsupported repository format: " + format);
        }

        final List<Entry> entries = new ArrayList<>();
        final JsonArray array = o.getArray("plugins");
        for (int i = 0; i < array.size(); i++) {
            final Entry entry = Entry.parse(indexUrl, array.getObject(i));
            if (entry != null) {
                entries.add(entry);
            }
        }
        final List<Revocation> revoked = new ArrayList<>();
        final JsonArray revokedArray = o.getArray("revoked");
        for (int i = 0; i < revokedArray.size(); i++) {
            final Revocation revocation = Revocation.parse(revokedArray.getObject(i));
            if (revocation != null) {
                revoked.add(revocation);
            }
        }
        return new PluginRepository(indexUrl, o.getString("name", indexUrl),
                Collections.unmodifiableList(entries), Collections.unmodifiableList(revoked));
    }

    @Nonnull
    public String getUrl() {
        return url;
    }

    @Nonnull
    public String getName() {
        return name;
    }

    @Nonnull
    public List<Entry> getPlugins() {
        return plugins;
    }

    /**
     * @return plugin versions the repository maintainers have withdrawn. Hosts must not
     * load or install them.
     */
    @Nonnull
    public List<Revocation> getRevoked() {
        return revoked;
    }

    public static final class Entry {
        @Nonnull
        private final String pluginId;
        @Nonnull
        private final String name;
        private final int versionCode;
        @Nonnull
        private final String versionName;
        private final int apiMajor;
        private final int apiMinor;
        @Nullable
        private final String author;
        @Nonnull
        private final String packageUrl;
        @Nonnull
        private final String sha256;
        @Nonnull
        private final String signature;
        @Nonnull
        private final String publicKey;
        @Nullable
        private final String description;
        private final boolean nsfw;

        @SuppressWarnings("checkstyle:ParameterNumber")
        private Entry(@Nonnull final String pluginId, @Nonnull final String name,
                      final int versionCode, @Nonnull final String versionName,
                      final int apiMajor, final int apiMinor,
                      @Nullable final String author,
                      @Nonnull final String packageUrl, @Nonnull final String sha256,
                      @Nonnull final String signature, @Nonnull final String publicKey,
                      @Nullable final String description, final boolean nsfw) {
            this.pluginId = pluginId;
            this.name = name;
            this.versionCode = versionCode;
            this.versionName = versionName;
            this.apiMajor = apiMajor;
            this.apiMinor = apiMinor;
            this.author = author;
            this.packageUrl = packageUrl;
            this.sha256 = sha256;
            this.signature = signature;
            this.publicKey = publicKey;
            this.description = description;
            this.nsfw = nsfw;
        }

        @Nullable
        private static Entry parse(@Nonnull final String indexUrl,
                                   @Nullable final JsonObject o) {
            if (o == null) {
                return null;
            }
            final String pluginId = o.getString("pluginId", null);
            final String name = o.getString("name", null);
            final String apiVersion = o.getString("apiVersion", null);
            final String pkg = o.getString("package", null);
            final String sha256 = o.getString("sha256", null);
            final String signature = o.getString("signature", null);
            final String publicKey = o.getString("publicKey", null);
            if (!PluginManifest.isValidPluginId(pluginId) || name == null || apiVersion == null
                    || pkg == null || sha256 == null || !SHA256_HEX.matcher(sha256).matches()
                    || signature == null || publicKey == null
                    || !PluginPackage.isValidPublicKey(publicKey)
                    || !(o.get("versionCode") instanceof Number)) {
                return null;
            }
            final String[] api = apiVersion.split("\\.");
            final int major;
            final int minor;
            try {
                major = Integer.parseInt(api[0]);
                minor = api.length > 1 ? Integer.parseInt(api[1]) : 0;
            } catch (final NumberFormatException e) {
                return null;
            }
            final String packageUrl = resolve(indexUrl, pkg);
            if (packageUrl == null) {
                return null;
            }
            final int versionCode = o.getInt("versionCode");
            return new Entry(pluginId, name, versionCode,
                    o.getString("versionName", String.valueOf(versionCode)), major, minor,
                    o.getString("author", null), packageUrl, sha256, signature, publicKey,
                    o.getString("description", null), o.getBoolean("nsfw", false));
        }

        @Nullable
        private static String resolve(@Nonnull final String base, @Nonnull final String ref) {
            try {
                final URI resolved = new URI(base).resolve(ref);
                final String scheme = resolved.getScheme();
                if (!"https".equals(scheme) && !"http".equals(scheme)) {
                    return null;
                }
                return resolved.toString();
            } catch (final URISyntaxException | IllegalArgumentException e) {
                return null;
            }
        }

        public boolean isApiCompatible() {
            return PluginManifest.isApiCompatible(apiMajor, apiMinor);
        }

        @Nonnull
        public String getPluginId() {
            return pluginId;
        }

        @Nonnull
        public String getName() {
            return name;
        }

        public int getVersionCode() {
            return versionCode;
        }

        @Nonnull
        public String getVersionName() {
            return versionName;
        }

        @Nonnull
        public String getApiVersion() {
            return apiMajor + "." + apiMinor;
        }

        /**
         * @return the author as declared by the repository, or null. The installed package
         * declares its own author in {@code plugin.json}.
         */
        @Nullable
        public String getAuthor() {
            return author;
        }

        @Nonnull
        public String getPackageUrl() {
            return packageUrl;
        }

        @Nonnull
        public String getSha256() {
            return sha256;
        }

        @Nonnull
        public String getSignature() {
            return signature;
        }

        @Nonnull
        public String getPublicKey() {
            return publicKey;
        }

        @Nullable
        public String getDescription() {
            return description;
        }

        public boolean isNsfw() {
            return nsfw;
        }
    }

    /** A withdrawn plugin: all versions, or the ones up to {@link #getMaxVersionCode()}. */
    public static final class Revocation {
        @Nonnull
        private final String pluginId;
        private final int maxVersionCode;
        @Nullable
        private final String reason;

        public Revocation(@Nonnull final String pluginId, final int maxVersionCode,
                          @Nullable final String reason) {
            this.pluginId = pluginId;
            this.maxVersionCode = maxVersionCode;
            this.reason = reason;
        }

        @Nullable
        private static Revocation parse(@Nullable final JsonObject o) {
            if (o == null) {
                return null;
            }
            final String pluginId = o.getString("pluginId", null);
            if (!PluginManifest.isValidPluginId(pluginId)) {
                return null;
            }
            final int max = o.get("maxVersionCode") instanceof Number
                    ? o.getInt("maxVersionCode") : Integer.MAX_VALUE;
            return new Revocation(pluginId, max, o.getString("reason", null));
        }

        public boolean matches(@Nonnull final String id, final int versionCode) {
            return pluginId.equals(id) && versionCode <= maxVersionCode;
        }

        @Nonnull
        public String getPluginId() {
            return pluginId;
        }

        /** @return the highest withdrawn version, {@link Integer#MAX_VALUE} for all */
        public int getMaxVersionCode() {
            return maxVersionCode;
        }

        @Nullable
        public String getReason() {
            return reason;
        }
    }
}
