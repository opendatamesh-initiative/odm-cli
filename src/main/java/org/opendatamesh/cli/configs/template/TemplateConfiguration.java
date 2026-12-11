package org.opendatamesh.cli.configs.template;

public class TemplateConfiguration {
    private TemplateOwner owner;
    private TemplateTeam team;
    public TemplateOwner getOwner() {
        return owner;
    }
    public void setOwner(TemplateOwner owner) {
        this.owner = owner;
    }
    public TemplateTeam getTeam() {
        return team;
    }
    public void setTeam(TemplateTeam team) {
        this.team = team;
    }
}
