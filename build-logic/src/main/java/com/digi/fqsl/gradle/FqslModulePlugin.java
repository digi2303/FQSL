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

import org.gradle.api.Plugin;
import org.gradle.api.Project;

import net.fabricmc.loom.api.LoomGradleExtensionAPI;
import net.fabricmc.loom.api.fabricapi.FabricApiExtension;

public final class FqslModulePlugin implements Plugin<Project> {
	@Override
	public void apply(Project project) {
		FqslProjects.applyCommon(project);

		LoomGradleExtensionAPI loom = project.getExtensions().getByType(LoomGradleExtensionAPI.class);
		loom.splitEnvironmentSourceSets();
		loom.getMods().register(project.getName(), mod -> {
			mod.sourceSet("main");
			mod.sourceSet("client");
		});

		String nativesDirectory = project.getLayout().getBuildDirectory().dir("natives").get().getAsFile().getAbsolutePath();
		loom.getRuns().configureEach(run -> run.property("org.lwjgl.system.SharedLibraryExtractPath", nativesDirectory));

		File classTweaker = project.file("src/main/resources/" + project.getName() + ".classtweaker");

		if (classTweaker.isFile()) {
			loom.getAccessWidenerPath().set(classTweaker);
		}

		FabricApiExtension fabricApi = project.getExtensions().getByType(FabricApiExtension.class);
		project.getExtensions().create("fqsl", FqslModuleExtension.class, project, fabricApi);

		if (project.file("src/gametest").isDirectory()) {
			// Only launch the server or client test run when the testmod has tests for it.
			String testMod = project.getProviders().fileContents(project.getLayout().getProjectDirectory().file("src/gametest/resources/fabric.mod.json")).getAsText().get();

			fabricApi.configureTests(tests -> {
				tests.getCreateSourceSet().set(true);
				tests.getModId().set(project.getName() + "-testmod");
				tests.getEnableGameTests().set(testMod.contains("\"fabric-gametest\""));
				tests.getEnableClientGameTests().set(testMod.contains("\"fabric-client-gametest\""));
			});

			FqslModuleExtension.addFabricApiModules(project, fabricApi, "gametestImplementation", "fabric-gametest-api-v1", "fabric-client-gametest-api-v1");
		}
	}
}
