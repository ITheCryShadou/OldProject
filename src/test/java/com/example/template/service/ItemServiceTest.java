package com.example.template.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.template.dto.ItemUpdateRequest;
import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.ForbiddenException;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private ItemService itemService;

    @Test
    void userCannotUpdateAnotherUsersItem() {
        AppUser owner = AppUser.builder().id(1L).email("owner@test.com").build();
        AppUser anotherUser = AppUser.builder().id(2L).email("another@test.com").build();
        Item item = Item.builder()
                .id(10L)
                .title("Original")
                .description("Original description")
                .status(ItemStatus.ACTIVE)
                .user(owner)
                .category(Category.builder().id(3L).name("General").active(true).build())
                .build();

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ForbiddenException.class,
                () -> itemService.update(10L, new ItemUpdateRequest("New", "New description", 3L), anotherUser));

        verify(itemRepository).findById(10L);
    }
}
