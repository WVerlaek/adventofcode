import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "me.wverl"
version = "1.0-SNAPSHOT"

val dyldLibraryPath = "libs/z3"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.junit.jupiter:junit-jupiter:5.7.0")
    testImplementation(kotlin("test"))
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation("com.squareup.okhttp3:logging-interceptor:5.5.1")
    implementation("com.google.guava:guava:33.8.0-jre")
    implementation(files("libs/com.microsoft.z3.jar"))
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
    environment("DYLD_LIBRARY_PATH", dyldLibraryPath)
    // Linux: use system-installed z3 JNI library
    environment("LD_LIBRARY_PATH", "/usr/lib/x86_64-linux-gnu/jni")
    systemProperty("java.library.path", "/usr/lib/x86_64-linux-gnu/jni:$dyldLibraryPath")
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_23
    }
}

application {
    mainClass.set("MainKt")
    applicationDefaultJvmArgs = listOf("-Djava.library.path=/usr/lib/x86_64-linux-gnu/jni:$dyldLibraryPath")
}
