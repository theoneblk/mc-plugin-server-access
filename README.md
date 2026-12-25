# ServerAccess

One Paper plugin for full-server and whitelist bypasses, player and IP ban sync, and whitelist sync.

## Building

Use Java 25 and GNU Make. The Gradle wrapper is included.

- `make test` runs the default test suite.
- `make build` tests and builds for Paper 26.1. Install the JAR from `build/libs/`.
- `make build-all` builds every Paper version listed in the Makefile and writes JARs and SHA-256 checksums to `dist/<version>/`. Use `JOBS=1` to build sequentially.
- `make clean` removes build outputs and distributions.

## Releases

`.forgejo/workflows/ci.yml` builds and tests every Paper version in the `Makefile` on each push to
`master`, pull request and `v*` tag. Pushes to `master` and pull requests that change no source or
Gradle files are skipped; the `paths` lists in the workflow say which files count. When all of them
pass, a push to `master` publishes snapshots of `dev.example:ServerAccess` to the Forgejo package
registry, such as `1.0.1-26.1-SNAPSHOT`. A tag such as `v1.0.0` publishes `1.0.0-26.1` and so on,
then creates a release without attached files. The version comes from the latest `v*` tag.
Publishing needs the Actions secret `PACKAGES_TOKEN`: an access token with the `write:package`
scope.

A tag also uploads each jar to Modrinth as a release. This needs the Actions variable `MODRINTH_PROJECT_ID` and the Actions secret
`MODRINTH_TOKEN`: a Modrinth token with the `CREATE_VERSION` scope. The Minecraft versions listed
for each jar are `game` in the workflow's `modrinth` job; update them when a new patch version is
supported. Without `MODRINTH_PROJECT_ID` the upload is skipped.

## Upgrading from separate plugins

1. Stop the servers. Back up the plugin folders, databases, and server ban and whitelist files.
2. Remove the FullJoinBypass, WhitelistBypass, BanSync and WhitelistSync JARs. Keep Vault and its permission provider if using bypasses.
3. Before starting, copy the **entire** existing `plugins/BanSync` and `plugins/WhitelistSync` directories into `plugins/ServerAccess/` on each server. Keep their original names. Preserve server IDs and any absolute database paths. With no copied settings each job creates a fresh local H2 database.
4. Start Paper. If ServerAccess/config.yml is absent, ServerAccess imports the two nested configs once. Identical settings become shared defaults. Different settings, including distinct server IDs and credentials, stay under their respective jobs. The original files remain unchanged. If you already installed the two-config version of ServerAccess, its directories are already in place.
5. Run `/bansync status` and `/whitelistsync status` after the first poll. Verify both databases and lists before accepting players.

For rollback, stop Paper, remove ServerAccess, and restore the old JARs and matching data backups together. Account for edits made since the backups.

## Operation

Edit only `plugins/ServerAccess/config.yml`. Top-level settings apply to both jobs. A matching key under `bans` or `whitelist` overrides the shared value for that job. For example, `whitelist.sync-interval-seconds` overrides `sync-interval-seconds` for whitelist sync. Check migrated overrides before changing a shared value.

Use separate tables or collections. Their defaults are `shared_bans` and `shared_whitelist`. Set custom names under each job, for example `bans.postgresql.table` and `whitelist.postgresql.table`. Relative H2 paths still resolve under ServerAccess/BanSync and ServerAccess/WhitelistSync respectively.

Run both `/bansync reload` and `/whitelistsync reload` after editing shared settings. Each command applies changes only to its job. A malformed YAML file at startup disables the whole plugin. Each command accepts `status`, `sync`, and `reload` and retains its own admin permission (`bansync.admin` or `whitelistsync.admin`, default op).

Grant `fulljoin.bypass` or `whitelist.bypass` separately via Vault. Both default to false. Without a provider, normal Paper login restrictions remain in effect.

Paper loads the database drivers listed in plugin.yml. The external database contract tests require their corresponding SYNC_TEST environment variables.
