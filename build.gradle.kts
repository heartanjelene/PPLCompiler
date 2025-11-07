import org.gradle.api.tasks.JavaExec
import org.gradle.api.plugins.antlr.AntlrTask

plugins {
    id("java")
    id("antlr")
    id("application")
}

group = "com.simplecpp"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // ANTLR: Gradle uses this to generate the lexer/parser/visitors
    antlr("org.antlr:antlr4:4.13.1")

    // Runtime library that the generated classes depend on
    implementation("org.antlr:antlr4-runtime:4.13.1")
}

// Tell ANTLR to generate *visitor* classes as well (MiniCppBaseVisitor, MiniCppVisitor)
tasks.withType<AntlrTask>().configureEach {
    arguments.addAll(listOf("-visitor"))
}

// Make Java also compile the generated ANTLR sources
sourceSets {
    val main by getting {
        java.srcDir("$buildDir/generated-src/antlr/main")
    }
}

application {
    // Default entry point if you run `gradlew run`
    mainClass.set("com.simplecpp.compiler.CompilerMain")
}

// Task to compile an example .cpp file to LLVM IR
tasks.register<JavaExec>("compileExample") {
    group = "application"
    description = "Compile an example .cpp file to LLVM IR (.ll)"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.simplecpp.compiler.CompilerMain")

    val src = (project.findProperty("src") as String?) ?: "examples/PL2.cpp"
    val out = (project.findProperty("out") as String?) ?: "build/PL2.ll"
    args(src, "-o", out)
}

tasks.register<JavaExec>("runGui") {
    group = "application"
    description = "Launch the Swing GUI for the Mini C++ compiler"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.simplecpp.compiler.gui.CompilerGuiMain")
}