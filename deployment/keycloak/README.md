This directory contains deployment configurations for Keycloak.

The [Dockerfile](Dockerfile) is used to create an optimized image of keycloak. It is used from the
Docker Compose file at the root of the deployment directory, and configures the health endpoint,
generates a certificate (although not used), and adds the Event Listener SPI to listen for user
events - implemented [here](https://codeberg.org/lorenzosm/keycloak-user-event-listener-spi).

## Exporting realms
In order to persist changes made to Keycloak, you may run a script from the [root](/deployment)
of the deployment directory, like so:

```shell
 sh ./keycloak/realms/export-dev-realm.sh
```

making sure that 'keycloak-db' service was also started when making changes to the realm.
See [Importing and exporting realms](https://www.keycloak.org/server/importExport) for details.

The script looks for the realm named **dev**, and exports it to a "dev-realm.json" file in
the same directory (that file contains users and secrets too, so don't use it in production).