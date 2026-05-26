package io.github.ajmiller611.usermanagement.exception;

import lombok.Getter;

/**
 * Custom exception thrown when an item is not found in the database.
 */
@Getter
public class ItemNotFoundException extends RuntimeException {

  /**
   * Constructs a new {@link ItemNotFoundException} with specified detail message.
   *
   * @param message the detail message explaining the reason for the exception
   */
  public ItemNotFoundException(String message) {
    super(message);
  }
}
