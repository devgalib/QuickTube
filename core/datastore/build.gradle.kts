plugins {
    alias(libs.plugins.quicktube.kmp.library)
}

kotlin {
    android { withHostTest {} }
    sourceSets.commonMain.dependencies {
        api(projects.core.model)
        implementation(projects.core.common)
        api(libs.androidx.datastore.preferences.core)
    }
    sourceSets.androidMain.dependencies {
        implementation(libs.androidx.datastore.preferences)
    }
    sourceSets.getByName("androidHostTest").dependencies {
        implementation(libs.junit)
    }
}
