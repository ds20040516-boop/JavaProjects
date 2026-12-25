package com.advocate.diary;

import org.junit.jupiter.api.Test;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.JsonPathExpectationsHelper;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:diary;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"app.security.username=test-user",
		"app.security.password-hash={noop}test-password",
		"app.security.remember-me-key=test-only-remember-me-key"
})
class DiaryApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	@WithMockUser
	void csrfEndpointReturnsUncachedTokenForBrowserClient() throws Exception {
		mockMvc.perform(get("/csrf"))
				.andExpect(status().isOk())
				.andExpect(header().string("Cache-Control", "no-store"))
				.andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
				.andExpect(jsonPath("$.token").value(not(emptyString())));
	}

	@Test
	void rejectsStateChangingRequestWithoutCsrfToken() throws Exception {
		mockMvc.perform(post("/diary/cases").contentType("application/json").content("{}"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser
	void browserCanSubmitMutationWithCsrfCookieAndHeader() throws Exception {
		MvcResult tokenResponse = mockMvc.perform(get("/csrf")).andExpect(status().isOk()).andReturn();
		String token = (String) new JsonPathExpectationsHelper("$.token")
				.evaluateJsonPath(tokenResponse.getResponse().getContentAsString());
		Cookie csrfCookie = tokenResponse.getResponse().getCookie("XSRF-TOKEN");
		assertNotNull(csrfCookie);

		mockMvc.perform(post("/diary/clients")
					.cookie(csrfCookie)
						.header("X-XSRF-TOKEN", token)
						.contentType("application/json")
						.content("{\"fullName\":\"CSRF Test Client\"}"))
				.andExpect(status().isCreated());
	}

}
