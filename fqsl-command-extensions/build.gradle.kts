plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-command-api-v2")
	testFabricApi("fabric-command-api-v2")
}
