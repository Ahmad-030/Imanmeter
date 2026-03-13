#!/bin/sh
##
## Gradle start up script for UN*X
##
APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`
APP_HOME="`pwd -P`"
MAX_FD="maximum"
warn () { echo "$*"; }
die () { echo; echo "ERROR: $*"; echo; exit 1; }
if [ "$APP_HOME" ] ; then cd "$APP_HOME" ; fi
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'
if [ -z "$JAVA_HOME" ] ; then JAVACMD=java ; else JAVACMD="$JAVA_HOME/bin/java" ; fi
if [ ! -x "$JAVACMD" ] ; then die "JAVA_HOME is not set correctly."; fi
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
exec "$JAVACMD" "${DEFAULT_JVM_OPTS}" $JAVA_OPTS $GRADLE_OPTS "-Dorg.gradle.appname=$APP_BASE_NAME" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
