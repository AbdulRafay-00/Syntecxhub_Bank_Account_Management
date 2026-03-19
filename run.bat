@echo off
echo ============================================
echo  Bank Account Management System - Builder
echo ============================================

:: Create output directory
if not exist "out" mkdir out

:: Compile all Java files
echo Compiling Java source files...
javac -sourcepath src -d out ^
  src\bank\model\AccountType.java ^
  src\bank\model\TransactionType.java ^
  src\bank\model\Transaction.java ^
  src\bank\model\Account.java ^
  src\bank\util\InputValidator.java ^
  src\bank\service\BankService.java ^
  src\main\BankApp.java

if %errorlevel% neq 0 (
  echo.
  echo [ERROR] Compilation failed. Make sure Java JDK is installed and on PATH.
  pause
  exit /b 1
)

echo Compilation successful!
echo.
echo Starting the application...
echo ============================================
echo.

java -cp out main.BankApp

pause
