package net.tuchnyak.util;

import rife.template.Template;

/**
 * @author tuchnyak (George Shchennikov)
 */
public class BlockAppendHandler implements AutoCloseable {

    private final Template template;
    private final String contentVarName;
    private int count = 0;

    public BlockAppendHandler(Template template) {
        this.template = template;
        this.contentVarName = "";
    }

    public BlockAppendHandler(String contentVarName, Template template) {
        this.contentVarName = contentVarName;
        this.template = template;
    }

    public void setOrAppend(String name) {
        var varName = contentVarName.isBlank() ? name : contentVarName;
        setOrAppend(varName, name);
    }

    public void setOrAppend(String contentVarName, String blockName) {
        if (count == 0) {
            template.setBlock(contentVarName, blockName);
            count++;
        } else {
            template.appendBlock(contentVarName, blockName);
        }
    }

    @Override
    public void close() {
        if (!contentVarName.isBlank()) {
            template.removeValue(contentVarName);
        }
    }
}
