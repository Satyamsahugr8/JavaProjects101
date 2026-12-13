#!/usr/bin/env bash
# Compile and launch the Student Management System.
# Pass "selftest" to run the headless check instead of opening the window.
set -e
JAR="../../lib/h2-2.2.224.jar"
javac -cp "$JAR" *.java
java -cp ".:$JAR" CollegeApp "$@"
