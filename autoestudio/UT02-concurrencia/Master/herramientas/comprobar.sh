#!/bin/sh
# Linux/macOS. Desde cualquier carpeta: herramientas/comprobar.sh talleres S11
cd "$(dirname "$0")/.." || exit 1
command -v java >/dev/null 2>&1 || { echo "Falta el JDK en PATH (JDK 17 o posterior)."; exit 1; }
exec java herramientas/Verificar.java "$@"
