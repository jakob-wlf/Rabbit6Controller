import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.serialization") version "1.9.22"
    id("org.jetbrains.compose") version "1.5.12"
}

group = "com.rabbit6"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}

compose.desktop {
    application {
        mainClass = "MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Exe)
            packageName = "Rabbit6GameMasterTool"
            packageVersion = "1.0.0"

            description = "Game Master Tool für das Escape Room Spiel Rabbit 6"
            vendor = "Rabbit 6 Team"

            windows {
                menuGroup = "Rabbit 6"
                upgradeUuid = "8f14e45f-ceea-467a-a866-051d6e7a8a0b"
            }

            macOS {
                bundleID = "com.rabbit6.gamemastertool"
            }

            linux {
                packageName = "rabbit6-gamemaster-tool"
            }
        }
    }
}

kotlin {
    jvmToolchain(17)
}