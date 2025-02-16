import * as fs from 'fs';
import * as path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const messagesPropertiesDir = "../../backend/src/main/resources/";
const outputDir = path.join(__dirname, "src/locales");
const customTranslationsFile = path.join(outputDir, "custom-translations.json");

if (!fs.existsSync(outputDir)) {
    fs.mkdirSync(outputDir, { recursive: true });
}

let customTranslations = {};
if (fs.existsSync(customTranslationsFile)) {
    customTranslations = JSON.parse(fs.readFileSync(customTranslationsFile, "utf8"));
    console.log("Traductions personnalisées chargées.");
}

// Fonction pour convertir un fichier .properties en JSON
const parseProperties = (filePath) => {
    const content = fs.readFileSync(filePath, "utf8");
    const lines = content.split(/\r?\n/);
    const messages = {};

    lines.forEach((line) => {
        if (!line || line.startsWith("#")) return;
        const match = line.match(/^([^=]+)=(.*)$/);
        if (match) {
            const key = match[1].trim();
            const value = match[2].trim();//.replace(/\\n/g, "\n");
            messages[key] = value;
        }
    });

    return messages;
};

// Récupérer tous les fichiers messages.properties et les transformer
fs.readdirSync(messagesPropertiesDir).forEach((file) => {
    const match = file.match(/^messages_?(\w*)\.properties$/);
    if (match) {
        const locale = match[1] || 'en';
        const filePath = path.join(messagesPropertiesDir, file);
        const messagesJson = parseProperties(filePath);

        // Fusionner avec les traductions personnalisées
        const mergedMessages = {
            ...messagesJson,
            ...(customTranslations[locale] || {}),
        };

        // Sauvegarde sous format JSON
        const outputPath = path.join(outputDir, `${locale}.json`);
        const jsonString = JSON.stringify(mergedMessages, null, 2);

        // Supprimer les doubles échappements (ex: \\uXXXX -> \uXXXX)
        const cleanedJsonString = jsonString.replace(/\\\\u([\dA-Fa-f]{4})/g, "\\u$1");

        // Convertir les séquences Unicode en caractères lisibles (ex: \u00E9 -> é)
        const decodedJsonString = cleanedJsonString.replace(/\\u([\dA-Fa-f]{4})/g, (match, grp) =>
            String.fromCharCode(parseInt(grp, 16))
        );

        // Sauvegarde du fichier JSON
        fs.writeFileSync(outputPath, decodedJsonString, "utf8");
        console.log(`Fichier ${file} converti : ${outputPath}`);
    }
});
