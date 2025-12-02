@echo off
echo Generating new JWT RSA keys...
echo =============================

cd /d d:\boudaMedCmp\Bouda_med

echo Compiling KeyRegenerator...
javac src/main/java/bouda/med/company/config/security/KeyRegenerator.java

if %ERRORLEVEL% NEQ 0 (
    echo Error compiling KeyRegenerator.java
    exit /b %ERRORLEVEL%
)

echo Running KeyRegenerator...
java -cp src/main/java bouda.med.company.config.security.KeyRegenerator

if %ERRORLEVEL% NEQ 0 (
    echo Error running KeyRegenerator
    exit /b %ERRORLEVEL%
)

echo.
echo Keys generated successfully!
echo Check the output above and update your application.properties file.
echo A new_jwt_keys.properties file has also been created with the new keys.
pause