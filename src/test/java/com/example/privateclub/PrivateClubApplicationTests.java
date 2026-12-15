package com.example.privateclub;

import com.example.privateclub.entity.Guest;
import com.example.privateclub.entity.QrCode;
import com.example.privateclub.repository.GuestRepository;
import com.example.privateclub.repository.QrCodeRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=${PRIVATE_CLUB_TEST_DB_URL}",
        "spring.datasource.username=${PRIVATE_CLUB_TEST_DB_USER:club_user}",
        "spring.datasource.password=${PRIVATE_CLUB_TEST_DB_PASSWORD:}"
})
@EnabledIfEnvironmentVariable(named = "PRIVATE_CLUB_TEST_DB_URL", matches = "jdbc:postgresql:.+")
class PrivateClubApplicationTests {

    private static final String GUEST_PATH = "/api/guests";
    private static final String QR_PATH = "/api/qr";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private GuestRepository guests;

    @Autowired
    private QrCodeRepository codes;

    private MockMvc mvc;
    private Long guestId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterEach
    void deleteTestGuest() {
        if (guestId != null && guests.existsById(guestId)) {
            guests.deleteById(guestId);
        }
    }

    @Test
    void createsReadsUpdatesAndDeletesGuest() throws Exception {
        String body = mvc.perform(post(GUEST_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Интеграционный тест"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        guestId = id.longValue();
        assertThat(guests.findById(guestId)).get()
                .extracting(Guest::getName).isEqualTo("Интеграционный тест");

        mvc.perform(get(GUEST_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mvc.perform(get(GUEST_PATH).param("id", guestId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guestId));
        mvc.perform(put(GUEST_PATH + "/{id}", guestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Новое имя"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(get(GUEST_PATH + "/{id}", guestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое имя"));

        mvc.perform(delete(GUEST_PATH + "/{id}", guestId))
                .andExpect(status().isNoContent());
        assertThat(guests.existsById(guestId)).isFalse();
    }

    @Test
    void validatesGuestNameAndQrUpdateBody() throws Exception {
        mvc.perform(post(GUEST_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" "}
                                """))
                .andExpect(status().isBadRequest());
        mvc.perform(put(QR_PATH + "/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownQrCode() throws Exception {
        mvc.perform(get(QR_PATH + "/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("QR not found"));
    }

    @Test
    void keepsOnlyOneActiveQrCodeWhenIssuingAndReactivating() throws Exception {
        createGuest();
        UUID firstId = issueCode();
        UUID firstToken = codes.findById(firstId).orElseThrow().getToken();
        UUID secondId = issueCode();

        assertThat(codes.findById(firstId).orElseThrow().isActive()).isFalse();
        assertThat(codes.findById(secondId).orElseThrow().isActive()).isTrue();

        mvc.perform(put(QR_PATH + "/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"active":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        QrCode reactivated = codes.findById(firstId).orElseThrow();
        assertThat(reactivated.isActive()).isTrue();
        assertThat(reactivated.getToken()).isNotEqualTo(firstToken);
        assertThat(codes.findById(secondId).orElseThrow().isActive()).isFalse();
    }

    @Test
    void entryConsumesTokenAndPersistsOneReplacement() throws Exception {
        createGuest();
        UUID codeId = issueCode();
        UUID token = codes.findById(codeId).orElseThrow().getToken();
        String requestBody = "\"" + token + "\"";

        String response = mvc.perform(post(QR_PATH + "/enter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guestId").value(guestId))
                .andExpect(jsonPath("$.name").value("Гость для проверки QR"))
                .andReturn().getResponse().getContentAsString();
        UUID replacement = UUID.fromString(JsonPath.read(response, "$.token"));
        assertThat(replacement).isNotEqualTo(token);

        mvc.perform(post(QR_PATH + "/enter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());

        assertThat(codes.findById(codeId).orElseThrow().isActive()).isFalse();
        assertThat(codes.findByGuestId(guestId))
                .hasSize(2)
                .filteredOn(QrCode::isActive)
                .extracting(QrCode::getToken)
                .containsExactly(replacement);
    }

    private void createGuest() {
        Guest guest = new Guest();
        guest.setName("Гость для проверки QR");
        guestId = guests.save(guest).getId();
    }

    private UUID issueCode() throws Exception {
        String body = mvc.perform(post(QR_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(guestId.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(JsonPath.read(body, "$.id"));
    }
}
