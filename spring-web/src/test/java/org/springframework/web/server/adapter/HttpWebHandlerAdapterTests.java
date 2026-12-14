/*
 * Copyright 2002-2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.web.server.adapter;

import java.io.IOException;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import org.springframework.web.server.WebHandler;
import org.springframework.web.testfixture.http.server.reactive.MockServerHttpRequest;
import org.springframework.web.testfixture.http.server.reactive.MockServerHttpResponse;

/**
 * Unit tests for {@link HttpWebHandlerAdapter}.
 */
class HttpWebHandlerAdapterTests {

	@Test
	void disconnectedClientErrorAfterCommit() {
		StepVerifier.create(handleWithErrorAfterCommit(new IOException("Broken pipe"))).verifyComplete();
		StepVerifier.create(handleWithErrorAfterCommit(new IOException("Connection reset by peer"))).verifyComplete();
		StepVerifier.create(handleWithErrorAfterCommit(new IllegalStateException("boo")))
				.expectErrorMessage("boo")
				.verify();
	}

	@Test // CVE-2024-38820
	void disconnectedClientErrorAfterCommitWithTurkishDefaultLocale() {
		Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(new Locale("tr", "TR"));
		try {
			// "PIPE" / "CONNECTION".toLowerCase() yield "pıpe" / "connectıon" (dotless i) under the Turkish locale
			StepVerifier.create(handleWithErrorAfterCommit(new IOException("BROKEN PIPE"))).verifyComplete();
			StepVerifier.create(handleWithErrorAfterCommit(new IOException("CONNECTION RESET BY PEER")))
					.verifyComplete();
		}
		finally {
			Locale.setDefault(defaultLocale);
		}
	}

	private static Mono<Void> handleWithErrorAfterCommit(Throwable error) {
		WebHandler handler = exchange -> exchange.getResponse().setComplete().then(Mono.error(error));
		HttpWebHandlerAdapter adapter = new HttpWebHandlerAdapter(handler);
		return adapter.handle(MockServerHttpRequest.get("/").build(), new MockServerHttpResponse());
	}

}
