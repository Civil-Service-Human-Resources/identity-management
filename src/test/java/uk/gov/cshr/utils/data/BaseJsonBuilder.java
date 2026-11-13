package uk.gov.cshr.utils.data;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

public class BaseJsonBuilder {
    protected final ObjectMapper mapper = new ObjectMapper();
    protected final ObjectNode root;

    public BaseJsonBuilder(ObjectNode root) {
        this.root = root;
    }

    public BaseJsonBuilder(String root) {
        this.root = mapper.readTree(root).withObject("/");
    }

    public BaseJsonBuilder() {
        this.root = mapper.createObjectNode();
    }

    protected ArrayNode getOrCreateArray(String fieldName) {
        JsonNode node = root.get(fieldName);
        if (node instanceof ArrayNode) {
            return (ArrayNode) node;
        }
        return root.putArray(fieldName);
    }

    public ObjectNode get() {
        return root;
    }

    public String build() {
        return root.toString();
    }
}
