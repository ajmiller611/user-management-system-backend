package io.github.ajmiller611.usermanagement.service;

import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.exception.ItemNotFoundException;
import io.github.ajmiller611.usermanagement.model.Item;
import io.github.ajmiller611.usermanagement.repository.ItemRepository;
import jakarta.transaction.Transactional;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Service responsible for managing and processing item-related operations.
 *
 * <p>This service encapsulates the core business logic for item management,
 * ensuring efficient handling of item data. It interacts with the persistence
 * layer through {@link ItemRepository}.</p>
 */
@Service
@RequiredArgsConstructor
public class ItemService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ItemRepository itemRepository;

  private static final String EXCEPTION_MESSAGE = "Item not found with id ";

  /**
   * Creates a new item and saves the information to the database.
   *
   * @param itemRequestDto the {@link ItemRequestDto} containing the new item's data
   * @return a {@link ItemResponseDto} object containing the item's details
   */
  public ItemResponseDto createAndSaveItem(ItemRequestDto itemRequestDto) {
    logger.info("Creating item with name: {}", itemRequestDto.getName());

    Item item = new Item();
    item.setName(itemRequestDto.getName());
    item.setQuantity(itemRequestDto.getQuantity());
    item.setDescription(itemRequestDto.getDescription());

    item = itemRepository.save(item);

    logger.info("Item created: {}", item);
    return mapToItemResponseDto(item);
  }

  /**
   * Retrieves a paginated list of items.
   *
   * @param page the page number to retrieve
   * @param size the number of items per page
   * @return a {@link Page} containing {@link ItemResponseDto} objects for the requested page
   */
  public Page<ItemResponseDto> getItems(int page, int size) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Item> itemPage = itemRepository.findAll(pageable);

    List<ItemResponseDto> itemResponseDtos = itemPage.stream()
        .map(this::mapToItemResponseDto)
        .toList();

    return new PageImpl<>(itemResponseDtos, pageable, itemPage.getTotalElements());
  }

  /**
   * Retrieves an item with the specified ID.
   *
   * @param id the ID of the item to retrieve
   * @return a {@link ItemResponseDto} object containing the item's details
   */
  public ItemResponseDto getItemById(Long id) {
    logger.info("Getting item with id {}", id);

    Item item = itemRepository.findById(id)
        .orElseThrow(() -> new ItemNotFoundException(EXCEPTION_MESSAGE + id));

    return mapToItemResponseDto(item);
  }

  /**
   * Updates the details of an existing item.
   *
   * @param id the ID of the item to update
   * @param itemRequestDto the {@link ItemRequestDto} containing the updated data for the item
   * @return a {@link ItemResponseDto} containing the updated item details
   */
  @Transactional
  public ItemResponseDto updateItem(Long id, ItemRequestDto itemRequestDto) {
    logger.info("Updating item with id {}", id);

    // Retrieved entity is managed by the persistence context
    Item item = itemRepository.findById(id)
        .orElseThrow(() -> new ItemNotFoundException(EXCEPTION_MESSAGE + id));
    
    // Hibernate dirty checking detects changes to the managed item entity
    // SQL UPDATE statement is executed when the persistence context is flushed
    item.setName(itemRequestDto.getName());
    item.setQuantity(itemRequestDto.getQuantity());
    item.setDescription(itemRequestDto.getDescription());

    logger.info("Item updated: {}", item);
    return mapToItemResponseDto(item);
  }

  /**
   * Deletes an existing item based on the provided ID.
   *
   * @param id the ID of the item to be deleted
   */
  @Transactional
  public void deleteItem(Long id) {
    logger.info("Deleting item with id {}", id);

    Item item = itemRepository.findById(id)
        .orElseThrow(() -> new ItemNotFoundException(EXCEPTION_MESSAGE + id));
    
    // The service transaction keeps the entity managed in the persistence context,
    // allowing it to be passed directly to delete().
    itemRepository.delete(item);

    logger.info("Item deleted: {}", item);
  }

  /**
   * Convert a {@link Item} object to a {@link ItemResponseDto} object.
   *
   * @param item a {@link Item} object containing the item's data
   * @return a {@link ItemResponseDto} object containing the transformed item details
   */
  public ItemResponseDto mapToItemResponseDto(Item item) {
    return new ItemResponseDto(
        item.getId(),
        item.getName(),
        item.getQuantity(),
        item.getDescription()
    );
  }
}
