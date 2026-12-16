plugins {
	`java-gradle-plugin`
}

java {
	toolchain.languageVersion = JavaLanguageVersion.of(25)
}

dependencies {
	implementation(libs.fabric.loom)
	implementation(libs.spotless)
}

gradlePlugin {
	plugins {
		register("style") {
			id = "fqsl.style"
			implementationClass = "com.digi.fqsl.gradle.FqslStylePlugin"
		}
		register("module") {
			id = "fqsl.module"
			implementationClass = "com.digi.fqsl.gradle.FqslModulePlugin"
		}
		register("aggregate") {
			id = "fqsl.aggregate"
			implementationClass = "com.digi.fqsl.gradle.FqslAggregatePlugin"
		}
	}
}
