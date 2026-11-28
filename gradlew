#!/usr/bin/env sh

# Gradle startup script for Enough. Uses the local Gradle distribution when
# available, otherwise falls back to the checked-in wrapper jar.

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
LOCAL_GRADLE="$APP_HOME/.toolchain/gradle-8.7/gradle-8.7/bin/gradle"

if [ -x "$LOCAL_GRADLE" ]; then
    exec "$LOCAL_GRADLE" "$@"
fi

if [ -z "$JAVA_HOME" ]; then
    JAVA_HOME="$APP_HOME/.toolchain/jdk17/jdk-17.0.2"
fi

if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD=$(command -v java)
fi

if [ -z "$JAVACMD" ] || [ ! -x "$JAVACMD" ]; then
    echo "ERROR: JAVA_HOME is not set and no 'java' command could be found." >&2
    exit 1
fi

exec "$JAVACMD" $JAVA_OPTS -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
