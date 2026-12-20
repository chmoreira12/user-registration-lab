#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${SONAR_TOKEN:?Configure SONAR_TOKEN no agente}"
export SONAR_HOST_URL=http://127.0.0.1:9000
for service in user-service notification-service; do
  (cd "$service"
   ../user-service/mvnw -f pom.xml -B -ntp \
     org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
     "-Dsonar.projectKey=registration-$service" \
     -Dsonar.qualitygate.wait=true)
done
