#!/usr/bin/env bash
set -euo pipefail

OUTPUT_FILE="${1:-RELEASE_NOTES.md}"
COMMIT_RANGE="${COMMIT_RANGE:-HEAD~20..HEAD}"
TESTS_EXECUTED="${TESTS_EXECUTED:-unit, integration, e2e, docker, locust}"
DEPLOY_RESULT="${DEPLOY_RESULT:-PENDING}"

DATE_STR="$(date '+%Y-%m-%d %H:%M:%S %Z')"

if git rev-parse HEAD~20 >/dev/null 2>&1; then
  RANGE="$COMMIT_RANGE"
else
  RANGE="HEAD"
fi

CHANGES_INCLUDED="$(git log --pretty=format:'- %h %s (%an)' ${RANGE})"
if [[ -z "${CHANGES_INCLUDED}" ]]; then
  CHANGES_INCLUDED="- No recent commits found in selected range."
fi

MICROSERVICES_AFFECTED="$(
  git diff --name-only ${RANGE} 2>/dev/null | \
  grep -Eo "services/circleguard-(auth|identity|form|promotion|notification|gateway)-service/" | \
  sed 's#services/##' | sed 's#/.*##' | sort -u | sed 's#^#- #' || true
)"
if [[ -z "${MICROSERVICES_AFFECTED}" ]]; then
  MICROSERVICES_AFFECTED="- No changes detected for selected microservices."
fi

cat > "${OUTPUT_FILE}" <<EOF
# RELEASE NOTES

## Fecha
${DATE_STR}

## Cambios incluidos
${CHANGES_INCLUDED}

## Microservicios afectados
${MICROSERVICES_AFFECTED}

## Pruebas ejecutadas
- ${TESTS_EXECUTED}

## Resultado del despliegue
- ${DEPLOY_RESULT}
EOF

echo "Release notes generated at ${OUTPUT_FILE}"
