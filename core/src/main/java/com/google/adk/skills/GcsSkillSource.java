/*
 * Copyright 2026 Google LLC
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

package com.google.adk.skills;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Strings.isNullOrEmpty;
import static com.google.common.collect.ImmutableMap.toImmutableMap;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.function.Function.identity;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobListOption;
import com.google.cloud.storage.StorageOptions;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteSource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** Loads skills from a Google Cloud Storage bucket. */
public final class GcsSkillSource extends AbstractSkillSource<Blob> {

  private final Storage storage;
  private final String bucketName;
  private final String basePrefix;

  /**
   * @param bucketName Name of the GCS bucket.
   * @param skillsBasePath Base directory within the bucket. Can be null or empty for root.
   */
  public GcsSkillSource(String bucketName, @Nullable String skillsBasePath) {
    this(StorageOptions.getDefaultInstance().getService(), bucketName, skillsBasePath);
  }

  /**
   * @param storage Storage instance.
   * @param bucketName Name of the GCS bucket.
   * @param skillsBasePath Base directory within the bucket. Can be null or empty for root.
   */
  public GcsSkillSource(Storage storage, String bucketName, @Nullable String skillsBasePath) {
    this.storage = storage;
    this.bucketName = bucketName;
    String prefix = isNullOrEmpty(skillsBasePath) ? "" : skillsBasePath.trim();
    if (!prefix.isEmpty() && !prefix.endsWith("/")) {
      prefix += "/";
    }
    this.basePrefix = prefix;
  }

  @Override
  public ImmutableMap<String, Frontmatter> listFrontmatters() {
    Bucket bucket = getBucket();
    return bucket
        .list(BlobListOption.prefix(basePrefix), BlobListOption.matchGlob("**/{SKILL.md,skill.md}"))
        .streamAll()
        .map(this::loadFrontmatter)
        .collect(toImmutableMap(Frontmatter::name, identity()));
  }

  @Override
  protected String getSkillNameFromPath(Blob skillMdPath) {
    String name = skillMdPath.getName();
    List<String> parts = Splitter.on('/').omitEmptyStrings().splitToList(name);
    checkArgument(
        parts.size() > 1,
        "Invalid SKILL.md path '%s'. It should be under a directory of the skill name",
        name);
    return parts.get(parts.size() - 2);
  }

  @Override
  public ImmutableList<String> listResources(String skillName, String resourceDirectory) {
    Bucket bucket = getBucket();
    String prefix = basePrefix + skillName + "/" + resourceDirectory + "/";

    ImmutableList.Builder<String> builder = ImmutableList.builder();
    for (Blob blob : bucket.list(BlobListOption.prefix(prefix)).iterateAll()) {
      if (!blob.isDirectory()) {
        String fullName = blob.getName();
        // Return path relative to skill directory
        builder.add(fullName.substring((basePrefix + skillName + "/").length()));
      }
    }
    return builder.build();
  }

  @Override
  public ByteSource loadResource(String skillName, String resourcePath) {
    Bucket bucket = getBucket();
    String blobName = basePrefix + skillName + "/" + resourcePath;
    Blob blob = bucket.get(blobName);
    if (blob == null) {
      throw new ResourceNotFoundException("Resource not found: " + blobName);
    }
    return new ByteSource() {
      @Override
      public InputStream openStream() {
        return Channels.newInputStream(blob.reader());
      }
    };
  }

  @Override
  protected Blob getSkillMdPath(String skillName) {
    Bucket bucket = getBucket();
    String skillDirPrefix = basePrefix + skillName + "/";
    Blob manifestBlob =
        Optional.ofNullable(bucket.get(skillDirPrefix + "SKILL.md"))
            .orElseGet(() -> bucket.get(skillDirPrefix + "skill.md"));
    checkArgument(manifestBlob != null, "SKILL.md not found in GCS for skill: %s", skillName);
    return manifestBlob;
  }

  @Override
  protected BufferedReader openSkillReader(Blob skillMdPath) {
    return new BufferedReader(Channels.newReader(skillMdPath.reader(), UTF_8));
  }

  private Bucket getBucket() {
    Bucket bucket = storage.get(bucketName);
    checkArgument(bucket != null, "Bucket not found: %s", bucketName);
    return bucket;
  }
}
