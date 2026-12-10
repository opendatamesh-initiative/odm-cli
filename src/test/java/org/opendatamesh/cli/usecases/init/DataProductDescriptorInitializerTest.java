package org.opendatamesh.cli.usecases.init;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.opendatamesh.dpds.model.DataProductVersion;
import org.opendatamesh.dpds.model.info.Info;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class DataProductDescriptorInitializerTest {

    @Test
    public void testInitDescriptorWithAllOptions() {
        DataProductDescriptorInitializerParserOutboundPort parserOutboundPort = mock(DataProductDescriptorInitializerParserOutboundPort.class);
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                "domain", "name", "Display Name", "2.0.0", "urn:dp:domain:name",
                "a description", "owner@test.com", "Owner", null, null, "out.json", true
        );
        AtomicReference<DataProductVersion> presented = new AtomicReference<>();

        new DataProductDescriptorInitializer(command, presented::set, parserOutboundPort).execute();

        assertThat(presented.get().getDataProductDescriptor()).isEqualTo("1.1.0");
        Info info = presented.get().getInfo();
        assertThat(info.getDomain()).isEqualTo("domain");
        assertThat(info.getName()).isEqualTo("name");
        assertThat(info.getDisplayName()).isEqualTo("Display Name");
        assertThat(info.getVersion()).isEqualTo("2.0.0");
        assertThat(info.getFullyQualifiedName()).isEqualTo("urn:dp:domain:name");
        assertThat(info.getDescription()).isEqualTo("a description");
        assertThat(info.getOwner().getId()).isEqualTo("owner@test.com");
        assertThat(info.getOwner().getName()).isEqualTo("Owner");
        assertThat(info.getAdditionalProperties()).doesNotContainKey("team");
        verify(parserOutboundPort).saveObject(presented.get(), "out.json", true);
    }

    @Test
    public void testInitDescriptorAppliesDefaults() {
        DataProductDescriptorInitializerParserOutboundPort parserOutboundPort = mock(DataProductDescriptorInitializerParserOutboundPort.class);
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                "domain", "name", null, "1.0.0", null,
                null, null, null, null, null, "out.yaml", false
        );
        AtomicReference<DataProductVersion> presented = new AtomicReference<>();

        new DataProductDescriptorInitializer(command, presented::set, parserOutboundPort).execute();

        Info info = presented.get().getInfo();
        assertThat(info.getDisplayName()).isEqualTo("name");
        assertThat(info.getFullyQualifiedName()).isEqualTo("urn:dpds:domain:dataproducts:name:1");
        assertThat(info.getOwner().getId()).isEqualTo("{defaultOwnerId}");
        assertThat(info.getOwner().getName()).isEqualTo("{defaultOwnerName}");
        assertThat(presented.get().getInterfaceComponents()).isNotNull();
        verify(parserOutboundPort).saveObject(presented.get(), "out.yaml", false);
    }

    @Test
    public void testInitDescriptorWithTeamAddsTheOwnerAsMember() {
        DataProductDescriptorInitializerParserOutboundPort parserOutboundPort = mock(DataProductDescriptorInitializerParserOutboundPort.class);
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                "domain", "name", null, "1.0.0", null,
                null, "john.doe@company.com", "John Doe", "sales-analytics", "Sales Analytics", "out.json", true
        );
        AtomicReference<DataProductVersion> presented = new AtomicReference<>();

        new DataProductDescriptorInitializer(command, presented::set, parserOutboundPort).execute();

        assertThat(presented.get().getDataProductDescriptor()).isEqualTo("1.1.0");
        JsonNode team = presented.get().getInfo().getAdditionalProperties().get("team");
        assertThat(team.get("id").asText()).isEqualTo("sales-analytics");
        assertThat(team.get("name").asText()).isEqualTo("Sales Analytics");
        assertThat(team.get("members")).hasSize(1);
        JsonNode member = team.get("members").get(0);
        assertThat(member.get("username").asText()).isEqualTo("john.doe@company.com");
        assertThat(member.get("name").asText()).isEqualTo("John Doe");
        assertThat(member.get("role").asText()).isEqualTo("owner");
    }

    @Test
    public void testInitDescriptorWithBlankTeamIdHasNoTeam() {
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                "domain", "name", null, "1.0.0", null,
                null, null, null, " ", "Sales Analytics", "out.json", true
        );
        AtomicReference<DataProductVersion> presented = new AtomicReference<>();

        new DataProductDescriptorInitializer(command, presented::set, mock(DataProductDescriptorInitializerParserOutboundPort.class)).execute();

        assertThat(presented.get().getInfo().getAdditionalProperties()).doesNotContainKey("team");
    }

    @Test
    public void testDefaultFullyQualifiedNameUsesTheMajorVersion() {
        assertThat(initDefaultFullyQualifiedName("2.3.4")).isEqualTo("urn:dpds:domain:dataproducts:name:2");
    }

    @Test
    public void testDefaultFullyQualifiedNameWithoutVersionHasNoVersionSegment() {
        assertThat(initDefaultFullyQualifiedName(null)).isEqualTo("urn:dpds:domain:dataproducts:name");
        assertThat(initDefaultFullyQualifiedName("draft")).isEqualTo("urn:dpds:domain:dataproducts:name");
    }

    private String initDefaultFullyQualifiedName(String descriptorVersion) {
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                "domain", "name", null, descriptorVersion, null,
                null, null, null, null, null, "out.json", true
        );
        AtomicReference<DataProductVersion> presented = new AtomicReference<>();
        new DataProductDescriptorInitializer(command, presented::set, mock(DataProductDescriptorInitializerParserOutboundPort.class)).execute();
        return presented.get().getInfo().getFullyQualifiedName();
    }
}
