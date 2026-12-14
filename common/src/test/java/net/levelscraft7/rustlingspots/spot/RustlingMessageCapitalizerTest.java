package net.levelscraft7.rustlingspots.spot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class RustlingMessageCapitalizerTest {
    private static final String CUSTOM_ORIGIN_KEY = "exampleaddon.reward_origin.festival";
    private static final Set<String> SENTENCE_START_TEMPLATES = Set.of(
            "message.rustlingspots.pokemon.2",
            "message.rustlingspots.loot.3",
            "message.rustlingspots.multi_pokemon.1",
            "message.rustlingspots.multi_pokemon.2",
            "message.rustlingspots.multi_loot.2"
    );
    private Language originalLanguage;

    @AfterEach
    void restoreLanguage() {
        if (originalLanguage != null) {
            Language.inject(originalLanguage);
            originalLanguage = null;
        }
    }

    @Test
    void allEnglishAndFrenchSpotTemplatesRespectSentenceContext() {
        verifyLocale("en_us", "the celestial rustle", "The celestial rustle");
        verifyLocale("fr_fr", "le bruissement céleste", "Le bruissement céleste");
    }

    @Test
    void capitalizationPreservesMessageFormattingPlaceholdersAndOriginStyle() {
        Map<String, String> translations = new HashMap<>();
        translations.put("message.rustlingspots.pokemon.2", "%2$s suddenly bursts open. %1$s jumps out");
        translations.put(CUSTOM_ORIGIN_KEY, "the festival spot");
        installLanguage(translations);

        Component origin = Component.translatable(CUSTOM_ORIGIN_KEY)
                .withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withBold(true));
        MutableComponent message = Component.translatable("message.rustlingspots.pokemon.2", "Lunatone", origin)
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GOLD));
        message.append(Component.literal("!"));

        Component capitalized = RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(message, "en_us");
        TranslatableContents contents = (TranslatableContents) capitalized.getContents();
        Object[] arguments = contents.getArgs();
        Component capitalizedOrigin = (Component) arguments[1];

        assertNotSame(message, capitalized);
        assertEquals("message.rustlingspots.pokemon.2", contents.getKey());
        assertEquals("Lunatone", arguments[0]);
        assertEquals("The festival spot", capitalizedOrigin.getString());
        assertEquals(origin.getStyle(), capitalizedOrigin.getStyle());
        assertEquals(message.getStyle(), capitalized.getStyle());
        assertEquals(message.getSiblings().getFirst().getString(), capitalized.getSiblings().getFirst().getString());
        assertEquals("The festival spot suddenly bursts open. Lunatone jumps out!", capitalized.getString());
    }

    @Test
    void nativeAndAddonTranslationKeysUseTheSameClientLocalizedPath() {
        Map<String, String> translations = new HashMap<>();
        translations.put("message.rustlingspots.pokemon.2", "%2$s suddenly bursts open. %1$s jumps out!");
        translations.put("message.rustlingspots.origin.grass", "the rustling grass");
        translations.put(CUSTOM_ORIGIN_KEY, "the festival spot");
        installLanguage(translations);

        for (String originKey : Set.of("message.rustlingspots.origin.grass", CUSTOM_ORIGIN_KEY)) {
            Component message = Component.translatable(
                    "message.rustlingspots.pokemon.2", "Lunatone", Component.translatable(originKey)
            );
            Component result = RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(message, "en_us");
            Component origin = (Component) ((TranslatableContents) result.getContents()).getArgs()[1];
            String translated = translations.get(originKey);
            assertEquals(Character.toUpperCase(translated.charAt(0)) + translated.substring(1), origin.getString());
        }
    }

    @Test
    void emptyMessagesAndNamesInsideSentencesRemainUnchanged() {
        Map<String, String> translations = new HashMap<>();
        translations.put("message.rustlingspots.empty.1", "The rustling fades away... but nothing was there.");
        translations.put("message.rustlingspots.pokemon.1", "You sense something watching you from %2$s... A wild %1$s appears!");
        translations.put(CUSTOM_ORIGIN_KEY, "the festival spot");
        installLanguage(translations);

        Component empty = Component.translatable("message.rustlingspots.empty.1");
        assertSame(empty, RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(empty, "en_us"));

        Component inline = Component.translatable(
                "message.rustlingspots.pokemon.1", "Lunatone", Component.translatable(CUSTOM_ORIGIN_KEY)
        );
        assertSame(inline, RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(inline, "en_us"));
        assertEquals("You sense something watching you from the festival spot... A wild Lunatone appears!", inline.getString());
        assertFalse(inline.getString().contains("from The festival spot"));
    }

    @Test
    void capitalizationUsesLocaleSpecificUnicodeRulesAndSentencePunctuation() {
        assertEquals("İstanbul spot", RustlingMessageCapitalizer.capitalizeInitialGrapheme(
                "istanbul spot", Locale.forLanguageTag("tr-TR")
        ));

        Map<String, String> translations = new HashMap<>();
        translations.put("message.rustlingspots.pokemon.2", "%1$s. %2$s suddenly bursts open!");
        translations.put(CUSTOM_ORIGIN_KEY, "the festival spot");
        installLanguage(translations);

        Component message = Component.translatable(
                "message.rustlingspots.pokemon.2", Component.literal("A wild Pokémon appears"),
                Component.translatable(CUSTOM_ORIGIN_KEY)
        );
        Component result = RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(message, "en_us");
        assertEquals("The festival spot", ((Component) ((TranslatableContents) result.getContents()).getArgs()[1]).getString());
    }

    private void verifyLocale(String locale, String originText, String expectedCapitalized) {
        JsonObject translations = readTranslations(locale);
        Map<String, String> testTranslations = new HashMap<>();
        translations.entrySet().forEach(entry -> testTranslations.put(entry.getKey(), entry.getValue().getAsString()));
        testTranslations.put(CUSTOM_ORIGIN_KEY, originText);
        installLanguage(testTranslations);

        int dynamicMessageCount = 0;
        for (Map.Entry<String, JsonElement> entry : translations.entrySet()) {
            int originArgument = RustlingMessageCapitalizer.spotArgumentIndex(entry.getKey());
            if (originArgument < 0) {
                continue;
            }
            dynamicMessageCount++;

            Object[] arguments = new Object[originArgument + 1];
            for (int index = 0; index < arguments.length; index++) {
                arguments[index] = "placeholder-" + index;
            }
            arguments[originArgument] = Component.translatable(CUSTOM_ORIGIN_KEY);
            Component message = Component.translatable(entry.getKey(), arguments);
            Component result = RustlingMessageCapitalizer.capitalizeSpotNameAtSentenceStart(message, locale);
            Object[] resultArguments = ((TranslatableContents) result.getContents()).getArgs();

            if (SENTENCE_START_TEMPLATES.contains(entry.getKey())) {
                assertNotSame(message, result, entry.getKey() + " should capitalize a sentence-start origin");
                assertEquals(expectedCapitalized, ((Component) resultArguments[originArgument]).getString(), entry.getKey());
            } else {
                assertSame(message, result, entry.getKey() + " should preserve an inline translated origin");
                assertEquals(CUSTOM_ORIGIN_KEY, ((TranslatableContents) ((Component) resultArguments[originArgument]).getContents()).getKey());
            }
        }

        assertEquals(10, dynamicMessageCount);
    }

    private JsonObject readTranslations(String locale) {
        String resource = "/assets/rustlingspots/lang/" + locale + ".json";
        InputStream input = getClass().getResourceAsStream(resource);
        if (input == null) {
            throw new IllegalStateException("Missing language resource: " + resource);
        }
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not read language resource: " + resource, exception);
        }
    }

    private void installLanguage(Map<String, String> translations) {
        if (originalLanguage == null) {
            originalLanguage = Language.getInstance();
        }
        Language.inject(new TestLanguage(Map.copyOf(translations)));
    }

    private static final class TestLanguage extends Language {
        private final Map<String, String> translations;

        private TestLanguage(Map<String, String> translations) {
            this.translations = translations;
        }

        @Override
        public String getOrDefault(String key, String fallback) {
            return translations.getOrDefault(key, fallback);
        }

        @Override
        public boolean has(String key) {
            return translations.containsKey(key);
        }

        @Override
        public boolean isDefaultRightToLeft() {
            return false;
        }

        @Override
        public FormattedCharSequence getVisualOrder(FormattedText text) {
            return FormattedCharSequence.EMPTY;
        }
    }
}
