# The Fridge Door

<img src="docs/icon.png" alt="" width="96" align="right">

Un widget d'agenda Android, simple : **tes événements et tes tâches à venir, jour par jour**,
comme la page aimantée sur la porte du frigo.

Il remplace [Todo Agenda](https://github.com/andstatus/todoagenda) pour un usage précis :
quelques agendas (synchronisés par DAVx5, par exemple), une liste de tâches Tasks.org,
une liste qui défile. Le code est réécrit à neuf, bien plus petit ; seuls les réglages utiles sont
gardés, et ceux de Todo Agenda **s'importent** directement.

## Ce qu'il affiche

| | |
|---|---|
| **Sources** | agendas du téléphone (anniversaires compris, s'ils sont dans un agenda) ; listes de tâches de Tasks.org |
| **Liste** | dates en en-tête (« SATURDAY, FEBRUARY 6, 2027 », format libre), journées entières d'abord, puis par heure |
| **Éléments** | couleur de l'agenda (barre, pastille ou symbole coloré), symbole (un caractère) par agenda ou liste, titre, heure de début et de fin, lieu, « in 2 days », « Day 2/3 » sur plusieurs jours |
| **Tâches** | à leur échéance ; en retard : aujourd'hui ; sans date : tout en haut, au-dessus de la date du jour |
| **Toucher** | un événement l'ouvre dans l'agenda, une tâche dans Tasks.org, une date ouvre ce jour dans l'agenda |
| **Mise à jour** | dès qu'un agenda change, toutes les N minutes, et juste après minuit |

## Réglages (par widget)

Sources, nombre de jours, fréquence de mise à jour ; dates en en-tête (format, majuscules, trait,
langue du widget) ; heure de fin, lieu, délai, titres sur plusieurs lignes, événements terminés,
« (end of list) » ; taille du texte et couleurs (texte, dates, fond et son opacité, événement en cours) ;
marque de la couleur de l'agenda (barre et son épaisseur, pastille, symbole coloré).

### Symboles

Chaque agenda et chaque liste de tâches peut avoir un symbole : un caractère de police
(● ★ ♥ ✓ ☐ ✈ ♪…, une palette de 60, ou n'importe quel caractère tapé). Il prend la couleur du
texte ou celle de son agenda ou de sa liste (réglage « Symbols in the color of their calendar or
list », activé par défaut ; toujours avec la marque « symbole »), et s'affiche toujours en version
texte, jamais en emoji couleur. Un symbole remplace l'emoji écrit en tête des titres de son agenda :
« 🎂 Mike (1980) » devient « ★ Mike (1980) ».

### Format des dates

Lettres de java.time : `EEEE` jour de la semaine, `EEE` jour court, `d` jour du mois, `MMMM` mois,
`MMM` mois court, `yyyy` année, `'texte'` tel quel. En plus, comme dans Todo Agenda :
`BBB` = Today / Tomorrow / Yesterday (sinon rien), `b` = nombre de jours depuis aujourd'hui.

| Modèle | Résultat |
|---|---|
| `EEEE, MMMM d, yyyy` (majuscules) | SATURDAY, FEBRUARY 6, 2027 |
| `BBB, EEEE d MMMM` | Today, Saturday 6 February |
| `EEE d MMM` | Sat 6 Feb |

### Import depuis Todo Agenda

Dans Todo Agenda : réglages du widget › sauvegarder les réglages (fichier `.json`).
Dans The Fridge Door : réglages du widget › « Import Todo Agenda settings… ». Les agendas et les
listes sont retrouvés par leur identifiant, sinon par leur nom et leur compte ; ceux qui manquent
sont signalés. Mieux vaut autoriser l'accès aux agendas et à Tasks.org avant d'importer.

## Installer

1. Sur le téléphone, ouvrir **[Releases → latest](../../releases/tag/latest)** et toucher `TheFridgeDoor.apk`.
2. Appui long sur l'accueil › Widgets › The Fridge Door. Les réglages s'ouvrent : autoriser l'accès
   aux agendas (et à Tasks.org), importer les réglages de Todo Agenda si besoin, puis « Save ».

Chaque push sur `main` lance les tests, compile l'APK (GitHub Actions), publie une version
numérotée (`vX.Y.N`, préfixe dans `gradle.properties`) et met à jour `latest`.

### Clé de signature

Secrets GitHub Actions : `KEYSTORE_BASE64` (le `.jks` en base64) et `KEYSTORE_PASSWORD`.
`KEY_ALIAS` est facultatif (sans lui, la première clé du fichier). Sans ces secrets, l'APK est
signé avec une clé de debug et rien n'est publié.

## Organisation du code

```
app/src/main/java/fr/auborddulit/fridgedoor/
├─ format/    DatePattern : format libre des dates ; CharSymbols : symboles (testés)
├─ agenda/    AgendaBuilder : événements et tâches → lignes du widget ; TimeUntil, Titles (testés)
├─ data/      WidgetConfig (réglages d'un widget, JSON, testé), ConfigStore
├─ sources/   CalendarSource (agendas d'Android), TasksOrgSource (Tasks.org)
├─ widget/    AgendaWidget, Renderer (mise en forme), Scheduler (mises à jour), OpenActivity (relais)
├─ settings/  ConfigActivity (réglages), TodoAgendaImport (testé), ColorPickerDialog, SymbolPickerDialog
└─ MainActivity
```

Les tests JVM (`app/src/test`) couvrent le format des dates, le rangement de l'agenda (journées
entières, plusieurs jours, fuseaux, tâches), les réglages, l'import d'une vraie sauvegarde de Todo
Agenda (anonymisée) et les traductions.

## Langues / Translations

The Fridge Door est en **anglais** (langue par défaut) et en **français**. Le widget a sa propre
langue (réglage « Widget language ») : par défaut l'anglais, même sur un téléphone en français.

### Translating The Fridge Door

All texts live in `app/src/main/res/values/strings.xml` (English, the reference) and
`app/src/main/res/values-<lang>/strings.xml` (one per translation). To add a language:

1. Copy `values/strings.xml` to `values-<lang>/strings.xml` and translate every text (not `app_name`).
2. Keep the placeholders (`%1$s`, `%1$d`, `%d`, `%%`) and escape apostrophes (`\'`).
3. Add the language to `app/src/main/res/xml/locales_config.xml`, and to the widget languages in
   `settings/ConfigActivity.kt` (`languages`).
4. Open a pull request: `TranslationsTest` checks that every text exists with the same placeholders.

## Licence

GPL-3.0, voir [LICENSE](LICENSE). Inspiré de Todo Agenda (Apache-2.0), sans en reprendre le code.
