package org.schabi.newpipe.extractor.localization;

import org.schabi.newpipe.extractor.timeago.PatternsHolder;
import org.schabi.newpipe.extractor.timeago.PatternsManager;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class TimeAgoPatternsManager {
    /**
     * {@link PatternsManager#getPatterns} looks the holder up via reflection on every call, while
     * parsers are created per item. Unsupported localizations are cached as empty too.
     */
    private static final Map<String, Optional<PatternsHolder>> PATTERNS_CACHE =
            new ConcurrentHashMap<>();

    private TimeAgoPatternsManager() {
    }

    @Nullable
    private static PatternsHolder getPatternsFor(@Nonnull final Localization localization) {
        final String languageCode = localization.getLanguageCode();
        final String countryCode = localization.getCountryCode();
        final String key = languageCode + "_" + (countryCode == null ? "" : countryCode);
        return PATTERNS_CACHE.computeIfAbsent(key, k -> Optional.ofNullable(
                PatternsManager.getPatterns(languageCode, countryCode))).orElse(null);
    }

    @Nullable
    public static TimeAgoParser getTimeAgoParserFor(@Nonnull final Localization localization) {
        final PatternsHolder holder = getPatternsFor(localization);

        if (holder == null) {
            return null;
        }

        return new TimeAgoParser(holder);
    }
}
