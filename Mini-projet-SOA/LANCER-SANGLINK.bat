@echo off
rem Double-cliquer pour installer les outils manquants et demarrer SangLink
powershell -NoProfile -ExecutionPolicy Bypass -NoExit -File "%~dp0installer-et-demarrer.ps1"
