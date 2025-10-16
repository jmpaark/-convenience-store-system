plugins {
    kotlin("jvm") version "2.2.0"
    application
}

group = "uni.attic"
version = "1.0.0"

repositories { mavenCentral() }

dependencies {
    implementation(kotlin("stdlib"))
    testImplementation(kotlin("test"))
}

kotlin { jvmToolchain(24) }

application { mainClass.set("store.MainKt") }

tasks.test { useJUnitPlatform() }

// 실행 가능한 fat JAR 생성
tasks.jar {
    manifest { attributes["Main-Class"] = "store.MainKt" }
    from(
        configurations.runtimeClasspath.get().map { f -> if (f.isDirectory) f else zipTree(f) }
    )
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
