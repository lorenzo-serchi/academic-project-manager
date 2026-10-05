#
# SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
# SPDX-License-Identifier: MIT
#

# to POST the Debezium connector configuration to Kafka connector.
FROM curlimages/curl:8.17.0
USER root
# to check that the outbox table exists.
RUN apk add --no-cache postgresql-client
USER curl_user
