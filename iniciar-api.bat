@echo off
chcp 65001 >nul
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "MVN_BIN=C:\Program Files\NetBeans-24\netbeans\java\maven\bin\mvn.cmd"

echo Iniciando Backend Spring Boot (filmes-api) em http://localhost:8080/api/filmes ...
call "%MVN_BIN%" -f "%~dp0filmes-api\pom.xml" spring-boot:run
pause
