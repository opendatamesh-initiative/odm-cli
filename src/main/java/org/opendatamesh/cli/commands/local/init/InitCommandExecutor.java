package org.opendatamesh.cli.commands.local.init;

import org.opendatamesh.cli.commands.PicoCliCommandExecutor;
import org.opendatamesh.cli.configs.OdmCliConfiguration;
import org.opendatamesh.cli.usecases.init.DataProductDescriptorInitializerCommand;
import org.opendatamesh.cli.usecases.init.DataProductDescriptorInitializerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InitCommandExecutor extends PicoCliCommandExecutor {

    private final DataProductDescriptorInitializerFactory dataProductDescriptorInitializerFactory;

    private final Map<String, String> importSchemaCommandParams = new HashMap<>();

    public InitCommandExecutor(
            OdmCliConfiguration odmCliConfiguration,
            DataProductDescriptorInitializerFactory dataProductDescriptorInitializerFactory
    ) {
        super(odmCliConfiguration);
        this.dataProductDescriptorInitializerFactory = dataProductDescriptorInitializerFactory;
    }

    @Override
    protected void handleRequiredOptions(Boolean interactive) {
        List<String> requiredOptionKeys = List.of("domain", "name");
        for (String requiredOptionKey : requiredOptionKeys) {
            if (!importSchemaCommandParams.containsKey(requiredOptionKey)) {
                if (interactive) {
                    String value = System.console().readLine(String.format("Enter value for %s: ", requiredOptionKey));
                    setImportSchemaCommandParam(requiredOptionKey, value);
                } else {
                    throw new IllegalStateException("Missing value for required parameter: " + requiredOptionKey);
                }
            }
        }
    }

    @Override
    protected void executeUseCase() {
        DataProductDescriptorInitializerCommand command = new DataProductDescriptorInitializerCommand(
                importSchemaCommandParams.get("domain"),
                importSchemaCommandParams.get("name"),
                importSchemaCommandParams.get("displayName"),
                importSchemaCommandParams.get("descriptorVersion"),
                importSchemaCommandParams.get("fullyQualifiedName"),
                importSchemaCommandParams.get("description"),
                importSchemaCommandParams.get("ownerId"),
                importSchemaCommandParams.get("ownerName"),
                importSchemaCommandParams.get("teamId"),
                importSchemaCommandParams.get("teamName"),
                importSchemaCommandParams.get("outputFile"),
                importSchemaCommandParams.containsKey("force")
        );
        dataProductDescriptorInitializerFactory.buildDataProductDescriptorInitializer(command, descriptor -> { }).execute();
    }

    public void setImportSchemaCommandParam(String commandName, String commandValue) {
        if (commandValue == null) {
            return;
        }
        this.importSchemaCommandParams.put(commandName, commandValue);
    }
}
