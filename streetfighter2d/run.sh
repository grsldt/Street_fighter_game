#!/bin/bash

echo "===== LANCEMENT DU JEU ====="
mvn test
TEST_RESULT=$?

if [ $TEST_RESULT -ne 0 ]; then
  echo "Tests échoués (code $TEST_RESULT) !"
  exit $TEST_RESULT
fi

echo "[JUnit] Tout est ok, lancement du jeu !"
mvn -q exec:java -Dexec.mainClass="com.streetfighter2d.App"

