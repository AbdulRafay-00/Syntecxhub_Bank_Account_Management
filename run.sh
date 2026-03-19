#!/bin/bash
echo "============================================"
echo " Bank Account Management System - Builder"
echo "============================================"

# Create output directory
mkdir -p out

# Compile all Java files
echo "Compiling Java source files..."
javac -sourcepath src -d out \
  src/bank/model/AccountType.java \
  src/bank/model/TransactionType.java \
  src/bank/model/Transaction.java \
  src/bank/model/Account.java \
  src/bank/util/InputValidator.java \
  src/bank/service/BankService.java \
  src/main/BankApp.java

if [ $? -ne 0 ]; then
  echo ""
  echo "[ERROR] Compilation failed. Ensure Java JDK is installed."
  exit 1
fi

echo "Compilation successful!"
echo ""
echo "Starting the application..."
echo "============================================"
echo ""

java -cp out main.BankApp
