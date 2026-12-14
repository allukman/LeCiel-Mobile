plugins {
    alias(libs.plugins.convention.data)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

android {
    room {
        schemaDirectory("$projectDir/schemas")
    }
}
