/*
 * Copyright 2021 The Quilt Project
 * Copyright 2026 digi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.digi.fqsl.datacallback.api.predicate;

import java.util.function.Predicate;

import com.mojang.serialization.MapCodec;

import com.digi.fqsl.datacallback.api.CodecAware;
import com.digi.fqsl.datacallback.api.CodecMap;

public interface CodecAwarePredicate<T> extends Predicate<T>, CodecAware {
	// A codec map with the built-in predicates: fqsl:always, fqsl:never, fqsl:and, fqsl:or and fqsl:not.
	static <T> CodecMap<CodecAwarePredicate<T>> createCodecMap() {
		CodecMap<CodecAwarePredicate<T>> codecs = new CodecMap<>();
		codecs.register(AlwaysPredicate.CODEC_ID, MapCodec.unit(new AlwaysPredicate<>()));
		codecs.register(NeverPredicate.CODEC_ID, MapCodec.unit(new NeverPredicate<>()));
		codecs.register(AndPredicate.CODEC_ID, AndPredicate.codec(codecs.codec()));
		codecs.register(OrPredicate.CODEC_ID, OrPredicate.codec(codecs.codec()));
		codecs.register(NotPredicate.CODEC_ID, NotPredicate.codec(codecs.codec()));
		return codecs;
	}
}
