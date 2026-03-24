#!/bin/bash

if [ -f server.pid ]; then
    PID=$(cat server.pid)
    if ps -p $PID > /dev/null; then
        echo "Arrêt du serveur (PID: $PID)..."
        kill $PID
        rm server.pid
        echo "Serveur arrêté."
    else
        echo "Le processus $PID n'existe plus. Suppression du fichier PID."
        rm server.pid
    fi
else
    echo "Fichier server.pid non trouvé."
    echo "Recherche et arrêt des processus Java/Spring Boot..."
    # Tenter de trouver le processus par le nom
    pkill -f "spring-boot:run" || echo "Aucun processus spring-boot trouver via pkill."
    echo "Commandes d'arrêt envoyées."
fi
