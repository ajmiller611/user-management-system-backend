package io.github.ajmiller611.usermanagement.controller.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.ajmiller611.usermanagement.config.AppConfig;
import io.github.ajmiller611.usermanagement.config.SecurityConfig;
import io.github.ajmiller611.usermanagement.controller.InventoryController;
import io.github.ajmiller611.usermanagement.exception.ItemNotFoundException;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.security.TokenService;
import io.github.ajmiller611.usermanagement.service.ItemService;
import nl.altindag.log.LogCaptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for the {@link InventoryController} class, focusing on the delete endpoint.
 *
 * <p>This test class verifies the functionality of the {@code deleteItem()} endpoint.
 * It ensures that the handling of valid and invalid delete requests are working properly.</p>
 *
 * <h2>Key Features Tested</h2>
 * <ul>
 *   <li>
 *     <strong>Valid Item Deletion:</strong> Ensures that a valid delete request for an existing
 *     item results in a successful response (status 200) with the appropriate success message.
 *   </li>
 *   <li>
 *     <strong>Invalid Item ID Handling:</strong> Verifies that when an invalid user ID is provided,
 *     the controller responds with a bad request (status 400), an appropriate error message,
 *     and no service layer invocation occurs.
 *   </li>
 *   <li>
 *     <strong>Non-Existent Item Handling:</strong> Confirms that attempting to delete an item
 *     with a non-existent ID results in a not found response (status 404) with an appropriate
 *     error message.
 *   </li>
 *   <li>
 *     <strong>Logging Behavior:</strong> Confirms that the controller logs appropriate messages
 *     for successful and unsuccessful requests, including detailed error logs for exceptions
 *     encountered during the delete operation.
 *   </li>
 * </ul>
 */
@WebMvcTest(InventoryController.class)
@Import({SecurityConfig.class, AppConfig.class})
@ActiveProfiles("test")
@WithMockUser
class InventoryControllerDeleteTests {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @MockBean private ItemService itemService;
  @MockBean private ItemRepository itemRepository;
  @MockBean private TokenService tokenService;
  @MockBean private JwtAuthenticationConverter jwtAuthenticationConverter;
  @MockBean private JwtDecoder jwtDecoder;
  @MockBean private AuthenticationManager authenticationManager;

  /** Verifies that a valid item id returns ok (200) and logs the request correctly. */
  @Test
  void givenValidItemIdWhenDeleteItemThenReturnSuccess() throws Exception {
    try (LogCaptor logCaptor = LogCaptor.forClass(InventoryController.class)) {
      Long testItemId = 1L;
      doNothing().when(itemService).deleteItem(testItemId);

      mockMvc.perform(delete("/inventory/1"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("success"))
          .andExpect(jsonPath("$.message").value("Item deleted successfully"));

      verify(itemService, times(1)).deleteItem(testItemId);

      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Expected log to contain the message for DELETE request "
              + "with id = 1")
          .contains("Endpoint /inventory received delete item DELETE request with id: 1");
    }
  }

  /** Verifies that an invalid item id returns a bad request (400). */
  @Test
  void givenInvalidItemIdWhenDeleteItemThenReturnBadRequest() throws Exception {
    Long invalidItemId = -1L;

    mockMvc.perform(delete("/inventory/-1"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.data.[0].field").value("id"))
        .andExpect(jsonPath("$.data.[0].message")
            .value("Item ID must be greater than zero."))
        .andExpect(jsonPath("$.data.[0].invalidValue").value(invalidItemId));

    verify(itemService, never()).deleteItem(invalidItemId);

    invalidItemId = 0L;
    mockMvc.perform(delete("/inventory/0"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.data.[0].field").value("id"))
        .andExpect(jsonPath("$.data.[0].message")
            .value("Item ID must be greater than zero."))
        .andExpect(jsonPath("$.data.[0].invalidValue").value(invalidItemId));

    verify(itemService, never()).deleteItem(invalidItemId);
  }

  /** Verifies that a non-existing item id returns a bad request (400). */
  @Test
  void givenNonExistingItemIdWhenDeleteItemThenThrowsItemNotFoundException() throws Exception {
    Long nonExistentItemId = 3L;
    doThrow(new ItemNotFoundException("Item with id 3 does not exist"))
        .when(itemService).deleteItem(nonExistentItemId);

    mockMvc.perform(delete("/inventory/3"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Item with id 3 does not exist"));

    verify(itemService, times(1)).deleteItem(nonExistentItemId);
  }
}
