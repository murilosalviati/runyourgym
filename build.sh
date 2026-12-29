#!/bin/sh
# Uso: MINECRAFT_DIR=/caminho/da/instancia/minecraft sh build.sh
set -e
cd "$(dirname "$0")"
MC="${MINECRAFT_DIR:?defina MINECRAFT_DIR com a pasta minecraft da instancia}"
P="${PRISM_DIR:-$HOME/.local/share/PrismLauncher}"
[ -d "$P/libraries" ] || P="$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher"
CP=$(find $P/libraries/net/neoforged $P/libraries/net/minecraft $P/libraries/com $P/libraries/it $P/libraries/io $P/libraries/org -name '*.jar' ! -path '*26.4*' ! -name '*installer.jar' | tr '\n' ':')
CP=$CP$(ls $MC/mods/Cobblemon-neoforge-*.jar):$(find $MC -name 'kotlin-stdlib*.jar' | tr '\n' ':')$(ls $MC/mods/kotlinforforge-*.jar)
for m in rctapi rctmod; do CP=$CP:$(ls $MC/mods/$m-*.jar); done
rm -rf build && mkdir -p build/classes
$(ls $P/java/*/bin/javac | head -1) --release 21 -proc:none -cp "$CP" -d build/classes common/java/dev/mu/runyourgym/*.java neoforge/java/dev/mu/runyourgym/*.java
$(ls $P/java/*/bin/java | head -1) -ea -cp build/classes dev.mu.runyourgym.Gym
cp -r common/resources/. neoforge/resources/. build/classes/
$(ls $P/java/*/bin/jar | head -1) --create --file build/runyourgym-1.0.jar -C build/classes .
