plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-networking-api-v1")
	testFabricApi("fabric-object-builder-api-v1")
}
