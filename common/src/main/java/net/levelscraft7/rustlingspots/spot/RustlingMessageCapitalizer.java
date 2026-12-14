package net.levelscraft7.rustlingspots.spot;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.text.BreakIterator;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Applies spot-name capitalization after the client resolves its active translations. */
public final class RustlingMessageCapitalizer {
    private static final Pattern FORMAT_TOKEN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%])");
    private static final Map<String, Integer> SPOT_ARGUMENTS = Map.ofEntries(
            Map.entry("message.rustlingspots.pokemon.1", 1),
            Map.entry("message.rustlingspots.pokemon.2", 1),
            Map.entry("message.rustlingspots.pokemon.3", 1),
            Map.entry("message.rustlingspots.loot.1", 2),
            Map.entry("message.rustlingspots.loot.2", 2),
            Map.entry("message.rustlingspots.loot.3", 2),
            Map.entry("message.rustlingspots.multi_pokemon.1", 1),
            Map.entry("message.rustlingspots.multi_pokemon.2", 1),
            Map.entry("message.rustlingspots.multi_loot.1", 1),
            Map.entry("message.rustlingspots.multi_loot.2", 1)
    );

    private RustlingMessageCapitalizer() {
    }

    public static Component capitalizeSpotNameAtSentenceStart(Component message, String languageCode) {
        if (!(message.getContents() instanceof TranslatableContents contents)) {
            return message;
        }

        String template = Language.getInstance().getOrDefault(contents.getKey());
        return capitalizeSpotNameAtSentenceStart(message, template, parseLocale(languageCode));
    }

    static Component capitalizeSpotNameAtSentenceStart(Component message, String template, Locale locale) {
        if (!(message.getContents() instanceof TranslatableContents contents)) {
            return message;
        }

        int spotArgumentIndex = SPOT_ARGUMENTS.getOrDefault(contents.getKey(), -1);
        Object[] originalArguments = contents.getArgs();
        if (spotArgumentIndex < 0 || spotArgumentIndex >= originalArguments.length) {
            return message;
        }

        String prefix = prefixBeforeArgument(template, originalArguments, spotArgumentIndex);
        if (prefix == null || !startsSentence(prefix)) {
            return message;
        }

        Object argument = originalArguments[spotArgumentIndex];
        if (!(argument instanceof Component origin) || !origin.getSiblings().isEmpty()) {
            return message;
        }

        String localizedOrigin = origin.getString();
        String capitalizedOrigin = capitalizeInitialGrapheme(localizedOrigin, locale);
        if (localizedOrigin.equals(capitalizedOrigin)) {
            return message;
        }

        Object[] arguments = originalArguments.clone();
        arguments[spotArgumentIndex] = Component.literal(capitalizedOrigin).withStyle(origin.getStyle());
        MutableComponent result = MutableComponent.create(new TranslatableContents(
                contents.getKey(), contents.getFallback(), arguments
        )).setStyle(message.getStyle());
        message.getSiblings().forEach(sibling -> result.append(sibling.copy()));
        return result;
    }

    static int spotArgumentIndex(String messageKey) {
        return SPOT_ARGUMENTS.getOrDefault(messageKey, -1);
    }

    static String capitalizeInitialGrapheme(String text, Locale locale) {
        if (text.isEmpty()) {
            return text;
        }

        Locale capitalizationLocale = locale == null ? Locale.ROOT : locale;
        int start = 0;
        while (start < text.length()) {
            int codePoint = text.codePointAt(start);
            if (Character.isLetter(codePoint)) {
                break;
            }
            if (Character.isWhitespace(codePoint) || isOpeningQuote(codePoint)) {
                start += Character.charCount(codePoint);
                continue;
            }
            return text;
        }
        if (start >= text.length()) {
            return text;
        }

        BreakIterator characters = BreakIterator.getCharacterInstance(capitalizationLocale);
        characters.setText(text);
        int end = characters.following(start);
        if (end == BreakIterator.DONE || end <= start) {
            return text;
        }

        return text.substring(0, start)
                + text.substring(start, end).toUpperCase(capitalizationLocale)
                + text.substring(end);
    }

    private static String prefixBeforeArgument(String template, Object[] arguments, int targetArgument) {
        Matcher matcher = FORMAT_TOKEN.matcher(template);
        StringBuilder prefix = new StringBuilder();
        int cursor = 0;
        int nextArgument = 0;

        while (matcher.find()) {
            prefix.append(template, cursor, matcher.start());
            String token = matcher.group(2);
            if ("%".equals(token)) {
                prefix.append('%');
                cursor = matcher.end();
                continue;
            }

            int argumentIndex = matcher.group(1) == null
                    ? nextArgument++
                    : Integer.parseInt(matcher.group(1)) - 1;
            if (argumentIndex == targetArgument) {
                return prefix.toString();
            }
            if (argumentIndex >= 0 && argumentIndex < arguments.length) {
                Object argument = arguments[argumentIndex];
                prefix.append(argument instanceof Component component
                        ? component.getString()
                        : String.valueOf(argument));
            } else {
                prefix.append(matcher.group());
            }
            cursor = matcher.end();
        }

        return null;
    }

    private static boolean startsSentence(String prefix) {
        int end = prefix.length();
        while (end > 0) {
            int codePoint = prefix.codePointBefore(end);
            if (Character.isWhitespace(codePoint) || isClosingQuote(codePoint)) {
                end -= Character.charCount(codePoint);
            } else {
                break;
            }
        }

        if (end == 0) {
            return true;
        }

        if (isSentenceTerminator(prefix.codePointBefore(end))) {
            return true;
        }

        for (int index = 0; index < prefix.length();) {
            int codePoint = prefix.codePointAt(index);
            if (!Character.isWhitespace(codePoint) && !isOpeningQuote(codePoint)) {
                return false;
            }
            index += Character.charCount(codePoint);
        }
        return true;
    }

    private static boolean isSentenceTerminator(int codePoint) {
        return switch (codePoint) {
            case '.', '!', '?', '\u2026', '\u3002', '\uFF01', '\uFF1F', '\u061F', '\u06D4', '\u0964', '\u0965', '\u0589', '\u1362' -> true;
            default -> false;
        };
    }

    private static boolean isOpeningQuote(int codePoint) {
        return switch (codePoint) {
            case '"', '\'', '\u00AB', '\u2018', '\u201C', '\u201E', '\u2039' -> true;
            default -> false;
        };
    }

    private static boolean isClosingQuote(int codePoint) {
        return switch (codePoint) {
            case '"', '\'', '\u00BB', '\u2019', '\u201D', '\u203A' -> true;
            default -> false;
        };
    }

    private static Locale parseLocale(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return Locale.ROOT;
        }
        return Locale.forLanguageTag(languageCode.replace('_', '-'));
    }
}
