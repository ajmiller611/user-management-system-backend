package io.github.ajmiller611.usermanagement.controller;

import io.github.ajmiller611.usermanagement.dto.ItemRequestDto;
import io.github.ajmiller611.usermanagement.dto.ItemResponseDto;
import io.github.ajmiller611.usermanagement.response.PaginatedData;
import io.github.ajmiller611.usermanagement.response.ResponseWrapper;
import io.github.ajmiller611.usermanagement.service.ItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Controller for handling inventory-related HTTP requests.
 *
 * <p>This controller exposes endpoints for users with the 'USER' role
 * to access inventory operations. It also facilitates interaction with the {@link ItemService}
 * for item-related operations.</p>
 */
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

  private final Logger logger = LoggerFactory.getLogger(InventoryController.class);
  private final ItemService itemService;

  private static final String NONPOSITIVE_ITEM_ID_ERROR_MESSAGE =
      "Item ID must be greater than zero.";

  /** Endpoint for creating an item. */
  @PostMapping({"/", ""})
  public ResponseEntity<ItemResponseDto> createItem(
      @Valid @RequestBody ItemRequestDto itemRequestDto) {
    logger.info("Endpoint /inventory received create item POST request: {}", itemRequestDto);

    ItemResponseDto itemResponseDto = itemService.createAndSaveItem(itemRequestDto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentContextPath()
        .path("/inventory/{id}")
        .buildAndExpand(itemResponseDto.getId())
        .toUri();

    ResponseEntity<ItemResponseDto> response =
        ResponseEntity.created(location).body(itemResponseDto);
    logger.info("Endpoint /inventory response: {}", response);
    return response;
  }

  /** Endpoint for retrieving a page of items. */
  @GetMapping({"/", ""})
  public ResponseEntity<ResponseWrapper<PaginatedData<ItemResponseDto>>> getItems(
      @RequestParam(defaultValue = "0")
      @Min(value = 0, message = "Page number must not be negative")
      int page,

      @RequestParam(defaultValue = "10")
      @Min(value = 1, message = "Size must be a positive number")
      int size
  ) {
    logger.info("Endpoint /inventory received get items GET request");

    Page<ItemResponseDto> pagedItems = itemService.getItems(page, size);
    PaginatedData<ItemResponseDto> paginatedData = new PaginatedData<>(
        pagedItems.getContent(),
        pagedItems.getNumber(),
        pagedItems.getTotalPages(),
        pagedItems.getTotalElements()
    );

    logger.info("Retrieved items for page {}: {} items ({} total pages, {} total items",
        pagedItems.getNumber(),
        pagedItems.getContent().size(),
        pagedItems.getTotalPages(),
        pagedItems.getTotalElements()
    );

    return ResponseEntity.ok(
        ResponseWrapper.success(paginatedData, "Items retrieved successfully"));
  }

  /** Endpoint for retrieving the details of a single item. */
  @GetMapping("/{id}")
  public ResponseEntity<ResponseWrapper<ItemResponseDto>> getItemById(
      @PathVariable(name = "id") @Positive(message = NONPOSITIVE_ITEM_ID_ERROR_MESSAGE) Long id) {
    logger.info("Endpoint /inventory received get item GET request with id: {}", id);

    ItemResponseDto itemResponseDto = itemService.getItemById(id);
    return ResponseEntity.ok(
        ResponseWrapper.success(itemResponseDto, "Item retrieved successfully"));
  }

  /** Endpoint for updating an item. */
  @PutMapping("/{id}")
  public ResponseEntity<ResponseWrapper<ItemResponseDto>> updateItem(
      @PathVariable(name = "id") @Positive(message = NONPOSITIVE_ITEM_ID_ERROR_MESSAGE) Long id,
      @Valid @RequestBody ItemRequestDto itemRequestDto) {
    logger.info("Endpoint /inventory received update item PUT request with id: {}", id);

    ItemResponseDto itemResponseDto = itemService.updateItem(id, itemRequestDto);
    return ResponseEntity.ok(
        ResponseWrapper.success(itemResponseDto, "Item updated successfully"));
  }

  /** Endpoint for deleting an item. */
  @DeleteMapping("/{id}")
  public ResponseEntity<ResponseWrapper<ItemResponseDto>> deleteItem(
      @PathVariable(name = "id") @Positive(message = NONPOSITIVE_ITEM_ID_ERROR_MESSAGE) Long id) {
    logger.info("Endpoint /inventory received delete item DELETE request with id: {}", id);
    itemService.deleteItem(id);
    return ResponseEntity.ok(
        ResponseWrapper.success(new ItemResponseDto(), "Item deleted successfully")
    );
  }
}
