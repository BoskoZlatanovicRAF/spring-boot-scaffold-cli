package com.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SpringScaffold {
    public static void main(String[] args) {
        System.out.println("\n== Spring Scaffold CLI ==");

        if (args.length == 0 || !args[0].equals("init")) {
            System.out.println("Usage: java -jar spring-scaffold.jar init");
            return;
        }

        try {
            new SpringScaffold().run();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void run() throws IOException {
        Path projectRoot = Paths.get("").toAbsolutePath();
        Path srcMainJava = projectRoot.resolve("src/main/java");

        if (!Files.exists(srcMainJava)) {
            throw new RuntimeException("src/main/java not found. Run this inside a Spring Boot project root.");
        }

        Path basePath = findBasePackage(srcMainJava);

        if (basePath == null) {
            throw new RuntimeException("Could not determine base package. No Application.java found.");
        }

        System.out.println("Detected base package folder: " + basePath);

        List<String> folders = Arrays.asList(
                "controller",
                "service",
                "repository",
                "model",
                "dto",
                "config",
                "mapper",
                "exception",
                "util",
                "validation",
                "endpoint",
                "swagger"
        );

        for (String f : folders) {
            Files.createDirectories(basePath.resolve(f));
            System.out.println("Created: " + f);
        }

        String pkg = getPackageFromPath(srcMainJava, basePath);

        createExceptionUtils(basePath.resolve("util/ExceptionUtils.java"), pkg);
        createHttpException(basePath.resolve("exception/HttpException.java"), pkg);
        createWebConfig(basePath.resolve("config/WebConfig.java"), pkg);

        System.out.println("\nScaffolding complete.\n");
    }

    private Path findBasePackage(Path srcMainJava) throws IOException {
        List<Path> bootAppClasses = Files.walk(srcMainJava)
                .filter(p -> p.toString().endsWith(".java"))
                .filter(this::containsSpringBootApplication)
                .collect(Collectors.toList());

        if (bootAppClasses.isEmpty()) {
            throw new RuntimeException("Could not determine base package. No @SpringBootApplication class found.");
        }

        return bootAppClasses.get(0).getParent();
    }

    private boolean containsSpringBootApplication(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            String content = new String(bytes, StandardCharsets.UTF_8);
            return content.contains("@SpringBootApplication");
        } catch (IOException e) {
            return false;
        }
    }



    private String getPackageFromPath(Path srcMainJava, Path base) {
        return srcMainJava.relativize(base)
                .toString()
                .replace("/", ".")
                .replace("\\", ".");
    }

    private void write(Path path, String content) throws IOException {
        if (!Files.exists(path)) {
            Files.write(path, content.getBytes(StandardCharsets.UTF_8));
            System.out.println("Created file: " + path);
        }
    }


    private void createExceptionUtils(Path path, String pkg) throws IOException {
        String content =
                "package " + pkg + ".util;\n\n" +
                        "import " + pkg + ".exception.HttpException;\n" +
                        "import org.springframework.http.ResponseEntity;\n" +
                        "import org.springframework.web.server.ResponseStatusException;\n" +
                        "import java.util.function.Supplier;\n\n" +
                        "public class ExceptionUtils {\n" +
                        "    public static <T> ResponseEntity<T> handleResponse(Supplier<ResponseEntity<T>> supplier) {\n" +
                        "        try { return supplier.get(); }\n" +
                        "        catch (HttpException e) {\n" +
                        "            throw new ResponseStatusException(e.getHttpStatus(), e.getMessage());\n" +
                        "        }\n" +
                        "    }\n" +
                        "}\n";
        write(path, content);
    }

    private void createHttpException(Path path, String pkg) throws IOException {
        String content =
                "package " + pkg + ".exception;\n\n" +
                        "import lombok.Getter;\n" +
                        "import org.springframework.http.HttpStatusCode;\n\n" +
                        "@Getter\n" +
                        "public class HttpException extends RuntimeException {\n" +
                        "    private final String message;\n" +
                        "    private final HttpStatusCode httpStatus;\n\n" +
                        "    public HttpException(String message, HttpStatusCode status) {\n" +
                        "        super(message);\n" +
                        "        this.message = message;\n" +
                        "        this.httpStatus = status;\n" +
                        "    }\n" +
                        "}\n";
        write(path, content);
    }

    private void createWebConfig(Path path, String pkg) throws IOException {
        String content =
                "package " + pkg + ".config;\n\n" +
                        "import org.springframework.context.annotation.Bean;\n" +
                        "import org.springframework.context.annotation.Configuration;\n" +
                        "import org.springframework.web.servlet.config.annotation.CorsRegistry;\n" +
                        "import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;\n\n" +
                        "@Configuration\n" +
                        "public class WebConfig {\n" +
                        "    @Bean\n" +
                        "    public WebMvcConfigurer corsConfigurer() {\n" +
                        "        return new WebMvcConfigurer() {\n" +
                        "            @Override\n" +
                        "            public void addCorsMappings(CorsRegistry registry) {\n" +
                        "                registry.addMapping(\"/api/**\")\n" +
                        "                        .allowedOrigins(\"http://localhost:3001\")\n" +
                        "                        .allowedMethods(\"GET\",\"POST\",\"PUT\",\"DELETE\",\"PATCH\",\"OPTIONS\")\n" +
                        "                        .allowedHeaders(\"*\");\n" +
                        "            }\n" +
                        "        };\n" +
                        "    }\n" +
                        "}\n";
        write(path, content);
    }
}