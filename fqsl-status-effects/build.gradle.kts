plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-entity-events-v1")
	testFabricApi("fabric-entity-events-v1")
}
