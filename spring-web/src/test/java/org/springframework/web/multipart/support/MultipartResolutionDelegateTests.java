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

package org.springframework.web.multipart.support;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import org.springframework.web.testfixture.servlet.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MultipartResolutionDelegate}.
 */
class MultipartResolutionDelegateTests {

	@Test
	void isMultipartRequest() {
		assertThat(MultipartResolutionDelegate.isMultipartRequest(request("multipart/form-data"))).isTrue();
		assertThat(MultipartResolutionDelegate.isMultipartRequest(request("MULTIPART/FORM-DATA"))).isTrue();
		assertThat(MultipartResolutionDelegate.isMultipartRequest(request("application/json"))).isFalse();
		assertThat(MultipartResolutionDelegate.isMultipartRequest(request(null))).isFalse();
	}

	@Test // CVE-2024-38820
	void isMultipartRequestWithTurkishDefaultLocale() {
		MockHttpServletRequest request = request("MULTIPART/FORM-DATA; boundary=xyz");

		Locale defaultLocale = Locale.getDefault();
		Locale.setDefault(new Locale("tr", "TR"));
		try {
			// "MULTIPART".toLowerCase() yields "multıpart" (dotless i) under the Turkish locale
			assertThat(MultipartResolutionDelegate.isMultipartRequest(request)).isTrue();
		}
		finally {
			Locale.setDefault(defaultLocale);
		}
	}

	private static MockHttpServletRequest request(String contentType) {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/upload");
		request.setContentType(contentType);
		return request;
	}

}
