plugins {
    kotlin("jvm") version "1.9.0"
    scala
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.scala-lang:scala-library:2.13.14")
    implementation("com.github.lgooddatepicker:LGoodDatePicker:11.2.1")
    implementation("org.json:json:20231013")
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(17)
}
