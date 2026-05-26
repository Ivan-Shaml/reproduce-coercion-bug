package org.example;

import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

class Example {
  private final ObjectMapper objectMapper = new ObjectMapper();

  private List<Error> validateAgainstSchema(JsonNode toValidate, JsonNode schemaNode) {
    SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_4);
    Schema ntSchema = schemaRegistry.getSchema(schemaNode);
    return ntSchema.validate(toValidate);
  }

  private JsonNode getSchema() {
    try (InputStream resourceAsStream = getClass().getResourceAsStream("/swagger20spec.json")) {
      return objectMapper.readTree(resourceAsStream);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private JsonNode read() {
    try {
      String openApiSpec =
          """
                                            ---
                                            swagger: '2.0'
                                            info:
                                              title: Sample API
                                              version: 1.0.0
                                              description: A simple API to demonstrate OpenAPI 2.0 specification in JSON format.
                                            paths:
                                              "/items":
                                                get:
                                                  summary: Retrieve a list of items
                                                  responses:
                                                    '200':
                                                      description: A list of items.
                                                      schema:
                                                        type: array
                                                        items:
                                                          type: string
                                            """;
      return YAMLMapper.builder().build().readTree(openApiSpec);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  void test() {
    JsonNode toValidate = read();
    JsonNode schema = getSchema();
    List<Error> errors = validateAgainstSchema(toValidate, schema);

    Assertions.assertTrue(errors.isEmpty());
  }
}
