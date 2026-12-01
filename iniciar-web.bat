@echo off
chcp 65001 >nul
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "MVN_BIN=C:\Program Files\NetBeans-24\netbeans\java\maven\bin\mvn.cmd"

echo Iniciando Frontend JSF (filmes-web) em http://localhost:8081/filmes-web/index.xhtml ...
call "%MVN_BIN%" -f "%~dp0filmes-web\pom.xml" -Pstandalone jetty:run
pause
