plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base")
	testFabricApi("fabric-object-builder-api-v1")
}
