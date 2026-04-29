import re

with open('core/src/main/java/com/google/adk/tools/ToolContext.java', 'r') as f:
    content = f.read()

content = content.replace(
    'import java.util.Optional;',
    'import java.util.HashMap;\nimport java.util.Map;\nimport java.util.Optional;'
)

old_method = '''  @SuppressWarnings("unused")
  private void requestCredential() {
    // TODO: b/414678311 - Implement credential request logic. Make this public.
    throw new UnsupportedOperationException("Credential request not implemented yet.");
  }'''

new_method = '''  /**
   * Requests credentials for the given auth ID.
   *
   * @param authId The ID of the authentication configuration.
   * @param params Additional parameters for the credential request.
   */
  public void requestCredential(String authId, @Nullable Map<String, Object> params) {
    this.eventActions.requestedAuthConfigs().put(authId, params != null ? params : new HashMap<>());
  }

  /** Requests credentials for the given auth ID. */
  public void requestCredential(String authId) {
    requestCredential(authId, null);
  }'''

content = content.replace(old_method, new_method)

with open('core/src/main/java/com/google/adk/tools/ToolContext.java', 'w') as f:
    f.write(content)
