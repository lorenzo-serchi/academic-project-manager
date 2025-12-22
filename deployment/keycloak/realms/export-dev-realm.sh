#!/bin/sh

#
# SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
# SPDX-License-Identifier: MIT
#

echo "Stopping Keycloak."
docker compose down keycloak

echo "Running Keycloak to extract 'dev' realm information."
docker compose run --rm -v ./keycloak/realms/dev-realm.json:/tmp/dev-realm.json keycloak \
export \
  --optimized \
  --file /tmp/dev-realm.json \
  --realm dev \
  --users same_file

echo "Done extracting. Restarting Keycloak."
docker compose up keycloak -d