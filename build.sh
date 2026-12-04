#!/bin/bash

set -e

cd "$(dirname "$0")"

echo "Cleaning old build files..."

rm -rf build/classes build/verified
rm -f build/asha-raw.jar build/asha-verified.jar

mkdir -p build/classes build/verified

echo "Compiling Java ME application..."

docker run --rm \
-v "$PWD:/project" \
-w /project \
eclipse-temurin:8-jdk \
java -jar tools/ecj.jar \
-source 1.3 \
-target 1.1 \
-bootclasspath mobile/lib/cldcapi11.jar:mobile/lib/midpapi20.jar:mobile/lib/jsr75.jar \
-d build/classes \
mobile/src

echo "Creating intermediate JAR..."

jar cf build/asha-raw.jar -C build/classes .

echo "Preverifying Java ME bytecode..."

docker run --rm \
-v "$PWD:/project" \
-w /project \
eclipse-temurin:8-jdk \
java -jar tools/proguard.jar @proguard.pro

echo "Packaging application..."

cd build/verified
jar xf ../asha-verified.jar
cd ../..

jar cfm build/AshaBrowser.jar \
mobile/MANIFEST.MF \
-C build/verified .

SIZE=$(stat -f%z build/AshaBrowser.jar)

cat > build/AshaBrowser.jad <<EOF
MIDlet-Name: Asha Browser
MIDlet-Version: 3.0.5
MIDlet-Vendor: Asha Labs
MIDlet-1: Asha Browser,,AshaBrowser
MicroEdition-Configuration: CLDC-1.1
MicroEdition-Profile: MIDP-2.0
MIDlet-Permissions: javax.microedition.io.Connector.http
MIDlet-Permissions-Opt: javax.microedition.io.Connector.file.read, javax.microedition.io.Connector.file.write
MIDlet-Jar-URL: AshaBrowser.jar
MIDlet-Jar-Size: $SIZE
EOF

echo "BUILD SUCCESSFUL"
ls -lh build/AshaBrowser.*
