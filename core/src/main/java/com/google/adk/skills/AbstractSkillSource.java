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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Abstract base class for SkillSource implementations reading from markdown files.
 *
 * @param <PathT> the type of path object
 */
public abstract class AbstractSkillSource<PathT> implements SkillSource {

  private static final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

  @Override
  public Frontmatter loadFrontmatter(String skillName) {
    PathT skillMdPath = getSkillMdPath(skillName);
    return loadFrontmatter(skillMdPath);
  }

  protected final Frontmatter loadFrontmatter(PathT skillMdPath) {
    try (BufferedReader reader = openSkillReader(skillMdPath)) {
      String yaml = readFrontmatterYaml(reader);
      Frontmatter frontmatter = parseFrontmatter(yaml);
      String skillName = getSkillNameFromPath(skillMdPath);
      checkArgument(
          frontmatter.name().equals(skillName),
          "Skill name '%s' does not match directory name '%s'.",
          frontmatter.name(),
          skillName);
      return frontmatter;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public String loadInstructions(String skillName) {
    PathT skillMdPath = getSkillMdPath(skillName);
    try (BufferedReader reader = openSkillReader(skillMdPath)) {
      return readInstructions(reader);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Returns the path to the SKILL.md file for the given skill. */
  protected abstract PathT getSkillMdPath(String skillName);

  /** Returns the skill name based on the given SKILL.md path. */
  protected abstract String getSkillNameFromPath(PathT skillMdPath);

  /** Opens a reader for the SKILL.md file of the given skill. */
  protected abstract BufferedReader openSkillReader(PathT skillMdPath);

  private String readFrontmatterYaml(BufferedReader reader) throws IOException {
    String line = reader.readLine();
    checkArgument(line != null && line.trim().equals("---"), "Skill file must start with ---");

    StringBuilder sb = new StringBuilder();
    while ((line = reader.readLine()) != null) {
      if (line.trim().equals("---")) {
        return sb.toString();
      }
      sb.append(line).append("\n");
    }
    throw new IllegalArgumentException("Skill file frontmatter not properly closed with ---");
  }

  private String readInstructions(BufferedReader reader) throws IOException {
    // Skip the frontmatter block
    String line = reader.readLine();
    checkArgument(line != null && line.trim().equals("---"), "Skill file must start with ---");
    boolean dashClosed = false;
    while ((line = reader.readLine()) != null) {
      if (line.trim().equals("---")) {
        dashClosed = true;
        break;
      }
    }
    checkArgument(dashClosed, "Skill file frontmatter not properly closed with ---");

    // Read the instructions till the end of the file
    StringBuilder sb = new StringBuilder();
    while ((line = reader.readLine()) != null) {
      sb.append(line).append("\n");
    }
    return sb.toString().trim();
  }

  private Frontmatter parseFrontmatter(String yaml) {
    try {
      return yamlMapper.readValue(yaml, Frontmatter.class);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
