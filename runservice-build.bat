cd accounts-service

:: Delete old jar if it exists
del target\account-service.jar

:: Start Maven build
start /wait cmd /c mvn clean package

echo Waiting for build to complete...

:: Wait until the new jar is created
:waitForJar
if not exist target\accounts-0.0.1-SNAPSHOT.jar (
    timeout /t 2 >nul
    goto waitForJar
)

:: Rename the jar
rename target\accounts-0.0.1-SNAPSHOT.jar account-service.jar

:: Start the application
java -jar target\account-service.jar