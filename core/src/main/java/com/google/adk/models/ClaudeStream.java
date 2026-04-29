package com.google.adk.models;

import com.anthropic.models.messages.MessageDeltaUsage;
import com.anthropic.models.messages.RawContentBlockDeltaEvent;
import com.anthropic.models.messages.RawContentBlockStartEvent;
import com.anthropic.models.messages.RawMessageDeltaEvent;
import com.anthropic.models.messages.RawMessageStartEvent;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.Usage;
import com.google.genai.types.Content;
import com.google.genai.types.FinishReason;
import com.google.genai.types.GenerateContentResponseUsageMetadata;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import java.util.ArrayList;
import java.util.List;

public class ClaudeStream {

  public static Flowable<LlmResponse> processRawResponses(
      Flowable<RawMessageStreamEvent> rawResponses) {
    return rawResponses.concatMap(
        event -> {
          List<LlmResponse> responsesToEmit = new ArrayList<>();
          if (event.isMessageStart()) {
            RawMessageStartEvent startEvent = event.asMessageStart();
            if (startEvent.message() != null && startEvent.message().usage() != null) {
              Usage usage = startEvent.message().usage();
              int inputTokens = (int) usage.inputTokens();
              int outputTokens = (int) usage.outputTokens();
              responsesToEmit.add(
                  LlmResponse.builder()
                      .usageMetadata(
                          GenerateContentResponseUsageMetadata.builder()
                              .promptTokenCount(inputTokens)
                              .candidatesTokenCount(outputTokens)
                              .totalTokenCount(inputTokens + outputTokens)
                              .build())
                      .build());
            }
          } else if (event.isContentBlockStart()) {
            RawContentBlockStartEvent blockStart = event.asContentBlockStart();
            if (blockStart.contentBlock() != null && blockStart.contentBlock().isText()) {
              String text = blockStart.contentBlock().asText().text();
              if (text != null && !text.isEmpty()) {
                responsesToEmit.add(
                    LlmResponse.builder()
                        .content(Content.builder().role("model").parts(Part.fromText(text)).build())
                        .partial(true)
                        .build());
              }
            }
          } else if (event.isContentBlockDelta()) {
            RawContentBlockDeltaEvent deltaEvent = event.asContentBlockDelta();
            if (deltaEvent.delta() != null && deltaEvent.delta().isText()) {
              String text = deltaEvent.delta().asText().text();
              if (text != null && !text.isEmpty()) {
                responsesToEmit.add(
                    LlmResponse.builder()
                        .content(Content.builder().role("model").parts(Part.fromText(text)).build())
                        .partial(true)
                        .build());
              }
            }
          } else if (event.isMessageDelta()) {
            RawMessageDeltaEvent messageDeltaEvent = event.asMessageDelta();
            if (messageDeltaEvent.delta() != null
                && messageDeltaEvent.delta().stopReason().isPresent()) {
              responsesToEmit.add(
                  LlmResponse.builder()
                      .finishReason(
                          new FinishReason(messageDeltaEvent.delta().stopReason().get().asString()))
                      .build());
            }
            if (messageDeltaEvent.usage() != null) {
              MessageDeltaUsage usage = messageDeltaEvent.usage();
              int outputTokens = (int) usage.outputTokens();
              responsesToEmit.add(
                  LlmResponse.builder()
                      .usageMetadata(
                          GenerateContentResponseUsageMetadata.builder()
                              .candidatesTokenCount(outputTokens)
                              .build())
                      .build());
            }
          } else if (event.isMessageStop()) {
            responsesToEmit.add(LlmResponse.builder().turnComplete(true).build());
          }

          return Flowable.fromIterable(responsesToEmit);
        });
  }
}
