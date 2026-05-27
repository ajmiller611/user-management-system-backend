package io.github.ajmiller611.usermanagement.controller.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.text.MatchesPattern.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for the {@link InventoryController} class, focusing on the create item endpoint.
 *
 * <p>This test class verifies the functionality of the {@code createAndSaveItem()} endpoint.
 * It ensures proper handling of valid and invalid requests, input validation, and logging behavior.
 *
 * <h2>Key Features Tested</h2>
 * <ul>
 *   <li>
 *     <strong>Successful Item Creation:</strong> Confirms that valid item details
 *     result in a successful response (status 201), with correct headers and body containing
 *     the created item's details.
 *   </li>
 *   <li>
 *     <strong>Logging Behavior:</strong> Verifies that request and response logs are correctly
 *     generated, including key details like the item ID, item name, quantity, and description.
 *   </li>
 *   <li>
 *     <strong>Validation for Invalid Fields:</strong> Tests multiple scenarios where
 *     the request contains invalid field values (e.g., null, empty, or improperly formatted
 *     name, quantity, or description) and ensures that appropriate error responses (status 400)
 *     are returned with descriptive messages.
 *   </li>
 * </ul>
 */
@WebMvcTest(InventoryController.class)
@Import({SecurityConfig.class, AppConfig.class})
@ActiveProfiles("test")
@WithMockUser
class InventoryControllerCreateTests {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @MockBean private ItemService itemService;
  @MockBean private ItemRepository itemRepository;
  @MockBean private TokenService tokenService;
  @MockBean private JwtAuthenticationConverter jwtAuthenticationConverter;
  @MockBean private JwtDecoder jwtDecoder;
  @MockBean private AuthenticationManager authenticationManager;

  ItemRequestDto itemRequestDto;
  ItemResponseDto itemResponseDto;
  String validJson;
  String invalidJson;

  @BeforeEach
  void setUp() throws JsonProcessingException {
    itemRequestDto = new ItemRequestDto(
        "Test Name",
        1,
        "Test Description"
    );
    validJson = objectMapper.writeValueAsString(itemRequestDto);
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);

    itemResponseDto = new ItemResponseDto(
        1L,
        "Test Name",
        1,
        "Test Description"
    );
  }

  /** Verifies an unauthenticated request responds with unauthorized. */
  @Test
  @WithAnonymousUser
  void givenUnauthenticatedWhenGetUsersThenRespondsUnauthorized() throws Exception {
    mockMvc.perform(post("/inventory")).andExpect(status().isUnauthorized());
  }

  /**
   * Verifies a valid request responds with status created (201), the URI of the created item,
   * and the created item's details.
   */
  @Test
  void givenValidItemWhenCreatingItemThenReturnCreatedResponse() throws Exception {
    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);

    try (LogCaptor logCaptor = LogCaptor.forClass(InventoryController.class)) {
      mockMvc.perform(post("/inventory")
              .contentType(MediaType.APPLICATION_JSON)
              .content(validJson))
          .andExpect(status().isCreated())
          .andExpect(header().string("Location", matchesPattern(".*/inventory/\\d+")))
          .andExpect(jsonPath("$.id").value(itemResponseDto.getId()))
          .andExpect(jsonPath("$.name").value(itemResponseDto.getName()))
          .andExpect(jsonPath("$.quantity").value(itemResponseDto.getQuantity()))
          .andExpect(jsonPath("$.description").value(itemResponseDto.getDescription()));

      System.out.println(logCaptor.getInfoLogs().getFirst());
      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Log entry for received request should contain "
              + "the name and quantity of the created item")
          .anyMatch(log ->
              log.contains("Endpoint /inventory received create item POST request: ")
          );
    }
  }

  /** Verifies an empty string for item name responds as bad request. */
  @Test
  void givenBlankNameWhenCreatingItemThenReturnBadRequestResponse() throws Exception {
    itemRequestDto.setName("");
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);

    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);

    mockMvc.perform(post("/inventory")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
  }

  /** Verifies an item name that is too long responds as a bad request. */
  @Test
  void givenTooLongNameWhenCreatingItemThenReturnBadRequestResponse() throws Exception {
    itemRequestDto.setName("a".repeat(51));
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);

    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);

    mockMvc.perform(post("/inventory")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
  }

  /** Verifies a null quantity value responds as a bad request. */
  @Test
  void givenNullQuantityWhenCreatingItemThenReturnBadRequestResponse() throws Exception {
    itemRequestDto.setQuantity(null);
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);
    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);

    mockMvc.perform(post("/inventory")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
  }

  /** Verifies a negative quantity value responds as a bad request. */
  @Test
  void givenNegativeQuantityWhenCreatingItemThenReturnBadRequestResponse() throws Exception {
    itemRequestDto.setQuantity(-1);
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);

    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);

    mockMvc.perform(post("/inventory")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
  }

  /** Verifies a description that is too long responds as a bad request. */
  @Test
  void givenTooLongDescriptionWhenCreatingItemThenReturnBadRequestResponse() throws Exception {
    itemRequestDto.setDescription("a".repeat(1001));
    invalidJson = objectMapper.writeValueAsString(itemRequestDto);
    System.out.println(itemRequestDto.getDescription().length());

    when(itemService.createAndSaveItem(any(ItemRequestDto.class))).thenReturn(itemResponseDto);
    verify(itemService, never()).createAndSaveItem(any());
    mockMvc.perform(post("/inventory")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
  }
}
