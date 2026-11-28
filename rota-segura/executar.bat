@echo off
rem Compila e executa o Rota Segura (Windows). Requer JDK 17+ e o jar do SQLite em lib\.
cd /d "%~dp0"
if not exist lib\sqlite-jdbc-*.jar (
  echo Falta o driver JDBC. Baixe sqlite-jdbc-3.41.2.2.jar para a pasta lib\ ^(veja o README^).
  exit /b 1
)
if not exist out mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
del fontes.txt
java -cp "out;sql;lib\*" rotasegura.Main %*
