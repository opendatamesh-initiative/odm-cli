package org.opendatamesh.cli.usecases.descriptorvalidator;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DescriptorValidatorParserOutboundPortImplTest {

    @TempDir
    Path tempDir;

    @Test
    public void testDescriptorFileChecks() throws IOException {
        Path emptyFile = Files.createFile(tempDir.resolve("empty.json"));
        Path descriptorFile = Files.writeString(tempDir.resolve("descriptor.json"), "{}");

        assertThat(new DescriptorValidatorParserOutboundPortImpl(tempDir.resolve("nope.json").toString()).descriptorExists()).isFalse();
        assertThat(new DescriptorValidatorParserOutboundPortImpl(tempDir.toString()).isDescriptorDirectory()).isTrue();
        assertThat(new DescriptorValidatorParserOutboundPortImpl(emptyFile.toString()).isDescriptorEmpty()).isTrue();

        DescriptorValidatorParserOutboundPortImpl parserOutboundPort = new DescriptorValidatorParserOutboundPortImpl(descriptorFile.toString());
        assertThat(parserOutboundPort.descriptorExists()).isTrue();
        assertThat(parserOutboundPort.isDescriptorDirectory()).isFalse();
        assertThat(parserOutboundPort.isDescriptorEmpty()).isFalse();
    }

    @Test
    public void testDpds110DescriptorKeepsTheTeam() throws IOException {
        Path descriptorFile = Files.writeString(tempDir.resolve("descriptor.json"), """
                {
                  "dataProductDescriptor": "1.1.0",
                  "info": {
                    "name": "name",
                    "version": "1.0.0",
                    "owner": {"id": "john.doe@company.com"},
                    "team": {
                      "id": "sales-analytics",
                      "name": "Sales Analytics",
                      "members": [
                        {"username": "john.doe@company.com", "role": "owner"},
                        {"username": "jane.doe@company.com", "role": "data steward", "dateIn": "2026-01-10"}
                      ]
                    }
                  }
                }
                """);

        JsonNode descriptor = new DescriptorValidatorParserOutboundPortImpl(descriptorFile.toString()).getCanonicalRawDescriptor();

        assertThat(descriptor.get("dataProductDescriptor").asText()).isEqualTo("1.1.0");
        JsonNode team = descriptor.get("info").get("team");
        assertThat(team.get("id").asText()).isEqualTo("sales-analytics");
        assertThat(team.get("members")).hasSize(2);
        assertThat(team.get("members").get(1).get("role").asText()).isEqualTo("data steward");
        assertThat(team.get("members").get(1).get("dateIn").asText()).isEqualTo("2026-01-10");
    }

    @Test
    public void testInvalidDescriptorPath() {
        DescriptorValidatorParserOutboundPortImpl parserOutboundPort = new DescriptorValidatorParserOutboundPortImpl("invalid\0path.json");

        assertThatThrownBy(parserOutboundPort::descriptorExists)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("Invalid descriptor root path: ");
    }
}
