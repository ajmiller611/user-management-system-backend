package io.github.ajmiller611.usermanagement.service.inventory;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
class ItemServiceDeleteTests {

  @InjectMocks private ItemService itemService;
  @Mock private ItemRepository itemRepository;

  Item item;

  @BeforeEach
  void setUp() {
    item = new Item();
    item.setId(1L);
  }

  /** Verifies that a valid item id will delete the item. */
  @Test
  void givenValidItemIdWhenDeleteItemThenItemIsDeleted() {
    when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

    itemService.deleteItem(1L);

    verify(itemRepository, times(1)).findById(1L);
    verify(itemRepository, times(1)).delete(item);
  }

  /** Verifies {@link ItemNotFoundException} is thrown when item does not exist. */
  @Test
  void givenNonExistentItemWhenDeleteItemThenThrowItemNotFoundException() {
    Long itemId = item.getId();
    when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

    assertThrows(ItemNotFoundException.class, () -> itemService.deleteItem(itemId),
        "Expected ItemNotFoundException to be thrown.");
    verify(itemRepository, never()).delete(item);
  }
}
