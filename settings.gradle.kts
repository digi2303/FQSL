pluginManagement {
	includeBuild("build-logic")

	repositories {
		gradlePluginPortal()
		mavenCentral()
		maven("https://maven.fabricmc.net/")
	}
}

dependencyResolutionManagement {
	versionCatalogs.configureEach {
		if (name == "libs") {
			providers.gradleProperty("fqsl.minecraft").orNull?.let { version("minecraft", it) }
			providers.gradleProperty("fqsl.fabricApi").orNull?.let { version("fabric-api", it) }
		}
	}
}

rootProject.name = "fabricated-quilt-standard-libraries"

include("fqsl-base")
include("fqsl-recipe-api")
include("fqsl-registry-entry-attachments")
include("fqsl-content-registries")
include("fqsl-surface-rules")
include("fqsl-multipart-entities")
include("fqsl-entity-spawn-data")
include("fqsl-command-extensions")
include("fqsl-datafixers")
include("fqsl-item-extensions")
include("fqsl-block-entities")
include("fqsl-resource-loader")
include("fqsl-status-effects")
include("fqsl-crash-reports")
include("fqsl-entrypoint-events")
include("fqsl-data-callbacks")
include("fqsl-client-tags")
include("fqsl")
