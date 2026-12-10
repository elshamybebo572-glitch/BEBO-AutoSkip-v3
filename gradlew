#!/usr/bin/env sh
DEFAULT_JVM_OPTS='"-Xmx2048m"'
APP_BASE_NAME=`basename "$0"`
APP_HOME=`pwd -P`
GRADLE_OPTS="$GRADLE_OPTS $DEFAULT_JVM_OPTS"
exec gradle "$@"
