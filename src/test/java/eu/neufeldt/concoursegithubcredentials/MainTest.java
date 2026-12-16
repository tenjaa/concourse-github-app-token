package eu.neufeldt.concoursegithubcredentials;

import eu.neufeldt.concoursegithubcredentials.model.InRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.*;
import java.net.URI;
import java.security.GeneralSecurityException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MainTest {

    private final InputStream stdinDefault = System.in;
    private final PrintStream stdoutDefault = System.out;
    private ByteArrayInputStream stdin;
    private ByteArrayOutputStream stdout;

    @BeforeEach
    void setUp() {
        stdout = new ByteArrayOutputStream();
        stdin = new ByteArrayInputStream("{}".getBytes());
        System.setIn(stdin);
        System.setOut(new PrintStream(stdout));
    }

    @AfterEach
    void tearDown() {
        System.setOut(stdoutDefault);
        System.setIn(stdinDefault);
    }

    @Test
    void printOutputToStdout() throws InterruptedException, GeneralSecurityException, IOException {
        // when
        Main.main(new String[]{"CHECK"});

        // then
        assertThat(stdout.toString()).isEqualTo("[]");
    }

    @Test
    void usesGitHubPublicApiWhenApiUrlIsOmitted() {
        InRequest request = Main.GSON.fromJson("{\"source\":{\"appId\":123}}", InRequest.class);

        assertThat(Main.apiBaseUri(request.source.apiUrl)).isEqualTo(URI.create("https://api.github.com/"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://github.example.com/api/v3", "https://github.example.com/api/v3/"})
    void preservesEnterpriseApiPrefix(String apiUrl) {
        String json = "{\"source\":{\"appId\":123,\"apiUrl\":\"" + apiUrl + "\"}}";
        InRequest request = Main.GSON.fromJson(json, InRequest.class);

        assertThat(Main.apiBaseUri(request.source.apiUrl)).isEqualTo(URI.create("https://github.example.com/api/v3/"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "http://github.example.com", "/api/v3", "https://invalid host/api/v3",
            "https://user@github.example.com", "https://github.example.com?query", "https://github.example.com#fragment"})
    void rejectsInvalidApiUrl(String apiUrl) {
        assertThatIllegalArgumentException().isThrownBy(() -> Main.apiBaseUri(apiUrl))
                .withMessageContaining("source.apiUrl must be an absolute HTTPS URL");
    }
}
