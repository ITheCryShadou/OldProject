package com.example.template.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.example.template.dto.RatingRequest;
import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private ItemService itemService;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void userCannotRateSameItemTwice() {
        AppUser user = AppUser.builder().id(1L).email("user@test.com").blocked(false).build();
        Item item = Item.builder()
                .id(10L)
                .title("Test item")
                .description("Description")
                .status(ItemStatus.ACTIVE)
                .user(user)
                .category(Category.builder().id(2L).name("General").active(true).build())
                .build();

        when(itemService.getItem(10L)).thenReturn(item);
        when(ratingRepository.existsByUserAndItem(user, item)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> ratingService.create(10L, new RatingRequest(5), user));

        verify(itemService).getItem(10L);
        verify(ratingRepository).existsByUserAndItem(user, item);
        verifyNoMoreInteractions(ratingRepository);
    }
}
