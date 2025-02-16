import { createI18n } from "vue-i18n";
import fr from "./locales/fr.json";
import en from "./locales/en.json";

type AvailableLocales = "fr" | "en";

const messages: Record<AvailableLocales, Record<string, string>> = { fr, en };

const browserLocale = navigator.language.split("-")[0] as AvailableLocales;
const defaultLocale: AvailableLocales = Object.keys(messages).includes(browserLocale)
    ? browserLocale
    : "en";

const i18n = createI18n({
    locale: defaultLocale,
    fallbackLocale: "en",
    messages,
});

export default i18n;
