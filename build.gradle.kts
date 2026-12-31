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

// Fix CVE-2026-118028 and related vulnerabilities in tomcat-embed-core
// Override Spring Framework to 7.0.9 to fix spring-webmvc CVEs (CVE-2026-47884, CVE-2026-47890, CVE-2026-59313, etc.)

repositories {
    mavenCentral()
}

dependencyLocking {
    lockAllConfigurations()
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.commons.text)
    constraints {
        implementation("org.springframework:spring-webmvc:7.0.9")
        implementation("org.springframework:spring-core:7.0.9")
        implementation("org.springframework:spring-web:7.0.9")
        implementation("org.springframework:spring-context:7.0.9")
        implementation("org.springframework:spring-aop:7.0.9")
        implementation("org.springframework:spring-beans:7.0.9")
        implementation("org.springframework:spring-expression:7.0.9")
    }
    implementation("org.apache.logging.log4j:log4j-api:2.25.5")
    implementation("org.apache.tomcat.embed:tomcat-embed-core:11.0.29")
    implementation("org.apache.tomcat.embed:tomcat-embed-el:11.0.29")
    implementation("org.apache.tomcat.embed:tomcat-embed-websocket:11.0.29")
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Force spring-framework versions to 7.0.9 for CVE fixes
configurations.all {
    resolutionStrategy {
        eachDependency {
            if (requested.group == "org.springframework" && requested.name.startsWith("spring-")) {
                useVersion("7.0.9")
                because("fix spring-webmvc CVEs: 2026-47884, 2026-47890, 2026-59313 and related")
            }
        }
    }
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
