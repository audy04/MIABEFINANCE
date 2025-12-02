@echo off
echo ========================================
echo Build de production - MiabeFinance
echo ========================================
echo.

echo Nettoyage des anciens builds...
call mvnw clean

echo.
echo Build de l'application avec le profil production...
call mvnw package -Pprod -DskipTests

echo.
if %ERRORLEVEL% EQU 0 (
    echo ========================================
    echo Build réussi !
    echo Le fichier JAR est dans : target\
    echo ========================================
) else (
    echo ========================================
    echo ERREUR lors du build !
    echo ========================================
    exit /b 1
)

echo.
pause
