#!/bin/bash

echo "Generating new JWT RSA keys..."
echo "============================="

cd d:\boudaMedCmp\Bouda_med

echo "Compiling KeyRegenerator..."
javac src/main/java/bouda/med/company/config/security/KeyRegenerator.java

if [ $? -ne 0 ]; then
    echo "Error compiling KeyRegenerator.java"
    exit 1
fi

echo "Running KeyRegenerator..."
java -cp src/main/java bouda.med.company.config.security.KeyRegenerator

if [ $? -ne 0 ]; then
    echo "Error running KeyRegenerator"
    exit 1
fi

echo ""
echo "Keys generated successfully!"
echo "Check the output above and update your application.properties file."
echo "A new_jwt_keys.properties file has also been created with the new keys."