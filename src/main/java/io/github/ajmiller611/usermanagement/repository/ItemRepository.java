package io.github.ajmiller611.usermanagement.repository;

import io.github.ajmiller611.usermanagement.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link Item} entities.
 *
 * <p>This interface extends {@link JpaRepository} to provide standard CRUD operations.
 * It is annotated with {@link Repository} to indicate its role in Spring Data.</p>
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
}
