package com.google.adk.agents;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.adk.testing.TestUtils;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

public class PlanningContextTest {

  @Test
  public void findAgent_throwsIllegalArgumentExceptionIfNotFound() {
    InvocationContext invocationContext =
        TestUtils.createInvocationContext(TestUtils.createSubAgent("root"));
    PlanningContext planningContext =
        new PlanningContext(
            invocationContext,
            ImmutableList.of(
                TestUtils.createSubAgent("agent1"), TestUtils.createSubAgent("agent2")));

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class, () -> planningContext.findAgent("missing_agent"));

    assertThat(exception)
        .hasMessageThat()
        .contains("No available agent with name: missing_agent. Available: [agent1, agent2]");
  }

  @Test
  public void findAgent_returnsAgentIfFound() {
    InvocationContext invocationContext =
        TestUtils.createInvocationContext(TestUtils.createSubAgent("root"));
    BaseAgent agent1 = TestUtils.createSubAgent("agent1");
    BaseAgent agent2 = TestUtils.createSubAgent("agent2");
    PlanningContext planningContext =
        new PlanningContext(invocationContext, ImmutableList.of(agent1, agent2));

    BaseAgent foundAgent = planningContext.findAgent("agent2");

    assertThat(foundAgent).isEqualTo(agent2);
  }
}
