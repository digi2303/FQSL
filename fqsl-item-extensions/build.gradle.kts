plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	module("fqsl-entity-spawn-data")
	fabricApi("fabric-api-base", "fabric-item-api-v1", "fabric-rendering-v1")
	testFabricApi("fabric-item-api-v1")
}
