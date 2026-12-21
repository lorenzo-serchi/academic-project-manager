This directory contains deployment configurations for Keycloak.

The [Dockerfile](Dockerfile) is used to create an optimized image of keycloak. It is used from the
Docker Compose file at the root of the deployment directory, and configures the health endpoint,
generates a certificate (although not used), and adds the Event Listener SPI to listen for user
events - implemented [here](https://codeberg.org/lorenzosm/keycloak-user-event-listener-spi).

## Exporting realms

In order to persist changes made to Keycloak, you may run a script from the
[root](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/infra/dev)
of the deployment directory, like so:

```shell
sh ./keycloak/realms/export-dev-realm.sh
```

making sure that `keycloak-db` service was also started when making changes to the realm.
See [Importing and exporting realms](https://www.keycloak.org/server/importExport) for details.

The script looks for the realm named **dev**, and exports it to a `dev-realm.json` file in
the same directory (that file contains users and secrets too, so don't use it in production).

> ⚠️ If running rootless Docker you may experience permission issues. The reason is most likely
> because the `dev-realm.json` file is mounted as root inside the container, so the `keycloak` user
> (uid=1000 inside the container's namespace) cannot write to it. One dirty solution is to simply
> relax the write permissions to the file (from the host):
> ```shell
> chmod 664 dev-realm.json
>```