package com.inclunav.tools;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;

/**
 * Creates the Spigot 1.21.1 compatibility JAR without changing the original
 * runtime classes. The original project source was not present in the supplied
 * artifact, so retaining the verified bytecode is the safest way to preserve
 * every FreeLife feature.
 */
public final class CompatibilityBuilder {
    private static final byte[] PAPER_MARKER = "io/papermc/paper".getBytes(StandardCharsets.ISO_8859_1);
    private static final String MAIN_CLASS = "com/inclunav/kamaboko/KamabokoPlus.class";

    private CompatibilityBuilder() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("Usage: CompatibilityBuilder <original.jar> <plugin.yml> <output.jar>");
            System.exit(2);
        }

        Path original = Path.of(args[0]);
        Path descriptor = Path.of(args[1]);
        Path output = Path.of(args[2]);

        validateInputs(original, descriptor);
        Path temporary = output.resolveSibling(output.getFileName() + ".tmp");
        Files.deleteIfExists(temporary);

        Set<String> copied = new HashSet<>();
        boolean mainClassFound = false;

        try (JarFile source = new JarFile(original.toFile());
             OutputStream fileOut = Files.newOutputStream(temporary);
             JarOutputStream jarOut = new JarOutputStream(fileOut)) {

            Enumeration<JarEntry> entries = source.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();

                if (shouldReplaceOrRemove(name)) {
                    continue;
                }
                if (!copied.add(name)) {
                    throw new IOException("Duplicate JAR entry: " + name);
                }

                byte[] data;
                try (InputStream in = source.getInputStream(entry)) {
                    data = in.readAllBytes();
                }

                if (name.endsWith(".class") && contains(data, PAPER_MARKER)) {
                    throw new IOException("Direct Paper API reference detected in " + name);
                }

                JarEntry replacement = new JarEntry(name);
                replacement.setTime(0L);
                jarOut.putNextEntry(replacement);
                jarOut.write(data);
                jarOut.closeEntry();

                if (MAIN_CLASS.equals(name)) {
                    mainClassFound = true;
                }
            }

            if (!mainClassFound) {
                throw new IOException("Main plugin class is missing: " + MAIN_CLASS);
            }

            JarEntry descriptorEntry = new JarEntry("plugin.yml");
            descriptorEntry.setTime(0L);
            jarOut.putNextEntry(descriptorEntry);
            Files.copy(descriptor, jarOut);
            jarOut.closeEntry();
        } catch (Throwable failure) {
            Files.deleteIfExists(temporary);
            throw failure;
        }

        Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
        verifyOutput(output);
        System.out.println("Created " + output.toAbsolutePath());
    }

    private static void validateInputs(Path original, Path descriptor) throws IOException {
        if (!Files.isRegularFile(original)) {
            throw new IOException("Original JAR not found: " + original);
        }
        if (!Files.isRegularFile(descriptor)) {
            throw new IOException("plugin.yml not found: " + descriptor);
        }

        String yaml = Files.readString(descriptor, StandardCharsets.UTF_8);
        require(yaml.contains("name: FreeLife"), "plugin.yml has an unexpected plugin name");
        require(yaml.contains("api-version: '1.21.1'"), "plugin.yml must target API 1.21.1");
        require(yaml.contains("main: com.inclunav.kamaboko.KamabokoPlus"), "plugin.yml main class is invalid");
    }

    private static boolean shouldReplaceOrRemove(String name) {
        String upper = name.toUpperCase();
        return name.equals("plugin.yml")
                || upper.endsWith(".SF")
                || upper.endsWith(".RSA")
                || upper.endsWith(".DSA");
    }

    private static void verifyOutput(Path output) throws IOException {
        try (JarFile jar = new JarFile(output.toFile())) {
            require(jar.getJarEntry("plugin.yml") != null, "Output plugin.yml is missing");
            require(jar.getJarEntry(MAIN_CLASS) != null, "Output main class is missing");
            String yaml;
            try (InputStream in = jar.getInputStream(jar.getJarEntry("plugin.yml"))) {
                yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            require(yaml.contains("api-version: '1.21.1'"), "Output API version is invalid");
        }
    }

    private static boolean contains(byte[] data, byte[] marker) {
        outer:
        for (int i = 0; i <= data.length - marker.length; i++) {
            for (int j = 0; j < marker.length; j++) {
                if (data[i + j] != marker[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    private static void require(boolean condition, String message) throws IOException {
        if (!condition) {
            throw new IOException(message);
        }
    }
}
