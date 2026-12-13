# communication-service

A mock Spring Boot 4 service for [CVE Auto-Fix](https://github.com/leonalessio/leonalessio-acs-project). Renders customer messages (welcome, payment reminder, password reset) from templates: `POST /messages/{template}/render` with the variables as a JSON object.

It carries deliberately old dependencies. Don't upgrade them by hand: the pipeline's evaluation compares its results with the expected outcomes below.

## Planted vulnerabilities

| Planted dependency | Level | Expected outcome |
| --- | --- | --- |
| `org.apache.commons:commons-text` 1.9, used by `MessageTemplates` (Text4Shell, CVE-2022-42889, CRITICAL) | 1: declared directly, no code change | Fixed in attempt 1 (catalog bump to 1.10.0) |
| Spring Boot plugin pinned to 4.0.0; its BOM brings vulnerable Tomcat, Spring Framework, Jackson, Logback and Log4j API versions (11 findings) | 2: managed by Spring's BOM | Fixed by a Spring Boot 4.0.x patch bump, plus a managed-version property such as `extra["tomcat.version"]` where 4.0.x doesn't reach the fixed version |

Each planted library has its own tests, so a bump that breaks it fails the build.

## Build

```bash
./gradlew build
```

Dependency versions live in `gradle/libs.versions.toml`, and locking is on: after changing a version, rewrite the lockfile with

```bash
./gradlew resolveAndLockAll --write-locks
```

`gradle.lockfile` is what Trivy scans. The `Dockerfile` builds on `eclipse-temurin:21-jdk` and runs on an old, pinned `eclipse-temurin:21.0.5_11-jre` image, so the image scan has base-image CVEs to report.

## Rules for the pipeline

The CVE Auto-Fix pipeline may edit `gradle/libs.versions.toml`, `gradle.lockfile`, `build.gradle.kts` and `src/main/**`. It never edits `src/test/**`, the Gradle wrapper, `settings.gradle.kts`, `.github/**` or the `Dockerfile`.

## Running the pipeline

`.github/workflows/cve-autofix.yml` calls the reusable `autofix.yml` from CVE Auto-Fix every Monday and on demand (Actions → cve-autofix → Run workflow). It needs these repository or organization secrets:

- `ANTHROPIC_API_KEY`, or a subscription's `CLAUDE_CODE_OAUTH_TOKEN` (from `claude setup-token`)
- `AUTOFIX_PAT`: a fine-grained token for this repo with Contents and Pull requests set to read and write. A PR opened with it starts `ci.yml`.
