package io.github.ajmiller611.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for representing item information in responses.
 *
 * <p>This DTO is used to encapsulate item-related data that is returned to the client.</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemResponseDto {

  private Long id;
  private String name;
  private Integer quantity;
  private String description;

}
