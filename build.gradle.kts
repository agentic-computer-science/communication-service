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

// Spring Boot 4.0.0 manages Tomcat at 11.0.14; 11.0.29 is the newest fixed 11.x release in the scan results.
extra["tomcat.version"] = "11.0.29"

// Spring Boot 4.0.6 manages Spring Framework at 7.0.7; 7.0.9 is the smallest fixed release covering the spring-webmvc CVEs still reported.
extra["spring-framework.version"] = "7.0.9"

// Spring Boot 4.0.6 manages Jackson (jackson-bom) at 3.1.2; 3.1.4 still left CVE-2026-89407 and CVE-2026-89425 flagged on rescan, so 3.1.7 is the next fixed 3.1.x release.
extra["jackson-bom.version"] = "3.1.7"

// Spring Boot 4.0.6 manages log4j (log4j-bom) at 2.25.4; 2.25.5 is the smallest fixed 2.25.x release covering CVE-2026-49844.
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
