plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-item-api-v1")
	testFabricApi("fabric-item-api-v1")
}
