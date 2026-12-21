# Pacemaker Kotlin client

Build and test with Java 21 (minimum runtime Java 17) and Maven: `mvn verify`. The regression tests use an isolated loopback HTTP server and never contact or delete data on the default remote Pacemaker service.

The obsolete JCenter repository and unused server dependencies have been removed. The local table renderer deliberately excludes user passwords and removes terminal control characters.
