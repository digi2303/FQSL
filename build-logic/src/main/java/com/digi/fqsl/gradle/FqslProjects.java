/*
 * Copyright 2021 The Quilt Project
 * Copyright 2026 digi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.digi.fqsl.gradle;

import java.io.File;
import java.util.Map;

import groovy.json.JsonSlurper;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.artifacts.VersionCatalog;
import org.gradle.api.artifacts.VersionCatalogsExtension;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.provider.Provider;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.api.publish.maven.MavenPom;
import org.gradle.api.publish.maven.MavenPublication;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.bundling.Jar;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.language.jvm.tasks.ProcessResources;

final class FqslProjects {
	static final int JAVA_VERSION = 25;
	static final String MAVEN_URL = "https://maven.egek.dev";

	private FqslProjects() {
	}

	static void applyCommon(Project project) {
		project.getPluginManager().apply(FqslStylePlugin.class);
		project.getPluginManager().apply("java-library");
		project.getPluginManager().apply("net.fabricmc.fabric-loom");
		project.getPluginManager().apply("maven-publish");

		VersionCatalog libs = libs(project);
		JavaPluginExtension java = project.getExtensions().getByType(JavaPluginExtension.class);
		java.getToolchain().getLanguageVersion().set(JavaLanguageVersion.of(JAVA_VERSION));
		java.withSourcesJar();

		project.getTasks().withType(JavaCompile.class).configureEach(compile -> {
			compile.getOptions().setEncoding("UTF-8");
			compile.getOptions().getRelease().set(JAVA_VERSION);
		});

		project.getDependencies().add("minecraft", libs.findLibrary("minecraft").orElseThrow());
		project.getDependencies().add("implementation", libs.findLibrary("fabric-loader").orElseThrow());
		project.getExtensions().getByType(SourceSetContainer.class).configureEach(sourceSet ->
				project.getDependencies().add(sourceSet.getCompileOnlyConfigurationName(), libs.findLibrary("jetbrains-annotations").orElseThrow()));

		String version = project.getVersion().toString();
		project.getTasks().withType(ProcessResources.class).configureEach(task -> {
			task.getInputs().property("version", version);
			task.filesMatching("fabric.mod.json", details -> details.expand(Map.of("version", version)));
		});

		File license = project.getRootProject().file("LICENSE");
		File notice = project.getRootProject().file("NOTICE");
		project.getTasks().withType(Jar.class).configureEach(jar -> jar.into("META-INF", spec -> spec.from(license, notice)));

		configurePublishing(project);
	}

	static Dependency projectDependency(Project project, String path) {
		return project.getDependencies().project(Map.of("path", path));
	}

	static VersionCatalog libs(Project project) {
		return project.getExtensions().getByType(VersionCatalogsExtension.class).named("libs");
	}

	private static void configurePublishing(Project project) {
		PublishingExtension publishing = project.getExtensions().getByType(PublishingExtension.class);
		ModMetadata metadata = ModMetadata.read(project.file("src/main/resources/fabric.mod.json"));

		publishing.getPublications().register("maven", MavenPublication.class, publication -> {
			publication.from(project.getComponents().getByName("java"));
			publication.setArtifactId(project.getName());
			publication.pom(pom -> configurePom(project, pom, metadata));
		});

		Provider<String> username = credential(project, "egekMavenUsername", "EGEK_MAVEN_USERNAME");
		Provider<String> password = credential(project, "egekMavenPassword", "EGEK_MAVEN_PASSWORD");

		publishing.getRepositories().maven(repository -> {
			repository.setName("egek");
			repository.setUrl(MAVEN_URL);
			repository.credentials(credentials -> {
				credentials.setUsername(username.getOrNull());
				credentials.setPassword(password.getOrNull());
			});
		});
	}

	private static void configurePom(Project project, MavenPom pom, ModMetadata metadata) {
		pom.getName().set(metadata.name());
		pom.getDescription().set(metadata.description());

		String url = property(project, "fqsl.url");

		if (url != null) {
			pom.getUrl().set(url);
		}

		pom.licenses(licenses -> licenses.license(license -> {
			license.getName().set("Apache-2.0");
			license.getUrl().set("https://www.apache.org/licenses/LICENSE-2.0");
		}));

		pom.developers(developers -> developers.developer(developer -> {
			developer.getId().set("digi");
			developer.getName().set("digi");
		}));

		String scmUrl = property(project, "fqsl.scm.url");
		String connection = property(project, "fqsl.scm.connection");
		String developerConnection = property(project, "fqsl.scm.developerConnection");

		if (scmUrl != null || connection != null || developerConnection != null) {
			pom.scm(scm -> {
				if (scmUrl != null) {
					scm.getUrl().set(scmUrl);
				}

				if (connection != null) {
					scm.getConnection().set(connection);
				}

				if (developerConnection != null) {
					scm.getDeveloperConnection().set(developerConnection);
				}
			});
		}
	}

	private static String property(Project project, String name) {
		String value = project.getProviders().gradleProperty(name).getOrNull();
		return value == null || value.isBlank() ? null : value;
	}

	private static Provider<String> credential(Project project, String propertyName, String environmentVariable) {
		return project.getProviders().gradleProperty(propertyName).orElse(project.getProviders().environmentVariable(environmentVariable));
	}

	record ModMetadata(String id, String name, String description) {
		static ModMetadata read(File file) {
			if (!file.isFile()) {
				throw new IllegalStateException("Missing " + file + ". Every FQSL project needs a fabric.mod.json.");
			}

			Map<?, ?> json = (Map<?, ?>) new JsonSlurper().parse(file);
			return new ModMetadata(required(json, "id", file), required(json, "name", file), required(json, "description", file));
		}

		private static String required(Map<?, ?> json, String key, File file) {
			if (!(json.get(key) instanceof String value) || value.isBlank()) {
				throw new IllegalStateException(file + " needs a non-empty \"" + key + "\".");
			}

			return value;
		}
	}
}
