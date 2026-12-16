plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-resource-loader-v1", "fabric-lifecycle-events-v1", "fabric-networking-api-v1")
}
