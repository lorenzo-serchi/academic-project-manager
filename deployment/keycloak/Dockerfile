#
# SPDX-FileCopyrightText: 2025 Keycloak Authors
# SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
# SPDX-License-Identifier: Apache-2.0 AND MIT
#
# Based on:
# https://www.keycloak.org/server/containers
# https://github.com/keycloak/keycloak/blob/main/quarkus/container/Dockerfile
#

FROM quay.io/keycloak/keycloak:26.4.0 AS builder

# Enable health and metrics support
ENV KC_HEALTH_ENABLED=true
ENV KC_METRICS_ENABLED=true
ENV KC_SPI_EVENTS_LISTENER__KAFKA_EVENT_LISTENER__ENABLED=true

# Configure a database vendor
ENV KC_DB=postgres

# Add the event listener SPI provider JAR file to the providers directory
COPY --chown=keycloak:keycloak \
--chmod=644 \
spi/keycloak-user-event-listener-spi-0.2.0-SNAPSHOT.jar \
/opt/keycloak/providers/user-event-listener.jar

WORKDIR /opt/keycloak
# for demonstration purposes only, please make sure to use proper certificates in production instead
RUN keytool \
    -genkeypair \
    -storepass password \
    -storetype PKCS12 \
    -keyalg RSA \
    -keysize 2048 \
    -dname "CN=server" \
    -alias server \
    -ext "SAN:c=DNS:localhost,IP:127.0.0.1" \
    -keystore conf/server.keystore
RUN /opt/keycloak/bin/kc.sh build

FROM quay.io/keycloak/keycloak:26.4.0
COPY --from=builder /opt/keycloak/ /opt/keycloak/

ENTRYPOINT ["/opt/keycloak/bin/kc.sh"]
