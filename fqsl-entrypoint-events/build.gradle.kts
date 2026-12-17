plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base")
	testFabricApi("fabric-lifecycle-events-v1", "fabric-networking-api-v1")
}
