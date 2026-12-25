@echo off
rem Compile et lance les tests automatiques
cd /d "%~dp0"
chcp 65001 >nul
javac -encoding UTF-8 -d out -sourcepath "src;test" test\com\liarsdeck\TestsLiarsDeck.java || exit /b 1
java -Dstdout.encoding=UTF-8 -cp out com.liarsdeck.TestsLiarsDeck
