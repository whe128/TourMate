plugins {
    alias(libs.plugins.android.application)

    // Add the dependency for the Google services Gradle plugin
    id("com.google.gms.google-services") version "4.4.2" apply true
}

android {
    namespace = "com.example.tourmate"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.tourmate"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        debug {
            enableAndroidTestCoverage = true
            enableUnitTestCoverage = true
        }

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}



dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.9.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)


    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:33.3.0"))

    // TODO: Add the dependencies for any other Firebase products you want to use
    // See https://firebase.google.com/docs/android/setup#available-libraries
    // For example, add the dependencies for Firebase Authentication and Cloud Firestore
    // When using the BoM, don't specify versions in Firebase dependencies
    implementation("com.google.firebase:firebase-analytics")
    implementation(platform("com.google.firebase:firebase-bom:32.3.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation ("com.github.denzcoskun:ImageSlideshow:0.1.2")
    implementation ("com.google.code.gson:gson:2.8.9")
    implementation ("com.squareup.picasso:picasso:2.8")
    implementation ("org.apache.commons:commons-text:1.9")

    implementation ("org.jacoco:org.jacoco.agent:0.8.8")
}


tasks.register<JacocoReport>("jacocoTestReport") {
    //need run these first
    //dependsOn("connectedDebugAndroidTest")
    //dependsOn("testDebugUnitTest")


    val fileTree = fileTree("build/intermediates/javac/debug"){
        //filter the class
        exclude("**/R.class")
        exclude("**/R$*.class")
        exclude("**/BuildConfig.*")
        exclude("**/*Test*")
        //filter the UI class
        //exclude("**/adaptors/**")
        //exclude("**/com/**")
        //exclude("**/model/**")
    }
    //class source
    val sourceSets = android.sourceSets

    sourceDirectories.setFrom(files(sourceSets.map { it.java.srcDirs }))
    classDirectories.setFrom(files(fileTree))
    executionData.setFrom(
        file("build/outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"),
        file("build/outputs/code_coverage/debugAndroidTest/connected/Medium_Phone_API_33(AVD) - 13/coverage.ec")
    )

    reports {
        //html report
        html.required.set(true)
        xml.required.set(false)
        csv.required.set(false)
    }
}