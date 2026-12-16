plugins {
	id("fqsl.module")
}

fqsl {
	module("fqsl-base")
	fabricApi("fabric-api-base", "fabric-lifecycle-events-v1", "fabric-registry-sync-v0")
}
