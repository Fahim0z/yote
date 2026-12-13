CNAM – DEUST IOSI, parcours Technicien Développement, Sécurité et Exploitation
Programmation orientée objet – USAL7M

# Le jeu du Yoté

Rapport de projet – réalisé seul par **Fahim KHAN** – décembre 2026

## 1. Présentation du projet

Ce projet consiste à développer en Java le jeu du Yoté, avec une interface graphique réalisée en Swing. Deux joueurs humains s'affrontent sur un plateau de 6 lignes et 5 colonnes. Chacun dispose de 12 pions, placés au départ dans sa réserve.

À chaque tour, le joueur a trois possibilités. Il peut poser un pion de sa réserve sur une case vide, déplacer l'un de ses pions d'une case horizontalement ou verticalement, ou capturer un pion adverse en sautant par-dessus. Une capture donne droit à un second pion adverse, pris sur le plateau ou dans la réserve. Le joueur qui n'a plus de pions perd la partie.

J'ai conservé l'architecture proposée dans l'énoncé. Mon travail a surtout porté sur les méthodes qui mettent en œuvre les règles du jeu.

## 2. Périmètre du programme

Le programme permet de jouer une partie complète. Le tableau suivant récapitule les fonctionnalités réalisées.

| Fonctionnalité | Comportement |
|---|---|
| Tour de jeu | Les blancs jouent en premier, puis les joueurs alternent. Chaque joueur ne peut sélectionner que ses propres pions. La case de départ sélectionnée est encadrée en rouge. |
| Pose d'un pion | Un pion de la réserve peut être posé sur toute case vide du plateau. |
| Déplacement | Un pion se déplace d'une case vers le haut, le bas, la gauche ou la droite, à condition que la case d'arrivée soit libre. Les déplacements en diagonale ou de plus d'une case sont refusés. |
| Prise | Un pion saute par-dessus un pion adverse voisin, horizontalement ou verticalement, et se pose sur la case libre située derrière. Le pion sauté est retiré du plateau et le compteur de l'adversaire est décrémenté. |
| Second pion pris | Après une prise, le joueur désigne un second pion adverse, sur le plateau ou dans la réserve. Ce pion est retiré, puis la main passe à l'adversaire. |
| Scores | Le nombre de pions restants de chaque joueur est affiché en bas de la fenêtre et mis à jour après chaque prise. |
| Annuler | Ce bouton annule le dernier coup joué, qu'il s'agisse d'un déplacement ou d'une pose. Le pion retrouve sa position et le joueur reprend la main. Un seul coup peut être annulé. |
| Réinitialiser | Ce bouton vide le plateau, remplit les deux réserves, remet les compteurs à 12 et rend la main aux blancs. |
| Fin de partie | Lorsqu'un joueur n'a plus de pions, une boîte de dialogue désigne le gagnant et propose de recommencer ou de quitter le jeu. |

Le programme se lance par la classe `Yote`, depuis le dossier qui contient `source_projet`. En effet, les images des pions sont chargées à partir du chemin relatif `source_projet/Icones/`.

## 3. Architecture des classes

Le programme comporte 7 classes. Chaque case du jeu est un bouton. Lorsqu'un joueur clique sur une case, la méthode `actionPerformed` de cette case s'exécute et fait appel à la classe `Plateau`, qui regroupe les règles du jeu. Celle-ci indique si le coup est autorisé, puis l'exécute. Les données partagées entre les classes, comme le joueur courant, l'état du jeu, les cases sélectionnées et les compteurs de pions, sont stockées dans des variables statiques de la classe `Yote`.

| Classe | Classe mère | Rôle |
|---|---|---|
| `CouleurPion` | (énumération) | Définit les deux couleurs possibles, `blanc` et `noir`. |
| `Pion` | – | Représente un pion, avec sa couleur et ses amplitudes de déplacement (`mvt` = 1) et de prise (`mvtPrise` = 2). Elle fournit un constructeur et des accesseurs. |
| `Case` | `JButton` | Représente une case du plateau ou d'une réserve (`typeCase` vaut 0 ou 1). Elle connaît ses coordonnées et le pion qui l'occupe, qui vaut `null` si la case est vide. La méthode `setPion` met également à jour l'image affichée, et `actionPerformed` traite les clics selon l'état du jeu. |
| `Plateau` | `JPanel` | Contient le tableau de 6 × 5 cases et l'ensemble des règles : vérification des déplacements et des prises, exécution des coups, annulation et réinitialisation. |
| `StockPion` | `JPanel` | Représente la réserve d'un joueur, composée de 6 × 2 cases contenant au départ ses 12 pions. |
| `Fenetre` | `JFrame` | Constitue la fenêtre principale. Elle affiche les boutons Annuler et Réinitialiser en haut, les réserves et le plateau au centre, et les scores en bas. |
| `Yote` | – | Regroupe les variables globales du jeu et la méthode `main`, qui crée et affiche la fenêtre. |

### Les états du jeu

La variable `Yote.etat` indique l'action attendue du joueur, conformément au graphe d'états fourni dans l'énoncé.

- **État 0** : le jeu attend la sélection d'une case de départ occupée par un pion du joueur courant.
- **État 1** : le jeu attend une case d'arrivée. Si le coup est valide, il est joué. Si le joueur sélectionne un autre de ses pions, celui-ci devient la nouvelle case de départ.
- **État 2** : après une prise, le jeu attend la sélection du second pion adverse à retirer.

### Les méthodes de la classe Plateau

| Méthode | Rôle |
|---|---|
| `isIn(Case c)` | Vérifie que la case appartient au plateau, en la comparant à chacune des cases du tableau. |
| `verifieDeplacementHor` / `Vert` | Vérifient que la case d'arrivée se trouve sur la même ligne (ou la même colonne) que la case de départ, à une distance de 1. |
| `verifieDeplacementHorPrise` / `VertPrise` | Vérifient que la case d'arrivée se trouve à une distance de 2 sur la même ligne (ou colonne), qu'elle est libre, et que la case intermédiaire contient un pion adverse. |
| `coupValide` | Renvoie 1 pour un déplacement valide vers une case libre, 2 pour une prise valide et 0 dans les autres cas. |
| `casePrise` | Renvoie la case située entre la case de départ et la case d'arrivée, qui contient le pion capturé. |
| `jouerCoup` | Déplace le pion, retire l'encadrement, active le bouton Annuler, change de joueur et revient à l'état 0. |
| `jouerCoupPrise` | Déplace le pion, retire le pion sauté, décrémente le compteur de l'adversaire et passe à l'état 2, sans changer de joueur. |
| `annulerCoup` | Replace le pion sur sa case de départ, rend la main au joueur précédent et désactive le bouton Annuler. |
| `reinitialiser` | Vide le plateau, remplit les réserves, remet les compteurs à 12 et rend la main aux blancs. |

## 4. Choix de conception

**La méthode `coupValide`.** L'énoncé propose une méthode `deplacementValide` qui renvoie un booléen. J'ai préféré une méthode `coupValide` qui renvoie un entier (0, 1 ou 2). La classe `Case` a en effet besoin de distinguer un déplacement simple d'une prise, afin d'appeler `jouerCoup` ou `jouerCoupPrise`. Pour cette raison, ces deux méthodes ne renvoient pas de valeur : elles ne sont appelées qu'après la vérification du coup.

**La recherche de la case intermédiaire.** Lors d'une prise, le pion sauté se trouve à une case de la case de départ, en direction de la case d'arrivée. Je compare les coordonnées des deux cases pour déterminer s'il faut ajouter ou retirer 1, puis je récupère la case correspondante dans le tableau `monPlateau`. Ce calcul est utilisé dans les deux méthodes de vérification de prise ainsi que dans `casePrise`.

**Les distances de déplacement.** Les distances 1 et 2 sont inscrites directement dans les méthodes de vérification. Je n'ai pas utilisé les attributs `mvt` et `mvtPrise` de la classe `Pion`, car leurs valeurs sont identiques pour tous les pions.

**Le remplissage des réserves.** Le tableau de cases d'une réserve est un attribut privé de la classe `StockPion`. Pour le remplir dans `reinitialiser` sans ajouter de méthode, j'accède aux cases par `getComponent(i)`. Cette méthode est héritée de `JPanel`, et les 12 cases ont été ajoutées au panneau par le constructeur de `StockPion`.

**L'affichage des pions.** J'ai remplacé les images d'origine par des jetons ronds et unis, blanc cassé pour un joueur et noir pour l'autre, afin d'obtenir une interface sobre. Dans le même esprit, le fond de la fenêtre est gris anthracite et les scores sont écrits en clair. Les images d'origine n'étaient pas carrées et apparaissaient tronquées dans les petites cases des réserves. Dans `setPion`, j'adapte donc la taille de l'image à celle de la case, à 90 pixels sur le plateau et 45 pixels dans les réserves.

**L'encadrement des cases.** La bordure `Yote.empty`, utilisée pour retirer l'encadrement rouge, correspond à la bordure par défaut des boutons. La case retrouve ainsi son apparence d'origine.

## 5. Limites du programme

**Annulation d'une prise.** L'annulation fonctionne pour un déplacement ou une pose. Dans le cas d'une prise, le pion qui a sauté revient à sa place, mais les deux pions capturés ne sont pas restitués et les compteurs ne sont pas rétablis.

**Nouvelle partie en fin de jeu.** Lorsque le joueur choisit « Recommencer » dans la boîte de fin de partie, le jeu est bien réinitialisé. Cependant, les instructions de la classe `Case` exécutées ensuite rendent la main au joueur perdant au lieu des blancs, et laissent le bouton Annuler actif. Ce problème ne se produit pas avec le bouton Réinitialiser.

**Défaite par blocage.** Conformément à l'énoncé, seule la perte de tous les pions met fin à la partie. Un joueur qui ne peut plus déplacer aucun pion ne perd donc pas automatiquement.

**Lancement du programme.** Les images étant chargées à partir d'un chemin relatif, le programme doit être lancé depuis le dossier qui contient `source_projet`. Dans le cas contraire, les pions s'affichent sans image.

## 6. Tests réalisés

| Scénario | Résultat |
|---|---|
| Pose d'un pion de chaque couleur, alternance des tours, pose refusée sur une case occupée ou pendant le tour de l'adversaire | Conforme |
| Déplacements dans les quatre directions ; refus de la diagonale et d'un déplacement de deux cases sans pion intermédiaire | Conforme |
| Prise horizontale et prise verticale (y compris vers le haut depuis la dernière ligne), suivies du retrait d'un second pion dans la réserve | Conforme |
| Refus d'un saut au-dessus de son propre pion | Conforme |
| Annulation après un déplacement et après une pose | Conforme |
| Réinitialisation en cours de partie | Conforme |
| Fin de partie (compteurs abaissés temporairement pour accélérer le test) | Boîte de fin affichée ; après « Recommencer », voir la limite décrite plus haut |

## 7. Conclusion

Ce projet m'a permis d'aborder la programmation orientée objet en Java dans son ensemble, à travers une application concrète. J'ai mis en pratique les notions fondamentales du langage : la définition de classes et de leurs attributs, les constructeurs, les accesseurs et modificateurs, ainsi que la gestion des événements avec `actionPerformed`.

La principale difficulté a été de faire fonctionner ensemble les différentes méthodes et les différentes classes du programme. Chaque classe a un rôle précis, mais un simple clic sur une case met en jeu plusieurs d'entre elles : la case transmet l'action au plateau, qui vérifie le coup, l'exécute et met à jour les variables partagées de la classe `Yote`. Comprendre ce cheminement, et l'ordre dans lequel les méthodes doivent s'appeler, a été déterminant pour obtenir un jeu cohérent.

Plusieurs améliorations seraient envisageables. La première serait d'ajouter un adversaire contrôlé par l'ordinateur, afin de pouvoir jouer seul. Le système de jeu pourrait également être complété, notamment pour annuler une prise ou déclarer la défaite d'un joueur bloqué. Enfin, l'interface pourrait offrir davantage de personnalisation, par exemple dans le choix des pions et de l'apparence du plateau.
