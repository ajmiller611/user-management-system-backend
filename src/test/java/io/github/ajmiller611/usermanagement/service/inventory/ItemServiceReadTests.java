package io.github.ajmiller611.usermanagement.service.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.exception.ItemNotFoundException;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.service.ItemService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class ItemServiceReadTests {

  @InjectMocks private ItemService itemService;
  @Mock private ItemRepository itemRepository;

  Item item;
  Pageable pageable;
  Page<Item> itemPage;

  @BeforeEach
  void setUp() {
    item = new Item(
        2L,
        "Test Item",
        1,
        "Test Description"
    );

    pageable = PageRequest.of(0, 10);
    itemPage = createPageItems(0, 10, 2);
  }

  /** Verifies {@link ItemNotFoundException} is thrown when item does not exist. */
  @Test
  void givenNonExistentItemWhenGetItemByIdThenThrowItemNotFoundException() {
    Long itemId = item.getId();
    when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

    assertThrows(ItemNotFoundException.class, () -> itemService.getItemById(itemId),
        "Expected ItemNotFoundException to be thrown.");
  }

  /** Verifies a valid page and size request retrieves items,
   * converts them to DTOs, and returns a paginated result.
   */
  @Test
  void givenValidPageAndSizeWhenGetItemsTheReturnsPageOfItems() {
    when(itemRepository.findAll(pageable)).thenReturn(itemPage);

    Page<ItemResponseDto> fetchedItems = itemService.getItems(0, 10);

    verify(itemRepository, times(1)).findAll(pageable);
    assertNotNull(fetchedItems, "Fetched items should not be null.");
    assertEquals(itemPage.getNumber(), fetchedItems.getNumber(), "Page number should match.");
    assertEquals(itemPage.getTotalPages(), fetchedItems.getTotalPages(),
        "Total pages should match.");
    assertEquals(itemPage.getTotalElements(), fetchedItems.getTotalElements(),
        "Total elements should match.");
    assertEquals(itemPage.getContent().size(), fetchedItems.getContent().size(),
        "Content size should match.");

    assertIterableEquals(itemPage.getContent().stream()
        .map(itemService::mapToItemResponseDto)
        .toList(), fetchedItems.getContent(), "Fetched items should match the paged content.");
  }

  /** Verifies when no items exist then an empty page is returned. */
  @Test
  void givenNoItemsWhenGetItemsTheReturnsEmptyList() {
    Page<Item> emptyItemPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
    when(itemRepository.findAll(pageable)).thenReturn(emptyItemPage);

    Page<ItemResponseDto> fetchedItems = itemService.getItems(0, 10);

    verify(itemRepository, times(1)).findAll(pageable);
    assertNotNull(fetchedItems, "Fetched items should not be null even if empty.");
    assertTrue(fetchedItems.isEmpty(), "Fetched items should be an empty page.");
    assertEquals(0, fetchedItems.getNumber(), "Current Page number should be 0.");
    assertEquals(0, fetchedItems.getTotalPages(), "Total Pages should be 0.");
    assertEquals(0, fetchedItems.getTotalElements(), "Total elements should be 0.");
    assertEquals(0, fetchedItems.getContent().size(), "Content size should be 0.");
  }

  /** Verifies correct number of items is returned given a specific page size. */
  @Test
  void givenSpecificPageSizeWhenGetItemsThenReturnCorrectNumberOfItems() {
    pageable = PageRequest.of(0, 1);
    Page<Item> sizeOnePage = createPageItems(0, 1, 2);
    when(itemRepository.findAll(pageable)).thenReturn(sizeOnePage);

    Page<ItemResponseDto> fetchedItems = itemService.getItems(0, 1);

    verify(itemRepository, times(1)).findAll(pageable);
    assertNotNull(fetchedItems, "Fetched items should not be null.");
    assertEquals(sizeOnePage.getContent().size(), fetchedItems.getContent().size(),
        "Content size should match.");
    assertEquals(sizeOnePage.getNumber(), fetchedItems.getNumber(), "Page number should match.");
    assertEquals(sizeOnePage.getTotalPages(), fetchedItems.getTotalPages(),
        "Total pages should match.");
    assertEquals(sizeOnePage.getTotalElements(), fetchedItems.getTotalElements(),
        "Total elements should match.");
  }

  /** Verifies correct subset of items is returned given a specific page number. */
  @Test
  void givenSpecificPageNumberWhenGetItemsThenReturnCorrectPage() {
    pageable = PageRequest.of(1, 1);

    final Item expectedItem = new Item(
        1L,
        "Test Item 1",
        1,
        "Test Description 1"
    );

    Page<Item> pageOne = createPageItems(1, 1, 2);
    when(itemRepository.findAll(pageable)).thenReturn(pageOne);

    Page<ItemResponseDto> fetchedItems = itemService.getItems(1, 1);

    verify(itemRepository, times(1)).findAll(pageable);
    assertNotNull(fetchedItems, "Fetched items should not be null.");
    assertEquals(pageOne.getNumber(), fetchedItems.getNumber(), "Page number should match.");
    assertEquals(pageOne.getTotalPages(), fetchedItems.getTotalPages(),
        "Total pages should match.");
    assertEquals(pageOne.getTotalElements(), fetchedItems.getTotalElements(),
        "Total elements should match.");
    assertEquals(pageOne.getContent().size(), fetchedItems.getContent().size(),
        "Content size should match.");
    ItemResponseDto expectedItemDto = itemService.mapToItemResponseDto(expectedItem);
    assertEquals(expectedItemDto, fetchedItems.getContent().getFirst(),
        "The first item in the page should match.");
  }

  /** Verifies the last page gets the remaining items correctly. */
  @Test
  void givenLastPageNumberWhenGetItemsThenReturnLastPage() {
    int totalItems = 8;
    int pageSize = 3;
    int lastPageNumber = totalItems / pageSize;
    pageable = PageRequest.of(lastPageNumber, pageSize);
    Page<Item> lastPage = createPageItems(lastPageNumber, pageSize, totalItems);
    when(itemRepository.findAll(pageable)).thenReturn(lastPage);

    Page<ItemResponseDto> fetchedItems = itemService.getItems(lastPageNumber, pageSize);

    verify(itemRepository, times(1)).findAll(pageable);
    assertNotNull(fetchedItems, "Fetched items should not be null.");
    assertEquals(lastPageNumber, fetchedItems.getNumber(), "Page number should match.");
    assertEquals((totalItems + pageSize - 1) / pageSize, fetchedItems.getTotalPages(),
        "Total pages should match.");
    assertEquals(totalItems, fetchedItems.getTotalElements(), "Total elements should match.");

    int remainingItems = totalItems % pageSize;
    assertEquals(remainingItems, fetchedItems.getContent().size(),
        "Remaining items in the last page should match.");

    List<ItemResponseDto> expectedDtos = lastPage.stream()
        .map(itemService::mapToItemResponseDto)
        .toList();
    assertEquals(expectedDtos, fetchedItems.getContent(),
        "Fetched items should match expected DTOs.");
  }

  /** Verifies that a valid id returns the item's details. */
  @Test
  void givenValidIdWhenGetItemByIdThenReturnItem() {
    Optional<Item> itemOptional = Optional.of(item);
    when(itemRepository.findById(any(Long.class))).thenReturn(itemOptional);

    ItemResponseDto dto = itemService.getItemById(item.getId());

    verify(itemRepository, times(1)).findById(item.getId());
    assertNotNull(dto, "ItemResponseDto should not be null");
    assertEquals(item.getId(), dto.getId(), "Item ID should match");
    assertEquals(item.getName(), dto.getName(), "Item name should match");
    assertEquals(item.getQuantity(), dto.getQuantity(), "Item quantity should match");
    assertEquals(item.getDescription(), dto.getDescription(), "Item Description should match");
  }

  /**
   * Creates a paginated response of {@link Item} objects for testing purposes.
   *
   * <p>The method calculates the subset of users based on the specified page and page size.</p>
   *
   * @param page the page number to simulate (0-based index)
   * @param pageSize the number of items per page
   * @param totalItems the total number of items to generate
   * @return a {@link Page} containing the {@link Item} objects for the specified page and size
   */
  private Page<Item> createPageItems(int page, int pageSize, int totalItems) {
    List<Item> itemsList = new ArrayList<>();

    for (int i = 0; i < totalItems; i++) {
      itemsList.add(new Item(
          (long) i,
          "Test Item " + i,
          1,
          "Test Description " + i
      ));
    }

    int start = Math.min(page * pageSize, itemsList.size());
    int end = Math.min(start + pageSize, itemsList.size());
    List<Item> pageContent = itemsList.subList(start, end);

    return new PageImpl<>(pageContent, PageRequest.of(page, pageSize), pageContent.size());
  }
}
