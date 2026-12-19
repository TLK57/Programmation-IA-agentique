# A-1

Le jeu est implémenté avec la logique séparée de l’affichage, le niveau et ses objectifs, les échanges, les alignements, les cascades, le score, les menus et 12 tests unitaires. Les versions imposées et la configuration Gradle sont inchangées. `jvmTest` réussit et `runJvm` ouvre la fenêtre « Candy Crush ».

J’ai conservé les ressources du thème donuts et prévu l’injection d’une réserve déterministe pour les tests. **Écarts restants :** la chute, le remplissage et les vagues suivantes ne sont pas animés ; les textes flottants de points et de multiplicateur manquent ; la musique ne boucle pas entre les deux pistes ; les états de survol et de clic des boutons ne sont pas tous reproduits. Le README les signale.

# Relance 1

Le cahier des charges est maintenant couvert : résolution des cascades animée, glisser déclenché au seuil d’une case, score et multiplicateurs affichés, sons et musiques en alternance, et états de boutons intégrés. Le README et les tests ont été complétés, sans modifier les versions ni la configuration Gradle.

Vérifications réussies : `jvmTest` passe et `runJvm` ouvre la fenêtre du jeu. Seule réserve : le contrôle tactile n’a pas pu être vérifié sur un appareil, bien qu’il utilise les mêmes événements que la souris.
