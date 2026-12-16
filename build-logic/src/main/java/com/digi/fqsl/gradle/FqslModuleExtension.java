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

import javax.inject.Inject;

import org.gradle.api.Project;

import net.fabricmc.loom.api.fabricapi.FabricApiExtension;

public abstract class FqslModuleExtension {
	private final Project project;
	private final FabricApiExtension fabricApi;

	@Inject
	public FqslModuleExtension(Project project, FabricApiExtension fabricApi) {
		this.project = project;
		this.fabricApi = fabricApi;
	}

	public void fabricApi(String... modules) {
		addFabricApiModules(this.project, this.fabricApi, "api", modules);
	}

	public void testFabricApi(String... modules) {
		addFabricApiModules(this.project, this.fabricApi, "gametestImplementation", modules);
	}

	public void module(String name) {
		this.project.getDependencies().add("api", FqslProjects.projectDependency(this.project, ":" + name));
	}

	static void addFabricApiModules(Project project, FabricApiExtension fabricApi, String configuration, String... modules) {
		String version = FqslProjects.libs(project).findVersion("fabric-api").orElseThrow().getRequiredVersion();

		for (String module : modules) {
			project.getDependencies().add(configuration, fabricApi.module(module, version));
		}
	}
}
