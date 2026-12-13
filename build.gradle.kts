plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

group = "com.agenticcs"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencyLocking {
    lockAllConfigurations()
}

// CVE fixes for tomcat-embed-core (smallest 11.0.x fixing all listed CVEs)
extra["tomcat.version"] = "11.0.25"

// CVE fixes for spring-webmvc (7.0.7 still affected by CVE-2026-41841..41853, CVE-2026-47884, CVE-2026-47890)
extra["spring-framework.version"] = "7.0.9"

// CVE fixes for tools.jackson.core:jackson-core (3.1.7 is the smallest 3.1.x fixing all listed CVEs)
extra["jackson-bom.version"] = "3.1.7"

// CVE fix for log4j-api (CVE-2026-49844, smallest 2.25.x fix)
extra["log4j2.version"] = "2.25.5"

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.commons.text)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.bootJar {
    archiveFileName = "app.jar"
}

// Rewrites gradle.lockfile: ./gradlew resolveAndLockAll --write-locks
// (from Gradle's dependency-locking docs)
tasks.register("resolveAndLockAll") {
    notCompatibleWithConfigurationCache("Filters configurations at execution time")
    doFirst {
        require(gradle.startParameter.isWriteDependencyLocks) {
            "$path must be run from the command line with the `--write-locks` flag"
        }
    }
    doLast {
        configurations.filter { it.isCanBeResolved }.forEach { it.resolve() }
    }
}
