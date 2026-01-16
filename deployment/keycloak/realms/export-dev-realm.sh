#!/bin/sh

#
# SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
# SPDX-License-Identifier: MIT
#

echo "[Realm Extraction] Stopping Keycloak."
docker compose down keycloak

printf "\n[Realm Extraction] Running Keycloak to extract 'dev' realm information.\n"
docker compose run --rm -v ./keycloak/realms/dev-realm.json:/tmp/dev-realm.json keycloak \
export \
  --optimized \
  --file /tmp/dev-realm.json \
  --realm dev \
  --users same_file

printf "\n[Realm Extraction] Restarting Keycloak. WARNING: check that there were no errors while extracting!\n"
docker compose up keycloak -d