package io.github.ajmiller611.usermanagement.service.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.exception.ItemNotFoundException;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.service.ItemService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceUpdateTests {

  @InjectMocks private ItemService itemService;
  @Mock private ItemRepository itemRepository;

  ItemRequestDto itemRequestDto;
  Long itemId;

  @BeforeEach
  void setUp() {
    itemRequestDto = new ItemRequestDto(
        "Updated Item Name",
        2,
        "Updated Item Description"
    );

    itemId = 1L;
  }

  /** Verifies that updating a valid item returns the updated details. */
  @Test
  void givenValidItemRequestDtoWhenUpdateItemThenUpdateItem() {
    Item item = new Item(
        itemId,
        "Item Name",
        1,
        "Item Description"
    );

    when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

    ItemResponseDto result = itemService.updateItem(itemId, itemRequestDto);

    verify(itemRepository, times(1)).findById(itemId);
    assertNotNull(result, "The result should not be null.");
    assertEquals(itemId, result.getId(), "The id in the response should equal the item ID.");
    assertEquals(itemRequestDto.getName(), result.getName(),
        "The name in the response should equal the item name.");
    assertEquals(itemRequestDto.getQuantity(), result.getQuantity(),
    	"The quantity in the response should equal the item quantity.");
    assertEquals(itemRequestDto.getDescription(), result.getDescription(),
        "The description in the response should equal the item description.");
  }

  /** Verifies {@link ItemNotFoundException} is thrown when item does not exist. */
  @Test
  void givenNonExistentItemWhenUpdateItemThenThrowItemNotFoundException() {
    when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

    assertThrows(ItemNotFoundException.class,
        () -> itemService.updateItem(itemId, itemRequestDto),
        "Expected ItemNotFoundException to be thrown.");
    verify(itemRepository, times(1)).findById(itemId);
  }
}
