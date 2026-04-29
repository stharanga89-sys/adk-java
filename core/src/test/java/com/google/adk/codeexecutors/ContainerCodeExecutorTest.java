package com.google.adk.codeexecutors;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class ContainerCodeExecutorTest {

  @Test
  public void testPathTraversal() {
    IllegalArgumentException e =
        assertThrows(
            IllegalArgumentException.class,
            () -> ContainerCodeExecutor.fromDockerPath("../../../etc/passwd"));
    assertThat(e).hasMessageThat().contains("Invalid Docker path");
  }
}
