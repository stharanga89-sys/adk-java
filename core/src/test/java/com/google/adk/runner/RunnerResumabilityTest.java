package com.google.adk.runner;

import static com.google.adk.testing.TestUtils.createContent;
import static com.google.adk.testing.TestUtils.createLlmResponse;
import static com.google.adk.testing.TestUtils.createTestLlm;
import static com.google.adk.testing.TestUtils.simplifyEvents;
import static com.google.common.truth.Truth.assertThat;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.InvocationContext;
import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.Resumable;
import com.google.adk.apps.App;
import com.google.adk.events.Event;
import com.google.adk.sessions.Session;
import com.google.common.collect.ImmutableList;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class RunnerResumabilityTest {

  private static class TestResumableAgent extends BaseAgent implements Resumable {
    private final boolean resumable;

    public TestResumableAgent(String name, boolean resumable) {
      super(name, "", ImmutableList.of(), ImmutableList.of(), ImmutableList.of());
      this.resumable = resumable;
    }

    @Override
    public boolean isResumable() {
      return resumable;
    }

    @Override
    protected Flowable<Event> runAsyncImpl(InvocationContext context) {
      return Flowable.just(
          Event.builder()
              .id("event-" + name())
              .author(name())
              .content(
                  Content.builder()
                      .parts(
                          ImmutableList.of(Part.builder().text("response from " + name()).build()))
                      .build())
              .build());
    }

    @Override
    protected Flowable<Event> runLiveImpl(InvocationContext context) {
      return runAsyncImpl(context);
    }
  }

  @Test
  public void runAsync_resumesAtResumableSubAgent() {
    TestResumableAgent subAgent = new TestResumableAgent("sub_agent", true);
    LlmAgent rootAgent =
        LlmAgent.builder()
            .name("root_agent")
            .model(createTestLlm(createLlmResponse(createContent("from root"))))
            .subAgents(ImmutableList.of(subAgent))
            .build();

    Runner runner =
        Runner.builder().app(App.builder().name("test").rootAgent(rootAgent).build()).build();

    Session session = runner.sessionService().createSession("test", "user").blockingGet();

    Event subAgentEvent =
        Event.builder()
            .id("initial-event")
            .author("sub_agent")
            .content(createContent("subagent greeting"))
            .build();

    var unused = runner.sessionService().appendEvent(session, subAgentEvent).blockingGet();

    var events =
        runner.runAsync("user", session.id(), createContent("continue")).toList().blockingGet();

    assertThat(simplifyEvents(events)).containsExactly("sub_agent: response from sub_agent");
  }
}
