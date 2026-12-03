# Restaurant Java

Application console de prise de commandes. Les articles et leurs prix sont lus dans MariaDB, le programme calcule le total des menus et enregistre la commande avec ses détails. Un récapitulatif est ensuite ajouté à `order.txt` dans le répertoire de lancement.

## Prérequis

- JDK 8 ou plus récent.
- MariaDB en local et son client en ligne de commande.
- [MariaDB Connector/J](https://mariadb.com/kb/en/about-mariadb-connector-j/) : placez le pilote dans `lib/mariadb-java-client.jar`.

## Préparer une base de démonstration

Créez une base **vide et dédiée** (par exemple `restaurant_demo`) depuis une instance MariaDB locale. Le script [db/setup-demo.sql](db/setup-demo.sql) n'est pas une migration pour une base existante. Il crée les tables attendues par les DAO et ajoute des articles pour les cinq catégories, dont une option à 0 € dans chacune. Le relancer dans la même base de démonstration ne duplique pas le catalogue et ne remplace pas les prix existants.

Depuis la racine, importez le script avec votre compte local autorisé à initialiser cette base :

```bash
mariadb --host=127.0.0.1 --user=admin_local --password --default-character-set=utf8mb4 restaurant_demo --execute="SOURCE db/setup-demo.sql"
```

Utilisez un compte applicatif distinct, limité à cette base de démonstration, avec les droits `SELECT` et `INSERT`. Renseignez les variables d'environnement suivantes dans le terminal ou les paramètres d'exécution de l'IDE :

| Variable | Valeur |
|---|---|
| `RESTAURANT_DB_URL` | `jdbc:mariadb://127.0.0.1:3306/restaurant_demo` pour une instance locale standard |
| `RESTAURANT_DB_USER` | Nom de votre compte applicatif local |
| `RESTAURANT_DB_PASSWORD` | Mot de passe local de ce compte, fourni hors du dépôt |

## Compiler et lancer

Sous Linux ou macOS :

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
mkdir -p runtime
cd runtime
java -cp "../out:../lib/mariadb-java-client.jar" main.MainMenu
```

Sous Windows PowerShell :

```powershell
$sources = Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
New-Item -ItemType Directory -Force runtime | Out-Null
Set-Location runtime
java -cp "../out;../lib/mariadb-java-client.jar" main.MainMenu
```

Le lancement depuis `runtime/` évite de modifier l'exemple `order.txt` suivi à la racine du dépôt.

## Vérifier la démonstration

Dans une base fraîche, saisissez `1` pour le nombre de menus, puis choisissez la première option dans chacune des cinq catégories. La commande doit totaliser **23 €** et produire une ligne dans `orders`, une ligne dans `order_details` et un récapitulatif dans `runtime/order.txt`. Les secondes options permettent d'omettre des éléments sans augmenter le total.

La numérotation est prévue pour lancer les commandes depuis une seule console de démonstration. La base et le récapitulatif local ne constituent pas une configuration de production.
