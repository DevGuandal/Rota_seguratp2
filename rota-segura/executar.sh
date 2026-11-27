#!/usr/bin/env bash
# Compila e executa o Rota Segura (Linux/macOS). Requer JDK 17+ e o jar do SQLite em lib/.
set -e
cd "$(dirname "$0")"
if ! ls lib/sqlite-jdbc-*.jar >/dev/null 2>&1; then
  echo "Falta o driver JDBC. Baixe sqlite-jdbc-3.41.2.2.jar para a pasta lib/ (veja o README)."; exit 1
fi
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp "out:sql:lib/*" rotasegura.Main "$@"
