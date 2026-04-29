/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.adk.planner.goap;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.common.collect.ImmutableList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GoalOrientedSearchGraphTest {

  @Test
  void testGraphConstructionAndRetrieval() {
    AgentMetadata m1 = new AgentMetadata("agentA", ImmutableList.of("input1", "input2"), "outputA");
    AgentMetadata m2 = new AgentMetadata("agentB", ImmutableList.of("input3"), "outputB");

    GoalOrientedSearchGraph graph = new GoalOrientedSearchGraph(List.of(m1, m2));

    assertThat(graph.contains("outputA")).isTrue();
    assertThat(graph.getProducerAgent("outputA")).isEqualTo("agentA");
    assertThat(graph.getDependencies("outputA")).containsExactly("input1", "input2").inOrder();

    assertThat(graph.contains("outputB")).isTrue();
    assertThat(graph.getProducerAgent("outputB")).isEqualTo("agentB");
    assertThat(graph.getDependencies("outputB")).containsExactly("input3").inOrder();
  }

  @Test
  void testMissingOutputKey() {
    GoalOrientedSearchGraph graph = new GoalOrientedSearchGraph(List.of());

    assertThat(graph.contains("unknown")).isFalse();
    assertThat(graph.getProducerAgent("unknown")).isNull();
    assertThat(graph.getDependencies("unknown")).isEmpty();
  }

  @Test
  void testDuplicateOutputKey() {
    AgentMetadata m1 = new AgentMetadata("agentA", ImmutableList.of(), "outputA");
    AgentMetadata m2 = new AgentMetadata("agentB", ImmutableList.of(), "outputA");

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new GoalOrientedSearchGraph(List.of(m1, m2)));

    assertThat(exception.getMessage()).contains("Multiple entries with same key");
  }
}
