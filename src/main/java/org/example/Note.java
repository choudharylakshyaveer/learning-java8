package org.example;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class Note {
  private int id;
  private String tagName;
  private int tagId;
}
