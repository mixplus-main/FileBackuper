plugins {
    id("java")
    id("application")
    id("com.gradleup.shadow") version "9.3.0"
}

group = "com.mixplus.backuper"
version = "1.2.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    compileOnly("org.jetbrains:annotations:26.0.2")

    implementation("info.picocli:picocli:4.7.7")

}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass.set("com.mixplus.backuper.Main")
}

tasks.run {
    standardInput = System.`in`
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "com.mixplus.backuper.Main",
            "Implementation-Version" to project.version
        )
    }
}