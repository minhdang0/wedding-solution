package com.invitation;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;

@SpringBootTest(properties = {
    "spring.datasource.url=${WEDDING_TEST_URL}",
    "app.admin.email=admin@example.test", "app.admin.password=TestPass123",
    "spring.profiles.active=dev"
})
@EnabledIfEnvironmentVariable(named="WEDDING_TEST_URL", matches="jdbc:postgresql:.*")
@AutoConfigureMockMvc
class BackendIntegrationTest {
    private static final String ADMIN_LOGIN = """
            {"email":"Admin@example.test","password":"TestPass123"}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType("application/json").content(body);
    }

    @Test
    void catalogAndSession() throws Exception {
        assertThat(jdbc.queryForObject("select count(*) from templates where current_version_id is not null", Integer.class))
                .isGreaterThanOrEqualTo(8);
        assertThat(jdbc.queryForObject("select card_limit from plans where code='premium'", Integer.class)).isEqualTo(2);
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("_csrf")));
        mvc.perform(formLogin().user("email","admin@example.test").password("TestPass123"))
                .andExpect(redirectedUrl("/admin"));
    }

    /** Gửi CSRF token giống frontend: cookie XSRF-TOKEN và header X-XSRF-TOKEN. */
    private MockHttpServletRequestBuilder xsrf(MockHttpServletRequestBuilder request, Cookie csrf) {
        return request.cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue());
    }

    private Cookie csrfCookie() throws Exception {
        return mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk())
                .andExpect(cookie().httpOnly("XSRF-TOKEN", false)).andReturn().getResponse().getCookie("XSRF-TOKEN");
    }

    @Test
    void loginSetsHttpOnlyCookiesAndHidesTokens() throws Exception {
        Cookie csrf = csrfCookie();
        var response = mvc.perform(xsrf(json(post("/api/auth/login"), ADMIN_LOGIN), csrf)).andExpect(status().isOk())
                .andExpect(cookie().httpOnly("accessToken", true)).andExpect(cookie().path("accessToken", "/api"))
                .andExpect(cookie().maxAge("accessToken", 900))
                .andExpect(cookie().sameSite("accessToken", "Strict"))
                .andExpect(cookie().httpOnly("refreshToken", true)).andExpect(cookie().path("refreshToken", "/api/auth"))
                .andExpect(cookie().maxAge("refreshToken", 14 * 24 * 3600))
                .andExpect(cookie().sameSite("refreshToken", "Strict"))
                .andExpect(jsonPath("$.data.email").value("admin@example.test"))
                .andReturn().getResponse();
        assertThat(response.getContentAsString())
                .doesNotContain(response.getCookie("accessToken").getValue())
                .doesNotContain(response.getCookie("refreshToken").getValue());
    }

    @Test
    void csrfIsRequiredEvenWithLoginCookie() throws Exception {
        Cookie csrf = csrfCookie();
        mvc.perform(json(post("/api/auth/login"), ADMIN_LOGIN)).andExpect(status().isForbidden());
        Cookie access = mvc.perform(xsrf(json(post("/api/auth/login"), ADMIN_LOGIN), csrf))
                .andReturn().getResponse().getCookie("accessToken");
        mvc.perform(json(post("/api/users"), "{}").cookie(access)).andExpect(status().isForbidden());
        mvc.perform(json(post("/api/users"), "{}").cookie(access, csrf)).andExpect(status().isForbidden());
        mvc.perform(xsrf(json(post("/api/users"), "{}"), csrf).cookie(access)).andExpect(status().isBadRequest());
    }

    @Test
    void brokenAccessCookieDoesNotBlockLogin() throws Exception {
        Cookie broken = new Cookie("accessToken", "broken");
        mvc.perform(get("/api/auth/me").cookie(broken)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/csrf").cookie(broken)).andExpect(status().isOk());
        mvc.perform(xsrf(json(post("/api/auth/login"), ADMIN_LOGIN), csrfCookie()).cookie(broken))
                .andExpect(status().isOk());
    }

    @Test
    void jwtAndUsers() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.success").value(false));
        Cookie csrf = csrfCookie();
        var admin = mvc.perform(xsrf(json(post("/api/auth/login"), ADMIN_LOGIN), csrf))
                .andExpect(status().isOk()).andReturn().getResponse();
        Cookie access = admin.getCookie("accessToken");
        Cookie refresh = admin.getCookie("refreshToken");
        mvc.perform(get("/api/auth/me").cookie(access)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access.getValue()))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").cookie(new Cookie("accessToken", refresh.getValue())))
                .andExpect(status().isUnauthorized());
        mvc.perform(xsrf(post("/api/auth/refresh"), csrf)).andExpect(status().isUnauthorized());
        mvc.perform(xsrf(post("/api/auth/refresh"), csrf).cookie(refresh)).andExpect(status().isOk())
                .andExpect(cookie().httpOnly("accessToken", true)).andExpect(cookie().doesNotExist("refreshToken"))
                .andExpect(jsonPath("$.data").value(org.hamcrest.Matchers.nullValue()));
        mvc.perform(xsrf(post("/api/auth/refresh"), csrf).cookie(new Cookie("refreshToken", access.getValue())))
                .andExpect(status().isUnauthorized());
        String email = java.util.UUID.randomUUID()+"@example.test";
        String create = """
                {"email":"%s","fullName":"Example","password":"Pass12345","role":"USER"}
                """.formatted(email);
        var result = mvc.perform(json(xsrf(post("/api/users"),csrf),create).cookie(access))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andReturn().getResponse();
        String path = result.getHeader("Location");
        long id = mapper.readTree(result.getContentAsString()).at("/data/id").asLong();
        mvc.perform(json(xsrf(post("/api/users"),csrf),create).cookie(access)).andExpect(status().isConflict());
        Long self = jdbc.queryForObject("select id from users where email='admin@example.test'", Long.class);
        mvc.perform(xsrf(delete("/api/users/"+self+"?updateCount=0"),csrf).cookie(access))
                .andExpect(status().isBadRequest());
        mvc.perform(json(xsrf(patch("/api/users/"+self+"/access"),csrf), """
                {"role":"USER","status":"ACTIVE","updateCount":0}
                """).cookie(access)).andExpect(status().isBadRequest());
        var user = mvc.perform(xsrf(json(post("/api/auth/login"),create),csrf)).andExpect(status().isOk())
                .andReturn().getResponse();
        mvc.perform(get(path).cookie(user.getCookie("accessToken")))
                .andExpect(status().isForbidden());
        String edit = """
                {"id":%d,"newEmail":"%s","fullName":"Updated","password":"","updateCount":0}
                """.formatted(id,email);
        mvc.perform(json(xsrf(put("/api/users"),csrf),edit).cookie(access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.updateCount").value(1));
        mvc.perform(json(xsrf(put("/api/users"),csrf),edit).cookie(access)).andExpect(status().isConflict());
        mvc.perform(json(xsrf(put("/api/auth/password"),csrf), """
                {"currentPassword":"Pass12345","password":"Pass123456"}
                """).cookie(user.getCookie("accessToken"))).andExpect(status().isOk());
        mvc.perform(xsrf(post("/api/auth/refresh"),csrf).cookie(user.getCookie("refreshToken")))
                .andExpect(status().isUnauthorized());
        mvc.perform(xsrf(delete(path+"?updateCount=2"),csrf).cookie(access)).andExpect(status().isOk());
        mvc.perform(get(path).cookie(access)).andExpect(status().isNotFound());
        mvc.perform(xsrf(post("/api/auth/logout"),csrf).cookie(refresh)).andExpect(status().isOk())
                .andExpect(cookie().maxAge("accessToken", 0)).andExpect(cookie().maxAge("refreshToken", 0));
        mvc.perform(xsrf(post("/api/auth/refresh"),csrf).cookie(refresh)).andExpect(status().isUnauthorized());
        mvc.perform(xsrf(post("/api/auth/logout"),csrf)).andExpect(status().isOk());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void premiumSupportsTwoCardsWithOnePayment() {
        Long owner = jdbc.queryForObject("select id from users where email='admin@example.test'", Long.class);
        var cards = jdbc.queryForList("""
                insert into cards(owner_id, template_id, template_version_id, subdomain)
                select ?,id,current_version_id,'wedding-'||id from templates order by id limit 2 returning id
                """, Long.class, owner);
        Long order = jdbc.queryForObject("""
                insert into orders(order_code,user_id,card_id,plan_id,amount)
                select 'premium-test',?,?,id,price from plans where code='premium' returning id
                """, Long.class, owner, cards.get(0));
        jdbc.update("insert into order_cards(order_id,user_id,card_id,slot) values(?,?,?,2)",
                order,owner,cards.get(1));
        assertThat(jdbc.update("""
                insert into deployments(order_id,card_id)
                select order_id,card_id from order_cards where order_id=?
                """,order)).isEqualTo(2);
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void weddingDataRoundTripsAsStringAndPublishedCopyStaysIndependent() throws Exception {
        String weddingData = """
                {"data":{"parent_name":"Ông Nguyễn Minh Hoàng","album":["01.webp","02.webp"]}}
                """;
        Long id = jdbc.queryForObject("""
                INSERT INTO cards(owner_id, template_id, template_version_id, wedding_data)
                SELECT u.id, t.id, t.current_version_id, CAST(? AS jsonb)
                FROM users u CROSS JOIN templates t
                WHERE u.email='admin@example.test' AND t.code='wek-xuan'
                RETURNING id
                """, Long.class, weddingData);
        String saved = jdbc.queryForObject("SELECT wedding_data FROM cards WHERE id=?",
                (rs, row) -> rs.getString("wedding_data"), id);
        assertThat(mapper.readTree(saved)).isEqualTo(mapper.readTree(weddingData));
        jdbc.update("""
                INSERT INTO card_publications(card_id,template_id,template_version_id,publication_no,data_snapshot)
                SELECT id,template_id,template_version_id,1,wedding_data FROM cards WHERE id=?
                """, id);
        jdbc.update("""
                UPDATE cards SET subdomain='test-json-card',status='PUBLISHED',
                    published_at=now(),wedding_data='{}'::jsonb WHERE id=?
                """, id);
        jdbc.update("INSERT INTO deployments(card_id) VALUES (?)", id);
        String published = jdbc.queryForObject("""
                SELECT data_snapshot::text FROM v_public_card WHERE subdomain='test-json-card'
                """, String.class);
        assertThat(mapper.readTree(published)).isEqualTo(mapper.readTree(weddingData));
    }
}
