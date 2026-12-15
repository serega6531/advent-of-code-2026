plugins {
    kotlin("jvm") version "2.4.21"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}

dependencies {
    implementation("com.google.ortools:ortools-java:9.15.6755")
    implementation("tools.aqua:z3-turnkey:4.14.0")
    implementation("com.google.guava:guava:33.8.0-jre")
}