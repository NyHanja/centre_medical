#!/bin/bash
# pour lancer producer et consumers (rabbit)

if [ ! -d build/classes ]; then
  echo "❌ build/classes introuvable : lance d'abord ./deploy.sh"
  exit 1
fi

CLASSPATH="build/classes:$(find lib -name '*.jar' | tr '\n' ':')"

java -Djava.awt.headless=true -cp "$CLASSPATH" "$@"