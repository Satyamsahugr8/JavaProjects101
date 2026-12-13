@echo off
REM Compile and launch the Inventory Management System.
REM Pass "selftest" to run the headless check instead of opening the window.
set JAR=..\..\lib\h2-2.2.224.jar
javac -cp %JAR% *.java
if errorlevel 1 exit /b 1
java -cp .;%JAR% InventoryApp %*
