# WorksWithoutSignal

Sync uploads use Retrofit and JSONPlaceholder (`POST /posts`) as a demo endpoint. JSONPlaceholder returns an accepted response but does not persist posts. A visit is marked synced only after a successful HTTP response; network errors and non-success responses cause WorkManager to retry.

