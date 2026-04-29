with open('core/src/test/java/com/google/adk/tools/ToolContextTest.java', 'r') as f:
    content = f.read()

import_map_line = 'import java.util.Map;\nimport com.google.common.collect.ImmutableMap;\n'
if 'import java.util.Map;' not in content:
    content = content.replace('import java.util.List;', import_map_line + 'import java.util.List;')

new_tests = """

  @Test
  public void requestCredential_withParams_setsRequestedAuthConfigs() {
    ToolContext toolContext = ToolContext.builder(mockInvocationContext).build();
    Map<String, Object> params = ImmutableMap.of("param1", "value1");
    toolContext.requestCredential("testAuthId", params);

    assertThat(toolContext.actions().requestedAuthConfigs())
        .containsExactly("testAuthId", params);
  }

  @Test
  public void requestCredential_withoutParams_setsRequestedAuthConfigsEmpty() {
    ToolContext toolContext = ToolContext.builder(mockInvocationContext).build();
    toolContext.requestCredential("testAuthId");

    assertThat(toolContext.actions().requestedAuthConfigs())
        .containsExactly("testAuthId", ImmutableMap.of());
  }
"""

content = content.replace('}', new_tests + '}')

with open('core/src/test/java/com/google/adk/tools/ToolContextTest.java', 'w') as f:
    f.write(content)
