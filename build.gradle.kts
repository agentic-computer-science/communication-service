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

// Override Spring Boot's managed Tomcat version for tomcat-embed-core CVEs (fixed in 11.0.25)
extra["tomcat.version"] = "11.0.25"

// Override Spring Boot's managed Spring Framework version for spring-webmvc CVEs (fixed in 7.0.9)
extra["spring-framework.version"] = "7.0.9"

// Override Spring Boot's managed Jackson 3 BOM version for jackson-core CVEs (fixed in 3.1.7 on the 3.1 line)
extra["jackson-bom.version"] = "3.1.7"

// Override Spring Boot's managed Log4j 2 version for log4j-api CVE-2026-49844 (fixed in 2.25.5)
extra["log4j2.version"] = "2.25.5"

dependencyLocking {
    lockAllConfigurations()
}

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
