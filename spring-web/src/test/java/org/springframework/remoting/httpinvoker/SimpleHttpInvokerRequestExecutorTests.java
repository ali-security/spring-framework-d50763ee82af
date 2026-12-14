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

package org.springframework.remoting.httpinvoker;

import java.net.HttpURLConnection;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link SimpleHttpInvokerRequestExecutor}.
 */
@SuppressWarnings("deprecation")
public class SimpleHttpInvokerRequestExecutorTests {

	@Test
	public void isGzipResponse() {
		SimpleHttpInvokerRequestExecutor executor = new SimpleHttpInvokerRequestExecutor();
		assertThat(executor.isGzipResponse(mockConnection("gzip"))).isTrue();
		assertThat(executor.isGzipResponse(mockConnection("GZIP"))).isTrue();
		assertThat(executor.isGzipResponse(mockConnection("identity"))).isFalse();
		assertThat(executor.isGzipResponse(mockConnection(null))).isFalse();
	}

	@Test // CVE-2024-38820
	public void isGzipResponseWithTurkishDefaultLocale() {
		SimpleHttpInvokerRequestExecutor executor = new SimpleHttpInvokerRequestExecutor();
		HttpURLConnection connection = mockConnection("GZIP");

		Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(new Locale("tr", "TR"));
		try {
			// "GZIP".toLowerCase() yields "gzıp" (dotless i) under the Turkish locale
			assertThat(executor.isGzipResponse(connection)).isTrue();
		}
		finally {
			Locale.setDefault(defaultLocale);
		}
	}

	private static HttpURLConnection mockConnection(String contentEncoding) {
		HttpURLConnection connection = mock(HttpURLConnection.class);
		given(connection.getHeaderField("Content-Encoding")).willReturn(contentEncoding);
		return connection;
	}

}
