package org.schabi.newpipe.extractor.localization;

import org.schabi.newpipe.extractor.exceptions.ParsingException;
import org.schabi.newpipe.extractor.timeago.PatternsHolder;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * A helper class that is meant to be used by services that need to parse upload dates in the
 * format '2 days ago' or similar.
 */
public class TimeAgoParser {
    private static final Pattern NON_DIGITS = Pattern.compile("\\D+");
    private static final String HORIZONTAL_SPACE =
            // From JDK8 → \h - Treat horizontal spaces as a normal one
            // (non-breaking space, thin space, etc.)
            "[ \\t\\xA0\\u1680\\u180e\\u2000-\\u200a\\u202f\\u205f\\u3000]";
    /**
     * Upper bound of cached textual dates per {@link PatternsHolder}. Inputs that are not dates
     * (uploader names, view counts...) are also cached, so the cache must not grow unbounded.
     */
    private static final int MAX_CACHED_RESULTS = 4096;
    private static final Map<PatternsHolder, CompiledPatterns> COMPILED_PATTERNS =
            new ConcurrentHashMap<>();

    private final CompiledPatterns compiledPatterns;
    private final OffsetDateTime now;

    /**
     * Creates a helper to parse upload dates in the format '2 days ago'.
     * <p>
     * Instantiate a new {@link TimeAgoParser} every time you extract a new batch of items.
     * </p>
     *
     * @param patternsHolder An object that holds the "time ago" patterns, special cases, and the
     *                       language word separator.
     */
    public TimeAgoParser(final PatternsHolder patternsHolder) {
        this.compiledPatterns = COMPILED_PATTERNS.computeIfAbsent(patternsHolder,
                CompiledPatterns::new);
        now = OffsetDateTime.now(ZoneOffset.UTC);
    }

    /**
     * Parses a textual date in the format '2 days ago' into a Calendar representation which is then
     * wrapped in a {@link DateWrapper} object.
     * <p>
     * Beginning with days ago, the date is considered as an approximation.
     *
     * @param textualDate The original date as provided by the streaming service
     * @return The parsed time (can be approximated)
     * @throws ParsingException if the time unit could not be recognized
     */
    public DateWrapper parse(final String textualDate) throws ParsingException {
        ParsedTimeAgo parsed = compiledPatterns.results.get(textualDate);
        if (parsed == null) {
            parsed = parseUncached(textualDate);
            if (compiledPatterns.results.size() >= MAX_CACHED_RESULTS) {
                compiledPatterns.results.clear();
            }
            compiledPatterns.results.put(textualDate, parsed);
        }

        if (parsed.chronoUnit == null) {
            throw new ParsingException("Unable to parse the date: " + textualDate);
        }
        return getResultFor(parsed.amount, parsed.chronoUnit);
    }

    public long parseDuration(final String textualDuration) {
        final int amount = parseTimeAgoAmount(textualDuration);
        ChronoUnit unit = findChronoUnit(textualDuration, textualDuration.toLowerCase());
        if (unit == null) {
            unit = ChronoUnit.SECONDS;
        }

        return amount * unit.getDuration().getSeconds();
    }

    private ParsedTimeAgo parseUncached(final String textualDate) {
        final String lowerCaseDate = textualDate.toLowerCase();
        for (final CompiledPhrase specialCase : compiledPatterns.specialCases) {
            if (specialCase.matches(textualDate, lowerCaseDate)) {
                return new ParsedTimeAgo(specialCase.chronoUnit, specialCase.amount);
            }
        }

        final ChronoUnit chronoUnit = findChronoUnit(textualDate, lowerCaseDate);
        if (chronoUnit == null) {
            return ParsedTimeAgo.UNPARSABLE;
        }
        return new ParsedTimeAgo(chronoUnit, parseTimeAgoAmount(textualDate));
    }

    private int parseTimeAgoAmount(final String textualDate) {
        try {
            return Integer.parseInt(NON_DIGITS.matcher(textualDate).replaceAll(""));
        } catch (final NumberFormatException ignored) {
            // If there is no valid number in the textual date,
            // assume it is 1 (as in 'a second ago').
            return 1;
        }
    }

    private ChronoUnit findChronoUnit(final String textualDate, final String lowerCaseDate) {
        for (final CompiledPhrase unitPhrases : compiledPatterns.units) {
            if (unitPhrases.matches(textualDate, lowerCaseDate)) {
                return unitPhrases.chronoUnit;
            }
        }
        return null;
    }

    private DateWrapper getResultFor(final int timeAgoAmount, final ChronoUnit chronoUnit) {
        OffsetDateTime offsetDateTime = now;
        boolean isApproximation = false;

        switch (chronoUnit) {
            case SECONDS:
            case MINUTES:
            case HOURS:
                offsetDateTime = offsetDateTime.minus(timeAgoAmount, chronoUnit);
                break;

            case DAYS:
            case WEEKS:
            case MONTHS:
                offsetDateTime = offsetDateTime.minus(timeAgoAmount, chronoUnit);
                isApproximation = true;
                break;

            case YEARS:
                // minusDays is needed to prevent `PrettyTime` from showing '12 months ago'.
                offsetDateTime = offsetDateTime.minusYears(timeAgoAmount).minusDays(1);
                isApproximation = true;
                break;
        }

        if (isApproximation) {
            offsetDateTime = offsetDateTime.truncatedTo(ChronoUnit.HOURS);
        }

        return new DateWrapper(offsetDateTime, isApproximation);
    }

    /**
     * Result of parsing a textual date, independent of the current time.
     * {@link #chronoUnit} is {@code null} if the text is not a date.
     */
    private static final class ParsedTimeAgo {
        static final ParsedTimeAgo UNPARSABLE = new ParsedTimeAgo(null, 0);

        final ChronoUnit chronoUnit;
        final int amount;

        ParsedTimeAgo(final ChronoUnit chronoUnit, final int amount) {
            this.chronoUnit = chronoUnit;
            this.amount = amount;
        }
    }

    /**
     * One or more "time ago" phrases that map to the same unit (and amount, for special cases).
     */
    private static final class CompiledPhrase {
        final ChronoUnit chronoUnit;
        final int amount;
        final Collection<String> phrases;
        final List<String> lowerCasePhrases;
        /** {@code null} if the language has no word separator. */
        final Pattern pattern;

        CompiledPhrase(final ChronoUnit chronoUnit,
                       final int amount,
                       final Collection<String> phrases,
                       final String wordSeparator) {
            this.chronoUnit = chronoUnit;
            this.amount = amount;
            this.phrases = phrases;
            this.lowerCasePhrases = new ArrayList<>(phrases.size());
            for (final String phrase : phrases) {
                lowerCasePhrases.add(phrase.toLowerCase());
            }

            if (wordSeparator.isEmpty() || phrases.isEmpty()) {
                pattern = null;
                return;
            }

            final String escapedSeparator = wordSeparator.equals(" ")
                    ? HORIZONTAL_SPACE
                    : Pattern.quote(wordSeparator);
            final StringBuilder alternatives = new StringBuilder();
            for (final String phrase : lowerCasePhrases) {
                if (alternatives.length() > 0) {
                    alternatives.append('|');
                }
                alternatives.append(Pattern.quote(phrase));
            }

            // (^|separator)(phrase1|phrase2|...)($|separator)
            // Check if a phrase is surrounded by separators or start/end of the string.
            pattern = Pattern.compile("(^|" + escapedSeparator + ")(?:" + alternatives
                    + ")($|" + escapedSeparator + ")");
        }

        boolean matches(final String textualDate, final String lowerCaseDate) {
            if (phrases.contains(textualDate)) {
                return true;
            }

            if (pattern != null) {
                return pattern.matcher(lowerCaseDate).find();
            }

            for (final String phrase : lowerCasePhrases) {
                if (lowerCaseDate.contains(phrase)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class CompiledPatterns {
        final List<CompiledPhrase> specialCases = new ArrayList<>();
        final List<CompiledPhrase> units = new ArrayList<>();
        final Map<String, ParsedTimeAgo> results = new ConcurrentHashMap<>();

        CompiledPatterns(final PatternsHolder holder) {
            final String wordSeparator = holder.wordSeparator();
            for (final Map.Entry<ChronoUnit, Map<String, Integer>> caseUnitEntry
                    : holder.specialCases().entrySet()) {
                for (final Map.Entry<String, Integer> caseEntry
                        : caseUnitEntry.getValue().entrySet()) {
                    final List<String> phrase = new ArrayList<>(1);
                    phrase.add(caseEntry.getKey());
                    specialCases.add(new CompiledPhrase(caseUnitEntry.getKey(),
                            caseEntry.getValue(), phrase, wordSeparator));
                }
            }

            for (final Map.Entry<ChronoUnit, Collection<String>> unitEntry
                    : holder.asMap().entrySet()) {
                units.add(new CompiledPhrase(unitEntry.getKey(), 0, unitEntry.getValue(),
                        wordSeparator));
            }
        }
    }
}
