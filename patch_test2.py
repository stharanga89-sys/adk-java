with open('core/src/test/java/com/google/adk/tools/ToolContextTest.java', 'r') as f:
    content = f.read()

# Fix the duplicate '}' created by replace
content = content.replace('}\n\n  @Test', '\n  @Test')

with open('core/src/test/java/com/google/adk/tools/ToolContextTest.java', 'w') as f:
    f.write(content)
