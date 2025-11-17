#!/bin/bash

# Script de test pour le mode coopératif

echo "=================================================="
echo "  Test du Mode Coopératif - Génération de Maze"
echo "=================================================="
echo ""

cd /home/mano/IdeaProjects/I4_SAE3.3

echo "1. Compilation du projet..."
mvn clean compile -q

if [ $? -eq 0 ]; then
    echo "✓ Compilation réussie"
    echo ""

    echo "2. Exécution de la démonstration du labyrinthe coopératif..."
    echo ""
    mvn exec:java -Dexec.mainClass="fr.univlille.iut.s302.dysparus.domain.CoopMazeDemo" -q

    echo ""
    echo "3. Exécution des tests unitaires..."
    mvn test -Dtest=MazeCoopTest -q

    if [ $? -eq 0 ]; then
        echo "✓ Tests réussis"
    else
        echo "✗ Erreur dans les tests"
    fi
else
    echo "✗ Erreur de compilation"
    exit 1
fi

echo ""
echo "=================================================="
echo "  Fin des tests"
echo "=================================================="

