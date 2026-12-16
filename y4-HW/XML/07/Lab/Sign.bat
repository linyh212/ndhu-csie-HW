@echo off
cd /d "%~dp0"
java -jar XmlSign.jar
if errorlevel 1 (
  echo Check that JDK 21 is installed and Java is on your PATH.
  set /p waitkey="Press Enter to close."
)
