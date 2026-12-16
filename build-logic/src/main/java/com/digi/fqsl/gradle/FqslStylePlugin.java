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

import com.diffplug.gradle.spotless.FormatExtension;
import com.diffplug.gradle.spotless.SpotlessExtension;
import com.diffplug.gradle.spotless.SpotlessPlugin;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

public final class FqslStylePlugin implements Plugin<Project> {
	@Override
	public void apply(Project project) {
		project.getPluginManager().apply(SpotlessPlugin.class);

		boolean root = project == project.getRootProject();

		if (root) {
			project.getRepositories().mavenCentral();
		}

		File header = project.getRootProject().file("HEADER");
		SpotlessExtension spotless = project.getExtensions().getByType(SpotlessExtension.class);

		spotless.java(java -> {
			java.target(root ? "build-logic/src/**/*.java" : "src/**/*.java");
			java.licenseHeaderFile(header, "(package |@)");
			java.importOrder("java", "javax", "", "net.minecraft", "net.fabricmc", "com.digi");
			java.removeUnusedImports();
			java.forbidWildcardImports();
			useTabs(java);
		});

		spotless.kotlinGradle(gradle -> {
			gradle.target(root ? new String[] {"*.gradle.kts", "build-logic/*.gradle.kts"} : new String[] {"*.gradle.kts"});
			useTabs(gradle);
		});

		spotless.format("json", json -> {
			json.target("src/**/*.json");
			useTabs(json);
		});
	}

	private static void useTabs(FormatExtension format) {
		format.leadingSpacesToTabs(4);
		format.trimTrailingWhitespace();
		format.endWithNewline();
	}
}
