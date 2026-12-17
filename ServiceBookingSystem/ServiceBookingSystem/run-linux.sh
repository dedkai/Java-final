#!/bin/sh
set -eu

cd "$(dirname "$0")"

if [ -n "${JAVAFX_HOME:-}" ]; then
    JAVAFX_LIB="$JAVAFX_HOME/lib"
else
    JAVAFX_LIB="lib/javafx"
fi
SQLITE_JDBC_JAR="${SQLITE_JDBC_JAR:-lib/sqlite-jdbc-3.55.0.0.jar}"

if [ ! -d "$JAVAFX_LIB" ]; then
    echo "JavaFX libraries not found: $JAVAFX_LIB" >&2
    exit 1
fi
if [ ! -f "$SQLITE_JDBC_JAR" ]; then
    echo "SQLite JDBC JAR not found: $SQLITE_JDBC_JAR" >&2
    echo "See README.md for setup instructions." >&2
    exit 1
fi

mkdir -p build/classes data
find src/main/java -name '*.java' -print > build/sources.txt
javac --release 25 \
    --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls \
    -cp "$SQLITE_JDBC_JAR" \
    -d build/classes \
    @build/sources.txt

java \
    --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls \
    -cp "build/classes:$SQLITE_JDBC_JAR" \
    com.example.servicebooking.BookingApp
