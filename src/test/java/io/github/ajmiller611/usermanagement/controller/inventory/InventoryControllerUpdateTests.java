package io.github.ajmiller611.usermanagement.controller.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.ajmiller611.usermanagement.config.AppConfig;
import io.github.ajmiller611.usermanagement.config.SecurityConfig;
import io.github.ajmiller611.usermanagement.controller.InventoryController;
import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.security.TokenService;
import io.github.ajmiller611.usermanagement.service.ItemService;
import nl.altindag.log.LogCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for the {@link InventoryController} class, focusing on the update item endpoint.
 *
 * <p>This test class verifies the functionality of the {@code updateItem()} endpoint.
 * It ensures that the handling of valid and invalid update requests are working properly.</p>
 *
 * <h2>Key Features Tested</h2>
 * <ul>
 *   <li>
 *     <strong>Valid Item Update:</strong> Ensures that a valid update request for an existing item
 *     results in a successful response (status 200) along with the updated item details.
 *   </li>
 *   <li>
 *     <strong>Validation Integration:</strong> Confirms that invalid item input, such as
 *     an invalid item name, results in a bad request (status 400) with an appropriate
 *     validation error message. Also verifies that the service layer is not called when validation
 *     fails.
 *   </li>
 *   <li>
 *     <strong>Logging Behavior:</strong> Ensures that requests to the update endpoint are logged
 *     with the expected details for monitoring and debugging purposes.
 *   </li>
 * </ul>
 */
@WebMvcTest(InventoryController.class)
@Import({SecurityConfig.class, AppConfig.class})
@ActiveProfiles("test")
@WithMockUser
class InventoryControllerUpdateTests {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @MockBean private ItemService itemService;
  @MockBean private ItemRepository itemRepository;
  @MockBean private TokenService tokenService;
  @MockBean private JwtAuthenticationConverter jwtAuthenticationConverter;
  @MockBean private JwtDecoder jwtDecoder;
  @MockBean private AuthenticationManager authenticationManager;

  Long testItemId;
  ItemRequestDto itemRequestDto;
  ItemResponseDto itemResponseDto;
  String validJson;

  @BeforeEach
  void setUp() throws JsonProcessingException {
    testItemId = 1L;
    String updatedItemName = "Updated Item Name";
    String updatedItemDescription = "Updated Item Description";

    itemRequestDto = new ItemRequestDto(updatedItemName, 2, updatedItemDescription);
    validJson = objectMapper.writeValueAsString(itemRequestDto);

    itemResponseDto = new ItemResponseDto(
        testItemId,
        updatedItemName,
        2,
        updatedItemDescription
    );
  }

  /**
   * Verifies that a valid update request returns ok (200) with updated item details
   * and logs properly.
   */
  @Test
  void givenValidUpdateRequestAndItemIdWhenUpdateItemThenReturnSuccessWithUpdatedItem()
      throws Exception {

    // Mockito uses strict argument matching, and deserialization creates a new ItemRequestDto
    // instance, causing exact matches to fail. Using argument matchers (e.g., eq() and any())
    // ensures the service mock recognizes the ID and request DTO regardless of instance identity.
    when(itemService.updateItem(eq(testItemId), any(ItemRequestDto.class)))
        .thenReturn(itemResponseDto);

    try (LogCaptor logCaptor = LogCaptor.forClass(InventoryController.class)) {
      mockMvc.perform(put("/inventory/1")
              .contentType(MediaType.APPLICATION_JSON)
              .content(validJson))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("success"))
          .andExpect(jsonPath("$.message").value("Item updated successfully"))
          .andExpect(jsonPath("$.data").value(itemResponseDto));

      System.out.println(logCaptor.getLogs());
      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Expected log to contain PUT request log for user ID 1")
          .contains("Endpoint /inventory received update item PUT request with id: 1");
    }
  }

  /** Verifies that an invalid item name returns a bad request (400). */
  @Test
  void givenInvalidUpdateItemRequestAndIdWhenUpdateItemThenReturnBadRequest() throws Exception {
    itemRequestDto.setName("");
    String invalidJson = objectMapper.writeValueAsString(itemRequestDto);

    mockMvc.perform(put("/inventory/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());

    verify(itemService, never()).updateItem(any(Long.class), any(ItemRequestDto.class));
  }
}
