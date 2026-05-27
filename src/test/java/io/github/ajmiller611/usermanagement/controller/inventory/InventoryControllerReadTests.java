package io.github.ajmiller611.usermanagement.controller.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.handler;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.ajmiller611.usermanagement.config.AppConfig;
import io.github.ajmiller611.usermanagement.config.SecurityConfig;
import io.github.ajmiller611.usermanagement.controller.InventoryController;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.security.TokenService;
import io.github.ajmiller611.usermanagement.service.ItemService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import nl.altindag.log.LogCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for the {@link InventoryController} class, focusing on the retrieve endpoints.
 *
 * <p>This test class verifies the behavior and functionality of the {@code getItems()} and
 * {@code getItemById()} endpoints. It ensures request mappings, validation mechanisms,
 * valid and invalid requests, and logging are handled properly.
 * </p>
 *
 * <h2>Key Features Tested</h2>
 * <ul>
 *   <li>
 *     <strong>Pagination Handling:</strong> Validates default and custom pagination parameters for
 *     list endpoints, including edge cases like invalid or missing parameters.
 *   </li>
 *   <li>
 *     <strong>Request Validation:</strong> Confirms that invalid path variables, request
 *     parameters, or data types are correctly rejected with error responses.
 *   </li>
 *   <li>
 *     <strong>Routing Validation:</strong> Verifies accurate URI mappings for controller methods,
 *     ensuring correct endpoint-to-method associations.
 *   </li>
 *   <li>
 *     <strong>Exception Handling:</strong> Ensures application-level exceptions, such as
 *     validation or runtime errors, are handled gracefully with meaningful error messages in
 *     the response.
 *   </li>
 *   <li>
 *     <strong>Specific Endpoint Behavior:</strong> Confirms the correct functionality of
 *     individual endpoints, such as retrieving items by ID.
 *   </li>
 *   <li>
 *     <strong>Empty Data Handling:</strong> Tests edge cases where the data set is empty, ensuring
 *     the API responds appropriately with no errors and correct pagination metadata.
 *   </li>
 *   <li>
 *     <strong>Logging:</strong> Validates that significant actions and exceptions are logged
 *     appropriately for auditing and debugging purposes.
 *   </li>
 * </ul>
 */
@WebMvcTest(InventoryController.class)
@Import({SecurityConfig.class, AppConfig.class})
@ActiveProfiles("test")
@WithMockUser
class InventoryControllerReadTests {

  @Autowired private MockMvc mockMvc;
  @MockBean private ItemService itemService;
  @MockBean private ItemRepository itemRepository;
  @MockBean private TokenService tokenService;
  @MockBean private JwtAuthenticationConverter jwtAuthenticationConverter;
  @MockBean private JwtDecoder jwtDecoder;
  @MockBean private AuthenticationManager authenticationManager;

  Long testItemId;
  Item item;
  ItemResponseDto itemResponseDto;

  @BeforeEach
  void setUp() {
    Page<ItemResponseDto> pagedItems = createPagedItemResponseDtos(0, 10);
    when(itemService.getItems(0, 10)).thenReturn(pagedItems);

    testItemId = 1L;
    item = new Item(
        testItemId,
        "Test Name",
        1,
        "Test Description"
    );
    itemResponseDto = new ItemResponseDto(
        item.getId(),
        item.getName(),
        item.getQuantity(),
        item.getDescription()
    );
  }

  /** Verifies an unauthenticated request responds with unauthorized. */
  @Test
  @WithAnonymousUser
  void givenUnauthenticatedWhenGetItemsThenRespondsUnauthorized() throws Exception {
    mockMvc.perform(get("/inventory")).andExpect(status().isUnauthorized());
  }

  /** Verifies "/inventory" and "/inventory/" routes map to the correct method in the controller. */
  @Test
  void givenItemUrisWhenGetItemsThenRoutesGotoGetItemsMethod() throws Exception {
    mockMvc.perform(get("/inventory"))
        .andExpect(status().isOk())
        .andExpect(handler().methodName("getItems"));

    mockMvc.perform(get("/inventory/"))
        .andExpect(status().isOk())
        .andExpect(handler().methodName("getItems"));
  }

  /** Verifies default pagination parameters are used when no parameters are provided. */
  @Test
  void givenNoParamsWhenGetItemsThenReturnsSuccessWithDefaults() throws Exception {
    int defaultPageNumber = 0;
    int defaultPageSize = 10;
    mockMvc.perform(get("/inventory"))
        .andExpect(status().isOk());

    verify(itemService, times(1)).getItems(defaultPageNumber, defaultPageSize);
  }

  /** Verifies custom pagination parameters are passed to the service. */
  @Test
  void givenCustomParamsWhenGetItemsThenCallsServiceWithParams() throws Exception {
    Page<ItemResponseDto> pagedItems = createPagedItemResponseDtos(1, 5);
    when(itemService.getItems(1, 5)).thenReturn(pagedItems);

    mockMvc.perform(get("/inventory")
            .param("page", "1")
            .param("size", "5"))
        .andExpect(status().isOk());

    verify(itemService, times(1)).getItems(1, 5);
  }

  /** Verifies invalid pagination parameters result in a bad request (400). */
  @Test
  void givenInvalidParamsWhenGetItemsThenRespondsWithBadRequest() throws Exception {
    mockMvc.perform(get("/inventory")
            .param("page", "-1"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.data[0].field").value("page"))
        .andExpect(jsonPath("$.data[0].message").value("Page number must not be negative"));

    mockMvc.perform(get("/inventory")
            .param("size", "0"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.data[0].field").value("size"))
        .andExpect(jsonPath("$.data[0].message").value("Size must be a positive number"));
  }

  /** Verifies a valid request retrieves the correct page of items. */
  @Test
  void givenValidRequestWhenGetItemsThenReturnsSuccessAndExpectedData() throws Exception {
    try (LogCaptor logCaptor = LogCaptor.forClass(InventoryController.class)) {
      mockMvc.perform(get("/inventory"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("success"))
          .andExpect(jsonPath("$.message").value("Items retrieved successfully"))
          .andExpect(jsonPath("$.data.data[0].id").value(1L))
          .andExpect(jsonPath("$.data.data[0].name").value("Test Name 1"))
          .andExpect(jsonPath("$.data.data[0].quantity").value(1))
          .andExpect(jsonPath("$.data.data[0].description").value("Test Description 1"))
          .andExpect(jsonPath("$.data.data[1].id").value(2L))
          .andExpect(jsonPath("$.data.data[1].name").value("Test Name 2"))
          .andExpect(jsonPath("$.data.data[1].quantity").value(2))
          .andExpect(jsonPath("$.data.data[1].description").value("Test Description 2"))
          .andExpect(jsonPath("$.data.currentPage").value(0))
          .andExpect(jsonPath("$.data.totalPages").value(1))
          .andExpect(jsonPath("$.data.totalItems").value(2));

      verify(itemService, times(1)).getItems(anyInt(), anyInt());

      assertEquals(2, logCaptor.getInfoLogs().size(),
          "Expected exactly 2 info log messages.");
      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Expected log to contain received request log but it was "
              + "missing.")
          .contains("Endpoint /inventory received get items GET request");
      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Expected log to contain item retrieval summary but it "
              + "was missing.")
          .contains("Retrieved items for page 0: 2 items (1 total pages, 2 total items");
    }
  }

  /** Verifies the correct handling of empty data in the response. */
  @Test
  void givenEmptyItemListWhenGetItemsThenReturnsEmptyList() throws Exception {
    Page<ItemResponseDto> emptyPage =
        new PageImpl<>(Collections.emptyList(),  PageRequest.of(0, 10), 0);
    when(itemService.getItems(0, 10)).thenReturn(emptyPage);

    mockMvc.perform(get("/inventory"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("success"))
        .andExpect(jsonPath("$.data.data").isEmpty())
        .andExpect(jsonPath("$.data.currentPage").value(0))
        .andExpect(jsonPath("$.data.totalPages").value(0))
        .andExpect(jsonPath("$.data.totalItems").value(0));

    verify(itemService, times(1)).getItems(0, 10);

  }

  /**
   * Creates a paginated response of {@link ItemResponseDto} objects for testing purposes.
   *
   * @param page the page number to simulate (0-based index)
   * @param size the number of items per page
   * @return a {@link Page} containing the {@link ItemResponseDto} objects for the specified page
   *     and size
   */
  private Page<ItemResponseDto> createPagedItemResponseDtos(int page, int size) {
    List<ItemResponseDto> users = Arrays.asList(
        new ItemResponseDto(1L, "Test Name 1", 1, "Test Description 1"),
        new ItemResponseDto(2L, "Test Name 2", 2,  "Test Description 2")
    );
    return new PageImpl<>(users, PageRequest.of(page, size), users.size());
  }

  /** Verifies a valid item ID responds ok (200) with the item details and logged properly. */
  @Test
  void givenValidIdWhenGetItemsByIdThenRespondsSuccessAndExpectedData() throws Exception {
    when(itemService.getItemById(testItemId)).thenReturn(itemResponseDto);

    try (LogCaptor logCaptor = LogCaptor.forClass(InventoryController.class)) {
      mockMvc.perform(get("/inventory/" + testItemId))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("success"))
          .andExpect(jsonPath("$.message").value("Item retrieved successfully"))
          .andExpect(jsonPath("$.data.id").value(testItemId))
          .andExpect(jsonPath("$.data.name").value("Test Name"))
          .andExpect(jsonPath("$.data.description").value("Test Description"));

      verify(itemService, times(1)).getItemById(testItemId);

      assertThat(logCaptor.getInfoLogs())
          .withFailMessage("Expected log to contain GET request log for testItemId "
              + "but it was missing.")
          .contains("Endpoint /inventory received get item GET request with id: " + testItemId);
    }
  }

  /** Verifies an invalid parameter type responds with bad request (400). */
  @Test
  void givenInvalidParamsTypeWhenGetItemsByIdThenRespondsBadRequest() throws Exception {
    mockMvc.perform(get("/inventory/string"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Invalid argument data type"));
  }

  /** Verifies an invalid item id responds with a bad request (400). */
  @Test
  void givenInvalidItemIdWhenGetItemsByIdThenRespondsBadRequest() throws Exception {
    mockMvc.perform(get("/inventory/0"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("error"))
        .andExpect(jsonPath("$.message").value("Validation failed"));
  }
}
