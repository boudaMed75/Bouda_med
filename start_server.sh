#!/bin/bash

# S'assurer que le wrapper Maven est exécutable
chmod +x mvnw

echo "Construction de l'application..."
./mvnw clean package

if [ $? -eq 0 ]; then
    echo "Construction réussie. Démarrage du serveur..."

    # Lancer l'application en arrière-plan et rediriger la sortie vers server.log
    java -jar target/company-0.0.1-SNAPSHOT.jar > server.log 2>&1 &

    # Sauvegarder le PID pour pouvoir l'arrêter plus tard
    echo $! > server.pid

    echo "Serveur lancé en arrière-plan (PID: $(cat server.pid))."
    echo "Vous pouvez consulter les logs avec la commande : tail -f server.log"
else
    echo "Échec de la construction. Le serveur n'a pas été démarré."
    exit 1
fi
