package io.github.ajmiller611.usermanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("integration")
@Transactional
class ItemServiceIntegrationTests {

  @Autowired private ItemService itemService;
  @Autowired private ItemRepository itemRepository;
  @Autowired private EntityManager entityManager;

  ItemRequestDto itemRequestDto;

  @BeforeEach
  void setUp() {
    itemRequestDto = new ItemRequestDto(
        "Item Name",
        1,
        "Item Description"
    );
  }

  /** Verifies {@code createAndSaveItem()} saves item with correct details. */
  @Test
  void givenValidItemRequestDtoWhenCreateAndSaveItemThenItemIsSaved() {
    itemService.createAndSaveItem(itemRequestDto);
    Item item = itemRepository.findAll().getFirst();

    assertNotNull(item, "The item should not be null");
    assertNotNull(item.getId(), "The item ID should not be null");
    assertEquals(itemRequestDto.getName(), item.getName(),
        "The name of the item should be the same");
    assertEquals(itemRequestDto.getQuantity(), item.getQuantity(),
        "The quantity of the item should be the same");
    assertEquals(itemRequestDto.getDescription(), item.getDescription(),
        "The description of the item should be the same");
  }

  /** Verifies {@code getItems()} retrieves saved items from the database. */
  @Test
  void givenValidItemsWhenGetItemsThenReturnPageOfItems() {
    List<Item> itemsList = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      Item item = new Item(
          null,
          "Test Item " + i,
          1,
          "Test Description " + i
      );
      itemsList.add(itemRepository.save(item));
    }

    Page<ItemResponseDto> result = itemService.getItems(0, 2);

    assertNotNull(result, "The result should not be null");
    assertIterableEquals(itemsList.stream()
        .map(itemService::mapToItemResponseDto)
        .toList(), result.getContent(), "The result should contain the same items");
  }

  /** Verifies {@code updateItem()} updates the item with the new data. */
  @Test
  void givenUpdatedItemWhenUpdateItemThenItemIsUpdated() {
    ItemResponseDto itemResponseDto = itemService.createAndSaveItem(itemRequestDto);
    ItemRequestDto updatedItemRequestDto = new ItemRequestDto(
        "Updated Test Name",
        2,
        "Updated Description"
    );

    itemService.updateItem(itemResponseDto.getId(), updatedItemRequestDto);
    
    /*
     * The test runs within its own transaction, which the service transaction joins.
     * Flush pending changes to the database and clear the persistence context.
     * This ensures the subsequent repository lookup retrieves the entity from the database
     * rather than returning the entity that is already managed by Hibernate.
     */
    entityManager.flush();
    entityManager.clear();
    
    Item item = itemRepository.findById(itemResponseDto.getId()).orElse(null);

    assertNotNull(item, "The item should not be null");
    assertEquals(itemResponseDto.getId(), item.getId(), "The id remain the same");
    assertEquals(updatedItemRequestDto.getName(), item.getName(),
        "The name of the item should be the same");
    assertEquals(updatedItemRequestDto.getQuantity(), item.getQuantity(),
        "The quantity of the item should be the same");
    assertEquals(updatedItemRequestDto.getDescription(), item.getDescription(),
        "The description of the item should be the same");
  }

  /** Verifies {@code deleteItem()} deletes the item from the database. */
  @Test
  void givenItemWhenDeleteItemThenItemIsDeleted() {
    ItemResponseDto itemResponseDto = itemService.createAndSaveItem(itemRequestDto);

    itemService.deleteItem(itemResponseDto.getId());
    
    /*
     * The test runs within its own transaction, which the service transaction joins.
     * Flush the pending deletion to the database and clear the persistence context
     * before verifying the record is gone.
     */
    entityManager.flush();
    entityManager.clear();

    assertFalse(itemRepository.findById(itemResponseDto.getId()).isPresent(),
        "The item should be deleted");
    assertEquals(0, itemRepository.count(), "The record count should be 0");
  }
}
