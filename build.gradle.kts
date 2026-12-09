plugins {
    java
}

group = "com.reliquias"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

// Projeto "plano": todos os arquivos ficam na raiz do repositório
sourceSets {
    main {
        java {
            setSrcDirs(listOf("."))
            include("*.java")
        }
        resources {
            setSrcDirs(listOf("."))
            include("plugin.yml")
        }
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
