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

import static com.google.common.truth.Truth.assertThat;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.gax.paging.Page;
import com.google.cloud.ReadChannel;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.cloud.storage.Storage;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.stream.Stream;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

@RunWith(JUnit4.class)
public final class GcsSkillSourceTest {

  @Rule public MockitoRule mockitoRule = MockitoJUnit.rule();
  @Mock private Storage mockStorage;
  @Mock private Bucket mockBucket;
  @Mock private Page<Blob> mockPage;
  private GcsSkillSource skillSource;

  @Before
  public void setUp() {
    when(mockStorage.get("my-bucket")).thenReturn(mockBucket);
    skillSource = new GcsSkillSource(mockStorage, "my-bucket", "skills");
  }

  @Test
  public void listFrontmatters_success() throws Exception {
    String skillMdContent =
        """
        ---
        name: test-skill
        description: A list test
        ---
        Body
        """;
    Blob skillMdBlob = mockBlob("skills/test-skill/SKILL.md", skillMdContent);

    when(mockPage.streamAll()).thenReturn(Stream.of(skillMdBlob));
    when(mockBucket.list(any(), any())).thenReturn(mockPage);
    when(mockBucket.get("skills/test-skill/SKILL.md")).thenReturn(skillMdBlob);

    ImmutableMap<String, Frontmatter> skills = skillSource.listFrontmatters();

    assertThat(skills).hasSize(1);
    assertThat(skills).containsKey("test-skill");
    assertThat(skills.get("test-skill").description()).isEqualTo("A list test");
  }

  @Test
  public void loadFrontmatter_success() throws Exception {
    String skillMdContent =
        """
        ---
        name: test-skill
        description: test desc
        ---
        Skill Body
        """;
    Blob manifestBlob = mockBlob("skills/test-skill/SKILL.md", skillMdContent);
    when(mockBucket.get("skills/test-skill/SKILL.md")).thenReturn(manifestBlob);

    Frontmatter fm = skillSource.loadFrontmatter("test-skill");

    assertThat(fm.name()).isEqualTo("test-skill");
    assertThat(fm.description()).isEqualTo("test desc");
  }

  @Test
  public void loadInstructions_success() throws Exception {
    String skillMdContent =
        """
        ---
        name: test-skill
        description: test desc
        ---
        Skill Body
        """;
    Blob manifestBlob = mockBlob("skills/test-skill/SKILL.md", skillMdContent);
    when(mockBucket.get("skills/test-skill/SKILL.md")).thenReturn(manifestBlob);

    String instructions = skillSource.loadInstructions("test-skill");

    assertThat(instructions).isEqualTo("Skill Body");
  }

  @Test
  public void listResources_success() {
    Blob fileBlob = mock(Blob.class);
    when(fileBlob.isDirectory()).thenReturn(false);
    when(fileBlob.getName()).thenReturn("skills/test-skill/references/doc.md");

    when(mockPage.iterateAll()).thenReturn(ImmutableList.of(fileBlob));
    when(mockBucket.list(eq(Storage.BlobListOption.prefix("skills/test-skill/references/"))))
        .thenReturn(mockPage);

    ImmutableList<String> resources = skillSource.listResources("test-skill", "references");

    assertThat(resources).containsExactly("references/doc.md");
  }

  @Test
  public void loadResource_success() throws Exception {
    Blob blob = mockBlob("skills/test-skill/references/doc.md", "content");
    when(mockBucket.get("skills/test-skill/references/doc.md")).thenReturn(blob);

    ByteSource source = skillSource.loadResource("test-skill", "references/doc.md");

    assertThat(source.read()).isEqualTo("content".getBytes(UTF_8));
  }

  @Test
  public void loadResource_notFound() {
    when(mockBucket.get("skills/test-skill/references/missing.md")).thenReturn(null);

    assertThrows(
        ResourceNotFoundException.class,
        () -> skillSource.loadResource("test-skill", "references/missing.md"));
  }

  private Blob mockBlob(String name, String content) throws IOException {
    Blob manifestBlob = mock(Blob.class);
    when(manifestBlob.getName()).thenReturn(name);
    when(manifestBlob.exists()).thenReturn(true);
    ReadableByteChannel channel =
        Channels.newChannel(new ByteArrayInputStream(content.getBytes(UTF_8)));
    ReadChannel mockReadChannel = mock(ReadChannel.class);
    when(mockReadChannel.read(any(ByteBuffer.class)))
        .thenAnswer(invocation -> channel.read(invocation.getArgument(0)));
    when(manifestBlob.reader()).thenReturn(mockReadChannel);
    return manifestBlob;
  }
}
