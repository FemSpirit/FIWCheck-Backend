package FemSpirit.fiwcheckbackend.belegung;

import FemSpirit.fiwcheckbackend.auth.util.JwtUtil;
import FemSpirit.fiwcheckbackend.belegung.controller.BelegungController;
import FemSpirit.fiwcheckbackend.belegung.dto.BelegungResponseDto;
import FemSpirit.fiwcheckbackend.belegung.service.BelegungService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@WebMvcTest(BelegungController.class)
class BelegungControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BelegungService belegungService;

    @MockitoBean
    private JwtUtil  jwtUtil;

    private static final String TOKEN = "test-token";
    private static final Long USER_ID = 1L;

    private BelegungResponseDto ersteBelegung;
    private BelegungResponseDto zweiteBelegung;

    @BeforeEach
    void setUp()
    {
        // Simuliert einen gültigen JWT-Token und setzt userId sowie Rolle für den Security-Filter
        // Interface Claims für JWT-Nutzdaten; per Mockito definieren wir userId und Rolle für den Test
        Claims claims = mock(Claims.class);
        given(jwtUtil.getClaims(TOKEN)).willReturn(claims);
        given(claims.get("user_id")).willReturn(USER_ID);
        given(claims.get("token")).willReturn(TOKEN);

        ersteBelegung = new BelegungResponseDto();
        ersteBelegung.setBelegungId(10L);
        ersteBelegung.setStatus("bestanden");
        ersteBelegung.setTeilnote(BigDecimal.valueOf(1.7));
        ersteBelegung.setVersuchsnummer(1);
        ersteBelegung.setModulId(5L);
        ersteBelegung.setModulnummer("B11");
        ersteBelegung.setModulName("Programmierung");
        ersteBelegung.setEcts(5);

        zweiteBelegung = new BelegungResponseDto();
        zweiteBelegung.setBelegungId(11L);
        zweiteBelegung.setStatus("belegt");
        zweiteBelegung.setTeilnote(null);
        zweiteBelegung.setVersuchsnummer(1);
        zweiteBelegung.setModulId(6L);
        zweiteBelegung.setModulName("Rechnerarchitektur / Betriebssysteme");
        zweiteBelegung.setEcts(6);
    }



}
