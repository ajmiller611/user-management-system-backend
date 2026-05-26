package io.github.ajmiller611.usermanagement.service.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import io.github.ajmiller611.usermanagement.service.ItemService;
import nl.altindag.log.LogCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class ItemServiceCreateTests {

  @InjectMocks private ItemService itemService;
  @Mock private ItemRepository itemRepository;

  ItemRequestDto itemRequestDto;
  Item item;

  @BeforeEach
  void setUp() {
    itemRequestDto = new ItemRequestDto(
        "Test Item",
        2,
        "Test description"
    );

    item = new Item(
        1L,
        itemRequestDto.getName(),
        itemRequestDto.getQuantity(),
        itemRequestDto.getDescription()
    );
  }

  /** Ensure a {@link Item} maps properly to a {@link ItemResponseDto}. */
  @Test
  void givenItemWhenMapToItemResponseDtoThenReturnItemResponseDto() {
    ItemResponseDto dto = itemService.mapToItemResponseDto(item);

    assertNotNull(dto, "ItemResponseDto should not be null");
    assertEquals(item.getId(), dto.getId(), "Item ID should match");
    assertEquals(item.getName(), dto.getName(), "Item name should match");
    assertEquals(item.getQuantity(), dto.getQuantity(), "Item quantity should match");
    assertEquals(item.getDescription(), dto.getDescription(), "Item Description should match");
  }

  /** Verify a valid request DTO returns a {@link ItemResponseDto} with created item's details. */
  @Test
  void givenItemWhenCreateAndSaveItemThenReturnItemResponseDto() {
    when(itemRepository.save(any(Item.class))).thenReturn(item);

    try (LogCaptor logCaptor = LogCaptor.forClass(ItemService.class)) {
      ItemResponseDto dto = itemService.createAndSaveItem(itemRequestDto);

      assertNotNull(dto, "ItemResponseDto should not be null");
      assertEquals(item.getId(), dto.getId(), "Item ID should match");
      assertEquals(item.getName(), dto.getName(), "Item name should match");
      assertEquals(item.getQuantity(), dto.getQuantity(), "Item quantity should match");
      assertEquals(item.getDescription(), dto.getDescription(), "Item Description should match");

      verify(itemRepository, times(1)).save(any(Item.class));

      assertThat(logCaptor.getInfoLogs().getFirst())
          .withFailMessage("Expected log message for create item request to "
              + " contain 'Creating item with name' along with item name")
          .contains("Creating item with name: " + item.getName());

      assertThat(logCaptor.getInfoLogs().get(1))
          .withFailMessage("Expected log message for item creation to "
              + "contain 'Item created:' along with item details (ID, name, quantity, description)")
          .contains("Item created: ",
              item.getId().toString(),
              item.getName(),
              item.getQuantity().toString(),
              item.getDescription()
          );
    }
  }
}
