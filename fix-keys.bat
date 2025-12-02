@echo off
echo Generating new JWT RSA keys...
echo =============================

cd /d d:\boudaMedCmp\Bouda_med

echo Compiling FixKeys...
javac src/main/java/bouda/med/company/config/security/FixKeys.java

if %ERRORLEVEL% NEQ 0 (
    echo Error compiling FixKeys.java
    exit /b %ERRORLEVEL%
)

echo Running FixKeys...
java -cp src/main/java bouda.med.company.config.security.FixKeys

if %ERRORLEVEL% NEQ 0 (
    echo Error running FixKeys
    exit /b %ERRORLEVEL%
)

echo.
echo Keys generated successfully!
echo Please update your application.properties file with the new keys shown above.
pause