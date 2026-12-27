@echo off
setlocal
pushd "%~dp0Server" || exit /b 1

set "JAVA=java.exe"
if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
set "JAR=target\Server-1.0.0-jar-with-dependencies.jar"

if not exist "%JAR%" (
    echo building jar
    call mvnw.cmd package -DskipTests
    if errorlevel 1 goto failed
)

"%JAVA%" -Xms512m -Xmx2g -jar "%JAR%" %*
if errorlevel 1 goto failed
popd
exit /b 0

:failed
popd
echo server failed to build or run
pause
exit /b 1
