#!/bin/sh
#
# Gradle start-up script for POSIX shells.
# Trimmed copy compatible with Gradle 8.x. After opening the project in
# Android Studio once, the IDE will (re)generate the canonical wrapper.
#

APP_HOME=$(cd "$(dirname "$0")" >/dev/null && pwd)
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

JAVA_CMD=${JAVA_HOME:+$JAVA_HOME/bin/java}
[ -z "$JAVA_CMD" ] && JAVA_CMD=java

exec "$JAVA_CMD" $JAVA_OPTS $GRADLE_OPTS \
    -Dorg.gradle.appname=gradlew \
    -classpath "$CLASSPATH" \
    org.gradle.wrapper.GradleWrapperMain "$@"
