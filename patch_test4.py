with open('core/src/test/java/com/google/adk/tools/ToolContextTest.java', 'r') as f:
    content = f.read()

# Make sure there is only one class definition and it ends correctly.
if content.count('public class ToolContextTest') == 0 and content.count('public final class ToolContextTest') == 1:
   pass
