@echo off
rem Build this project with JDK 17 without touching the global JAVA_HOME.
rem Usage: mvn17 <any maven goal>, e.g.  mvn17 clean install
set "JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2022.3.1\jbr"
call "%~dp0mvnw.cmd" %*
