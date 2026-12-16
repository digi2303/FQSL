plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-registry-entry-attachments")
	testFabricApi("fabric-content-registries-v0")
}
