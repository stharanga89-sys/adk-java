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

import static com.google.common.collect.ImmutableMap.toImmutableMap;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.Files.isDirectory;
import static java.util.function.Function.identity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads skills from the local file system. */
public final class LocalSkillSource extends AbstractSkillSource<Path> {
  private static final Logger logger = LoggerFactory.getLogger(LocalSkillSource.class);

  private final Path skillsBasePath;

  public LocalSkillSource(Path skillsBasePath) {
    this.skillsBasePath = skillsBasePath;
  }

  @Override
  public ImmutableMap<String, Frontmatter> listFrontmatters() {
    if (!isDirectory(skillsBasePath)) {
      logger.warn("Skills base path is not a directory: {}", skillsBasePath);
      return ImmutableMap.of();
    }

    try (Stream<Path> stream = Files.list(skillsBasePath)) {
      return stream
          .filter(Files::isDirectory)
          .map(Path::getFileName)
          .map(Path::toString)
          .map(this::loadFrontmatter)
          .collect(toImmutableMap(Frontmatter::name, identity()));
    } catch (IOException e) {
      logger.warn("Failed to list skills in directory: {}", skillsBasePath, e);
      return ImmutableMap.of();
    }
  }

  @Override
  public ImmutableList<String> listResources(String skillName, String resourceDirectory) {
    Path skillDir = skillsBasePath.resolve(skillName);
    Path resourceDir = skillDir.resolve(resourceDirectory);

    if (!isDirectory(resourceDir)) {
      return ImmutableList.of();
    }

    ImmutableList.Builder<String> builder = ImmutableList.builder();
    try (Stream<Path> paths = Files.walk(resourceDir)) {
      paths
          .filter(Files::isRegularFile)
          .forEach(path -> builder.add(skillDir.relativize(path).toString()));
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to traverse directory: " + resourceDir, e);
    }
    return builder.build();
  }

  @Override
  public ByteSource loadResource(String skillName, String resourcePath) {
    Path file = skillsBasePath.resolve(skillName).resolve(resourcePath);
    if (!Files.exists(file)) {
      throw new ResourceNotFoundException("Resource not found: " + file);
    }
    return com.google.common.io.Files.asByteSource(file.toFile());
  }

  @Override
  protected Path getSkillMdPath(String skillName) {
    Path skillDir = skillsBasePath.resolve(skillName);
    if (!isDirectory(skillDir)) {
      throw new SkillNotFoundException("Skill directory not found: " + skillName);
    }
    return findSkillMd(skillDir)
        .orElseThrow(() -> new SkillNotFoundException("SKILL.md not found in " + skillName));
  }

  @Override
  protected String getSkillNameFromPath(Path skillMdPath) {
    return skillMdPath.getParent().getFileName().toString();
  }

  @Override
  protected BufferedReader openSkillReader(Path skillMdPath) {
    try {
      return Files.newBufferedReader(skillMdPath, UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private Optional<Path> findSkillMd(Path dir) {
    Path skillMd = dir.resolve("SKILL.md");
    if (!Files.exists(skillMd)) {
      skillMd = dir.resolve("skill.md");
    }
    return Files.exists(skillMd) ? Optional.of(skillMd) : Optional.empty();
  }
}
