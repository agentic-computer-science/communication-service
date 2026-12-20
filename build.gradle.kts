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

// Override Spring Boot-managed Tomcat to fix CVEs in tomcat-embed-core 11.0.14
extra["tomcat.version"] = "11.0.25"

// Override Spring Boot-managed Spring Framework to fix CVEs in spring-webmvc 7.0.7
extra["spring-framework.version"] = "7.0.9"

// Override Spring Boot-managed Jackson 3 BOM to fix CVEs in tools.jackson.core:jackson-core
extra["jackson-bom.version"] = "3.1.7"

// Override Spring Boot-managed Log4j to fix CVE-2026-49844 in log4j-api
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
