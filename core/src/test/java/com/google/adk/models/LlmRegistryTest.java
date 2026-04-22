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

package com.google.adk.models;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import io.reactivex.rxjava3.core.Flowable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class LlmRegistryTest {

  private static class FakeLlm extends BaseLlm {
    FakeLlm(String model) {
      super(model);
    }

    @Override
    public Flowable<LlmResponse> generateContent(LlmRequest llmRequest, boolean stream) {
      return Flowable.empty();
    }

    @Override
    public BaseLlmConnection connect(LlmRequest llmRequest) {
      return null;
    }
  }

  @Test
  public void matchesAnyPattern_matchesDefaultPatterns() {
    assertThat(LlmRegistry.matchesAnyPattern("gemini-1.5-flash")).isTrue();
    assertThat(LlmRegistry.matchesAnyPattern("apigee/my-model")).isTrue();
    assertThat(LlmRegistry.matchesAnyPattern("gemma-2b")).isTrue();
  }

  @Test
  public void matchesAnyPattern_doesNotMatchUnknownPattern() {
    assertThat(LlmRegistry.matchesAnyPattern("unknown-model-pattern")).isFalse();
  }

  @Test
  public void registerLlm_addsNewPattern() {
    LlmRegistry.registerLlm("custom-model-.*", modelName -> new FakeLlm(modelName));
    assertThat(LlmRegistry.matchesAnyPattern("custom-model-1")).isTrue();
  }

  @Test
  public void getLlm_returnsCorrectInstanceType() {
    BaseLlm gemini = LlmRegistry.getLlm("gemini-1.5-pro");
    assertThat(gemini).isInstanceOf(Gemini.class);
    assertThat(gemini.model()).isEqualTo("gemini-1.5-pro");

    BaseLlm apigee = LlmRegistry.getLlm("apigee/test-model");
    assertThat(apigee).isInstanceOf(ApigeeLlm.class);
    assertThat(apigee.model()).isEqualTo("apigee/test-model");
  }

  @Test
  public void getLlm_cachesInstances() {
    BaseLlm llm1 = LlmRegistry.getLlm("gemini-1.5-flash-cached");
    BaseLlm llm2 = LlmRegistry.getLlm("gemini-1.5-flash-cached");
    assertThat(llm1).isSameInstanceAs(llm2);
  }

  @Test
  public void getLlm_throwsExceptionForUnsupportedModel() {
    assertThrows(
        IllegalArgumentException.class, () -> LlmRegistry.getLlm("unsupported-model-at-all"));
  }

  @Test
  public void registerTestLlm_overridesAndClearsCache() {
    String modelName = "gemini-test-isolation";
    // First, get a real instance (it will be cached)
    BaseLlm originalLlm = LlmRegistry.getLlm(modelName);
    assertThat(originalLlm).isInstanceOf(Gemini.class);

    // Register a test factory for the same pattern
    LlmRegistry.registerTestLlm("gemini-test-.*", modelNameIn -> new FakeLlm(modelNameIn));

    // Get the instance again, it should be the fake one and a new instance because cache was cleared
    BaseLlm testLlm = LlmRegistry.getLlm(modelName);
    assertThat(testLlm).isInstanceOf(FakeLlm.class);
    assertThat(testLlm).isNotSameInstanceAs(originalLlm);
  }
}
