package org.opendatamesh.cli.usecases.init;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opendatamesh.dpds.model.DataProductVersion;
import org.opendatamesh.dpds.model.info.Info;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class DataProductDescriptorInitializerParserOutboundPortImplTest {

    @TempDir
    Path tempDir;

    @Test
    public void testSavedDescriptorKeepsTheTeam() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        DataProductVersion descriptor = new DataProductVersion();
        descriptor.setDataProductDescriptor("1.1.0");
        Info info = new Info();
        info.setName("name");
        info.addAdditionalProperty("team", mapper.readTree("""
                {"id": "sales-analytics", "members": [{"username": "john.doe@company.com", "role": "owner"}]}
                """));
        descriptor.setInfo(info);
        Path outputFile = tempDir.resolve("data-product-descriptor.json");

        new DataProductDescriptorInitializerParserOutboundPortImpl(null).saveObject(descriptor, outputFile.toString(), true);

        JsonNode saved = mapper.readTree(outputFile.toFile());
        assertThat(saved.get("dataProductDescriptor").asText()).isEqualTo("1.1.0");
        assertThat(saved.get("info").get("team").get("id").asText()).isEqualTo("sales-analytics");
        assertThat(saved.get("info").get("team").get("members").get(0).get("role").asText()).isEqualTo("owner");
    }
}
