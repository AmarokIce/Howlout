plugins {
    id("java")
}

group = "club.someoneice.howlout"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("jakarta.mail:jakarta.mail-api:2.2.0-M1")
//    implementation("org.eclipse.angus:angus-mail:2.1.0-M1")
    implementation("org.eclipse.angus:jakarta.mail:2.1.0-M1")

    implementation("com.google.guava:guava:33.8.0-jre")
    implementation("club.snowlyicewolf:amarok-json-for-java:1.7.12")
    implementation("org.apache.logging.log4j:log4j-api:2.26.1")
    implementation("org.apache.logging.log4j:log4j-core:2.26.1")
    implementation("org.apache.logging.log4j:log4j-slf4j-impl:2.26.1")

//  implementation("net.openhft:chronicle-map:2026.2")

    compileOnly("com.google.code.findbugs:jsr305:3.0.2")

//  compileOnly("org.projectlombok:lombok:1.18.48")
//  annotationProcessor("org.projectlombok:lombok:1.18.48")

    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
