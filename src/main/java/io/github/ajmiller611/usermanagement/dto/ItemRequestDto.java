package io.github.ajmiller611.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for item creation data.
 *
 * <p>This object encapsulates the necessary item creation data, including name, quantity,
 * and optional description, required from the client during the item creation process.
 * The DTO is received in the controller layer and processed through the service layer to create
 * a new item in the system.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemRequestDto {

  @NotBlank(message = "Item name is required")
  @Size(
      max = 50,
      message = "Item name must be 50 characters or less"
  )
  private String name;

  @NotNull(message = "Quantity is required")
  @PositiveOrZero(message = "Quantity must be a non-negative number")
  private Integer quantity;

  @Size(
      max = 1000,
      message = "Item description must be 1000 characters or less"
  )
  private String description;
}
