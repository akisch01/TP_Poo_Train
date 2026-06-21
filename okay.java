Voici une explication point par point de tout ce que nous avons implémenté pour la séance 2.
  C'est exactement le genre de raisonnement et de concepts (POO, mathématiques de base, et
  JavaFX) qu'il faut maîtriser pour un examen machine.

  1. La classe Itineraire (Composition / Agrégation)
  Le concept : Un itinéraire n'est rien d'autre qu'une suite ordonnée de rails. En POO, on
  traduit cela par une liste.
   * Ce qu'il faut retenir : Au lieu de stocker les segments un par un, on utilise une
     List<Segment>.
   * Sécurité des données (Encapsulation) : Dans le constructeur this.segments = new
     ArrayList<>(segments);, on fait une copie de la liste passée en paramètre. Pourquoi ?
     Pour éviter que quelqu'un qui modifie la liste en dehors de la classe ne modifie
     accidentellement l'itinéraire (c'est ce qu'on appelle la défense contre les références
     mutables).

  2. La classe Train et son déplacement (Le cœur de la logique)
  C'est la partie la plus importante sur le plan algorithmique. Le train doit savoir où il est
  et à quelle vitesse il va.

  A. Les attributs d'état :
   * segmentCourant : Sur quel rail se trouve-t-il actuellement ?
   * s : À quelle distance (en pixels) se trouve-t-il du début de ce segment ?
   * indexSegment : Quel est le numéro de son segment actuel dans la liste de l'itinéraire ?
   
   
   
   


Voici une explication point par point de tout ce que nous avons implémenté pour la séance 3,
  conçue pour t'aider à comprendre la logique et à réussir ton examen machine.

  1. Le Système de Réservation (Interfaces en Java)
  L'objectif : Empêcher deux trains de se trouver sur le même rail en même temps.
   * Création de l'interface Reservable : Une interface est comme un "contrat". Elle dit :
     "Tout objet qui veut être réservable doit avoir ces 4 méthodes".

   1     public interface Reservable {
   2         boolean reserver(String trainId);
   3         void liberer(String trainId);
   4         boolean estLibre();
   5         String reservePar();
   6     }
   * Implémentation dans Segment : On modifie la classe Segment pour qu'elle implémente ce
     contrat (implements Reservable). On y ajoute un attribut String reservePar.
       * La logique métier : Si le segment est libre (reservePar == null), on enregistre l'ID
         du train et on renvoie true. S'il est déjà pris par un autre train, on renvoie false.

  2. La classe Aiguillage (Héritage et Gestion d'état)
  L'objectif : Avoir un embranchement où la voie se sépare en deux.
   * L'Aiguillage hérite de Noeud (car il a des coordonnées X et Y).
   * Les attributs spécifiques : Il connaît sortie1 et sortie2, et surtout, il a une
     sortieActive (qui pointe vers l'une des deux sorties).
   * La méthode basculer() : C'est un simple interrupteur. Si la sortie active est la numéro
     1, elle devient la numéro 2, et vice versa.

  3. La classe Signal (Lecture d'état)
  L'objectif : Afficher un feu vert ou rouge.
   * Il hérite de Noeud et prend un Aiguillage en paramètre dans son constructeur.
   * Logique estVert() : Le signal ne stocke pas de couleur. Il calcule sa couleur à la volée.
     Il regarde la sortieActive de son aiguillage et demande si ce segment estLibre(). Si oui,
     le feu est vert, sinon il est rouge.

  4. L'algorithme de Sécurité dans Train.avancer(dt) (Le point le plus difficile)
  C'est ici que la majorité des points se jouent à l'examen. Le train ne doit plus avancer
  aveuglément.

  L'algorithme de franchissement d'un nœud :
  Quand le train arrive au bout de son segment (nouvellePosition >=
  segmentCourant.longueur()), il doit vérifier s'il a le droit d'aller sur le segment suivant.

   1. Vérification de la réservation :
      boolean passagePossible = suivant.reserver(this.id);
   2. Vérification de l'aiguillage :
      Si le passage est libre, on vérifie sur quel nœud on se trouve. Si c'est un Aiguillage,
  on regarde si la sortieActive correspond bien au segment où le train veut aller. Si
  l'aiguille est tournée dans le mauvais sens, passagePossible devient false (et on n'oublie
  pas de libérer le segment qu'on venait de réserver !).
   3. L'action (Le blocage vs Le passage) :

   1     if (passagePossible) {
   2         segmentCourant.liberer(this.id); // Je lâche le rail derrière moi
   3         segmentCourant = suivant;        // Je passe sur le nouveau
   4         // ... (mise à jour de la position)
   5     } else {
   6         s = L;   // Je suis bloqué ! Je m'arrête tout au bout du rail actuel
   7         return;  // Je sors de la méthode, j'attendrai la prochaine mise à jour
   8     }

  5. L'interactivité dans l'Interface Graphique (ReseauView)
  L'objectif : Pouvoir cliquer sur l'aiguillage pour le basculer.
   * On ajoute un écouteur d'événements sur le Canvas dans le constructeur de ReseauView :
      canvas.setOnMouseClicked(event -> { ... });
   * La logique de clic (Mathématiques) : Quand on clique, on récupère le X et Y de la souris.
     On fait une boucle sur tous les nœuds du réseau. Si on trouve un Aiguillage, on calcule
     la distance entre la souris et ce nœud avec le théorème de Pythagore (Math.sqrt(dx*dx +
     dy*dy)). Si la distance est petite (ex: < 15 pixels), ça veut dire qu'on a cliqué dessus
     ! On appelle alors basculer() et on redessine l'écran (redraw()).

  6. Le rendu conditionnel (Dessiner différemment selon l'état)
  Dans la méthode redraw(), il faut montrer à l'utilisateur où va l'aiguillage.
   * Les voies inactives : Avant de dessiner un rail, on vérifie s'il est rattaché à un
     aiguillage mais qu'il n'est pas la sortie active. Si c'est le cas, on le dessine en gris
     et en pointillés (g.setLineDashes(5)).
   * Le texte d'information : J'ai ajouté à côté de chaque train le mot (OK) pour confirmer
     visuellement qu'il a bien réussi à réserver le rail sur lequel il roule.

  Ce que l'examinateur va chercher à évaluer :
   1. Comprends-tu comment utiliser une interface pour forcer des comportements ?
   2. Sais-tu gérer un état de blocage (le train s'arrête en fin de segment et n'avance plus)
      ?
   3. Sais-tu capter un clic de souris dans JavaFX et modifier le modèle en conséquence ?


  B. La méthode avancer(double dt) (Robustesse) :
  Le paramètre dt (delta time) est le temps écoulé en secondes (ex: 0.016s pour 60 images par
  seconde).
   * La formule de base : Distance = Vitesse × Temps. Donc, on fait avancer le train de s +=
     vitesse * dt.
   * La difficulté (Le cas critique) : Que se passe-t-il si le dt est très grand ou si le
     segment est tout petit ? Le train pourrait franchir 2 ou 3 gares d'un coup en une seule
     mise à jour.
   * La solution (Boucle while) :

    1     // Tant que ma position (s) dépasse la longueur du rail actuel...
    2     while (segmentCourant != null && s >= segmentCourant.longueur()) {
    3         // 1. Je retire la longueur du rail de mon 's' (le "reste" à parcourir)
    4         s -= segmentCourant.longueur();
    5         // 2. Je passe au rail suivant
    6         indexSegment++;
    7         // 3. Je vérifie si je suis arrivé à la fin
    8         if (indexSegment < itineraire.getSegments().size()) {
    9             segmentCourant = itineraire.getSegments().get(indexSegment);
   10         } else {
   11             segmentCourant = null; // Fin du voyage !
   12         }
   13     }
      À retenir pour l'examen : Toujours utiliser un while (et non un if) quand un objet
  physique peut franchir plusieurs limites en un seul calcul.

  3. La séparation Modèle / Moteur / Vue
   * Modèle (Train, Reseau) : Stocke les données.
   * SimulationEngine (step(dt)) : C'est lui qui fait le calcul physique. Il boucle sur tous
     les trains du réseau et appelle train.avancer(dt). Il ne connaît rien de l'interface
     graphique. C'est crucial : on peut tester le moteur dans la console sans lancer JavaFX.
   * Vue (ReseauView) : Elle ne calcule pas les collisions ou la vitesse, elle se contente de
     dessiner l'état actuel du modèle.

  4. L'interface graphique JavaFX (Ce qu'il faut savoir coder)

  A. La Boucle d'Animation (AnimationTimer dans MainApp) :
  C'est le "battement de cœur" de l'application. JavaFX appelle la méthode handle(long now)
  environ 60 fois par seconde.
   * now est le temps actuel en nanosecondes.
   * On calcule dt en faisant (now - lastUpdate) / 1_000_000_000.0.
   * À chaque tour : engine.step(dt) (calcul mathématique) -> view.redraw() (mise à jour de
     l'écran).

  B. Le dessin (Canvas et GraphicsContext dans ReseauView) :
   * Le Canvas : C'est votre toile de peinture.
   * Le GraphicsContext (g) : C'est votre pinceau (g.strokeLine, g.fillOval, g.drawImage). À
     chaque redraw(), on efface tout (g.clearRect) et on redessine tout à la nouvelle
     position. C'est l'illusion du mouvement.

  C. Les Mathématiques de l'affichage (Interpolation Linéaire) :
  Le train connaît s (sa distance en pixels sur la ligne), mais JavaFX a besoin de coordonnées
  cartésiennes (x, y) sur l'écran pour le dessiner.
   * On calcule le pourcentage d'avancement u (entre 0.0 et 1.0) : double u = s /
     longueurSegment; (ex: 0.5 = au milieu).
   * On calcule le X et le Y finaux avec la formule de l'interpolation :

   1     double x = xA * (1 - u) + xB * u;
   2     double y = yA * (1 - u) + yB * u;
      À retenir : Cette formule est un classique. Si u=0, le résultat est xA. Si u=1, le
  résultat est xB. Si u=0.5, c'est la moyenne.

  D. Les Ressources (Images) :
  Pour afficher la loco.png, on ne met jamais de chemin C:\... car le code planterait sur un
  autre PC.
   * On met les images dans src/main/resources/images/.
   * On utilise getClass().getResourceAsStream("/images/loco.png"). Gradle inclut ce dossier
     dans le programme final, et Java sait comment le trouver, peu importe le système
     d'exploitation.

  En résumé pour votre examen : Maîtrisez bien la boucle while de déplacement pour gérer le
  temps, sachez expliquer la séparation entre le SimulationEngine et ReseauView, et comprenez
  le principe de calcul des coordonnées (x,y) via l'interpolation linéaire u.


