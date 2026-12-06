# Carcassonne en Java

Une application JavaFX permet de placer les tuiles, gérer les meeples et suivre les scores. Elle propose des vues joueur, arbitre et spectateur. Le moteur du dossier `replayer/` peut aussi afficher un plateau local, indépendamment de MySQL et du service multijoueur.

**Auteurs du projet** — Aissam Oulaarabi, Cédric Trinh, Aghiles Dehbi et Aymane Harriga.

## Essayer le plateau local

Il faut un JDK 17 ou ultérieur et le SDK JavaFX 21 adapté au système. Les commandes PowerShell suivantes se lancent depuis la racine du projet. Renseigner le chemin du répertoire `lib` du SDK installé sur sa machine.

```powershell
$env:PATH_TO_FX = Read-Host 'Dossier lib du SDK JavaFX'
$sources = (Get-ChildItem replayer/src/domain,replayer/src/ui -Recurse -Filter *.java).FullName
javac -encoding UTF-8 --module-path "$env:PATH_TO_FX" --add-modules javafx.controls -d out/replayer $sources
java --module-path "$env:PATH_TO_FX" --add-modules javafx.controls -cp out/replayer ui.BoardViewer
```

Le rendu géométrique fonctionne sans jeu d’images de tuiles. Pour utiliser ses propres images, définir `TILES_DIR` sur le dossier contenant `tile-a.png`, `tile-b.png`, etc.

## Application avec comptes et parties

1. Sur une **nouvelle base locale**, exécuter `database/setup.sql` avec un compte habilité à créer le schéma. Ce script crée `carcassonne_db` et ses tables. Créer un compte applicatif MySQL limité à cette base. Les profils de jeu se créent dans l’application.
2. Définir `DB_USER` et `DB_PASSWORD` dans l’environnement. Si nécessaire, définir `DB_URL` (par défaut `jdbc:mysql://127.0.0.1:3306/carcassonne_db`).
3. Installer MySQL Connector/J 8.2.0. Depuis la racine, dans la console où JavaFX et les variables SQL sont configurés, lancer le client.

```powershell
$env:MYSQL_JAR = Read-Host 'Chemin complet du JAR MySQL Connector/J'
Set-Location game-front
$sources = (Get-ChildItem . -Recurse -Filter *.java).FullName
javac -encoding UTF-8 --module-path "$env:PATH_TO_FX" --add-modules javafx.controls -cp "$env:MYSQL_JAR" -d ../out/client $sources
java --module-path "$env:PATH_TO_FX" --add-modules javafx.controls -cp "../out/client;$env:MYSQL_JAR" LoadingApp
```

Lancer le client depuis `game-front/` pour charger sa feuille de style et l’image d’accueil. Sur Linux ou macOS, le séparateur entre les éléments du classpath est `:`.

## Autres modules

- `lipo/` contient le prototype Swing, distinct du client JavaFX. Avec Maven, lancer `mvn compile exec:java` à la racine. Il utilise également les variables SQL.
- Le dossier `replayer/src/tests/` conserve les tests JUnit historiques. Certains appels de `GameTest` ciblent une ancienne version de l’API du jeu. La suite nécessite une mise à jour pour être exécutée intégralement.
- `recorder/` contient un client et un enregistreur Python. Depuis ce dossier, lancer `python -m pip install -r requirements.txt`, puis `python recorder.py --url ws://localhost:3000 --output session.txt` lorsqu’un réflecteur compatible est disponible.
- Le lobby JavaFX utilise `REFLECTOR_URL` (par défaut `ws://localhost:3000`). Le serveur de chat TCP de l’application utilise le port 9090. Le binaire de réflecteur d’origine n’est pas distribué dans cette édition.

Le nom du jeu, le visuel d’accueil et les éventuelles illustrations de tuiles ont des droits distincts du code. Leur redistribution reste à vérifier.

## Licence

La licence MIT couvre les contributions dont Aymane Harriga détient les droits. Les contributions des coauteurs, les supports de cours, les dépendances et les médias conservent leurs propres conditions. Avant redistribution, confirmer les droits des éléments tiers dont la licence reste indéterminée. [Texte de la licence MIT](LICENSE).
