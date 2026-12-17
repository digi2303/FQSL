plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-tag-api-v1")
	testFabricApi("fabric-tag-api-v1")
}
