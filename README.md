<p align="center">
  <img src="./readme/StreetFighter2D.png" width="900" alt="Bannière du jeu StreetFighter 2D">
</p>
<h1 align="center">StreetFighter 2D</h1>
<p align="center">
  <em>Un jeu de combat 2D développé en Java/JavaFX avec sélection de personnages, arènes aléatoires et animations fluides.</em>
</p>
<p align="center">
  <img src="https://img.shields.io/badge/Java-21+-red.svg" alt="Java 21+"/>
  <img src="https://img.shields.io/badge/JavaFX-21+-blue.svg" alt="JavaFX 21+"/>
  <img src="https://img.shields.io/badge/Platform-Desktop-lightgrey.svg" alt="Desktop"/>
</p>

---

## 📚 Contexte du projet

Ce projet a été réalisé dans le cadre de notre formation à **EPITECH** en tant que projet de groupe. Il illustre nos compétences en programmation orientée objet, en développement d'interfaces graphiques et en gestion de projet collaborative.

---

## 👥 Équipe de développement

- **Thomas**
- **Ange-Marie**
- **Grégory**

---

## 🎮 Présentation du projet

**StreetFighter 2D** est un jeu de combat inspiré du célèbre Street Fighter. Deux personnages s'affrontent dans une arène jusqu'à ce que l'un d'eux atteigne 0 point de vie.

## GitHub Wiki

**-** Retrouvez l'histoire du jeu.
**-** Retrouvez également notre Game design.

### Caractéristiques principales

- **Mode 2 joueurs** : Combat en local contre un ami
- **Système de combat dynamique** : Coups classiques et capacités spéciales uniques
- **Arènes variées** : Sélection aléatoire des décors de combat
- **Animations fluides** : Expérience de jeu immersive

---

## 🥊 Les personnages

Le jeu propose **2 combattants** aux styles de combat uniques :

- **Akunamatata**
- **Chef-Li**

Chaque personnage dispose de :
- **Points de vie (PV)** spécifiques
- **D'énergie** pour permettre les attaques
- **Attaques de base** (coups rapides et puissants)
- **Capacités spéciales** uniques

---

## 🛠️ Technologies utilisées

| Technologie | Usage |
|------------|-------|
| **Java 21** | Logique du jeu et programmation orientée objet |
| **JavaFX 21** | Interface graphique et animations |
| **Maven** | Gestion des dépendances et build |
| **ChatGPT** | Génération des fonds d'arène |

---

## 🎯 Fonctionnement du jeu

### Déroulement d'une partie

1. **Menu principal** : Visualisation des commandes et sélection du mode de jeu (1 ou 2 joueurs)
2. **Sélection des personnages** : Chaque joueur choisit son combattant
3. **Compte à rebours** : Préparation au combat (3, 2, 1... Fight!)
4. **Combat** : Affrontement jusqu'à ce qu'un joueur atteigne 0 PV
5. **Écran de victoire** : Annonce du vainqueur

### Controllers

Les **déplacements des personnages** et leurs attaques sont paramétrables dans les options du jeu.

---

## 📦 Installation et lancement

### Prérequis

- **Java** 21 ou supérieur
- **JavaFX** 21 ou supérieur
- **Maven** 3.6 ou supérieur
- **Git**

### Installation de Maven (si nécessaire)

#### Ubuntu/Debian
```bash
sudo apt update
sudo apt install maven
mvn --version
```

### Installation du projet
```bash
# Cloner le dépôt
git clone https://github.com/EpitechMscProPromo2028/T-JAV-501-REN_8.git

# Naviguer dans le répertoire
cd street-fighter-2d

# Compiler le projet avec Maven
mvn clean package

# Lancer le jeu
java -jar target/street-fighter-2d-1.0.jar
```

## Lancer les tests unitaires du projet

```
Dans le dossier streetfighter2d

mvn test
```

## Lancement complet du projet !

Pour exécuter le projet StreetFighter 2D, un script a été prévu afin d’automatiser le processus complet.

**Ce script :**

- Exécute tous les tests unitaires via Maven.
- Si tous les tests réussissent, il démarre automatiquement le jeu.
- Si un ou plusieurs tests échouent, il affiche une erreur et le jeu ne se lance pas.

**Commande à utiliser :**

- Depuis le dossier streetfighter2d (là où se trouve le pom.xml), lancer :

```
./run.sh
```

## 📖 Documentation

### Générer et consulter la Javadoc

La documentation technique du code est générée automatiquement via Javadoc :
```bash
# Générer la Javadoc
mvn clean package javadoc:javadoc

# Consulter la documentation
firefox target/reports/apidocs/index.html &
```

La documentation sera accessible dans votre navigateur et présentera l'ensemble des classes, méthodes et leur utilisation.

---

## 📁 Structure du projet
```
street-fighter-2d/
├── src/
│   └── main/
│       ├── java/                   # Code source Java organisé
│       └── resources/              # Ressources du projet (images, sons, etc.)
│   └── test/
│       ├── java/                   # Intégralité des tests unitaires
│ 
├── target/
│   ├── reports/apidocs/           # Documentation Javadoc générée
│   └── street-fighter-2d-1.0.jar  # JAR exécutable
├── readme/                        # Ressources pour le README
├── pom.xml                        # Configuration Maven
└── README.md                      # Ce fichier
```

---

## 🎨 Captures d'écran

<p align="center">
  <img src="./readme/StreetFighter-Interface.png" width="900" alt="Menu du jeu StreetFighter 2D">
</p>

---

<p align="center">
  Développé avec ❤️ par l'équipe StreetFighter 2D | EPITECH Pré-MSC 2025-2026
</p>
