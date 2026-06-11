sed -i '230,237c\
    // ⚡ Bolt: Iterate backwards without creating a reversed list view and stream overhead\
    ListIterator<Event> iterator = events.listIterator(events.size());\
    while (iterator.hasPrevious()) {\
      Event event = iterator.previous();\
      Optional<Integer> promptTokenCount =\
          event.usageMetadata().flatMap(GenerateContentResponseUsageMetadata::promptTokenCount);\
      if (promptTokenCount.isPresent()) {\
        return promptTokenCount;\
      }\
    }' core/src/main/java/com/google/adk/summarizer/TailRetentionEventCompactor.java
