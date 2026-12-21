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

// CVE fixes for org.apache.tomcat.embed:tomcat-embed-core (managed by Spring Boot's BOM)
extra["tomcat.version"] = "11.0.25"
// CVE fixes for org.springframework:spring-webmvc (managed by Spring Boot's BOM)
extra["spring-framework.version"] = "7.0.9"
// CVE fixes for tools.jackson.core:jackson-core (managed by Spring Boot's BOM)
extra["jackson-bom.version"] = "3.1.7"
// CVE fixes for org.apache.logging.log4j:log4j-api (managed by Spring Boot's BOM)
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
