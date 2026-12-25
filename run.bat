@echo off
rem Compile et lance Liar's Deck (JDK 21 requis)
cd /d "%~dp0"
chcp 65001 >nul
javac -encoding UTF-8 -d out -sourcepath src src\com\liarsdeck\Main.java || exit /b 1
java -Dstdout.encoding=UTF-8 -cp out com.liarsdeck.Main
