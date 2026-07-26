plugins {
    base
}

group = "com.inclunav"
version = "0.1.30"

val originalJar = layout.projectDirectory.file("original/FreeLife-0.1.29-original.jar")
val replacementDescriptor = layout.projectDirectory.file("src/main/resources/plugin.yml")

val compileCompatibilityBuilder by tasks.registering(Exec::class) {
    val classesDir = layout.buildDirectory.dir("compatibility-builder/classes")
    inputs.file("tools/src/main/java/com/inclunav/tools/CompatibilityBuilder.java")
    outputs.dir(classesDir)
    doFirst { classesDir.get().asFile.mkdirs() }
    commandLine(
        "javac", "--release", "21", "-encoding", "UTF-8",
        "-d", classesDir.get().asFile.absolutePath,
        layout.projectDirectory.file("tools/src/main/java/com/inclunav/tools/CompatibilityBuilder.java").asFile.absolutePath
    )
}

val spigotJar by tasks.registering(Exec::class) {
    dependsOn(compileCompatibilityBuilder)
    val output = layout.buildDirectory.file("libs/FreeLife-0.1.30-Spigot-1.21.1.jar")
    inputs.files(originalJar, replacementDescriptor)
    outputs.file(output)
    doFirst { output.get().asFile.parentFile.mkdirs() }
    commandLine(
        "java", "-cp", layout.buildDirectory.dir("compatibility-builder/classes").get().asFile.absolutePath,
        "com.inclunav.tools.CompatibilityBuilder",
        originalJar.asFile.absolutePath,
        replacementDescriptor.asFile.absolutePath,
        output.get().asFile.absolutePath
    )
}

tasks.named("build") {
    dependsOn(spigotJar)
}
