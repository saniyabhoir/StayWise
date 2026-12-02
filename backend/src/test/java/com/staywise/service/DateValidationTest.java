package com.staywise.service;

import com.staywise.exception.ApiException;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DateValidationTest {
    @Test
    void rejectsCheckoutBeforeOrEqualToCheckin() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertThrows(ApiException.class, () -> HotelService.validateDates(tomorrow, tomorrow));
        assertThrows(ApiException.class, () -> HotelService.validateDates(tomorrow.plusDays(1), tomorrow));
    }

    @Test
    void acceptsValidFutureRange() {
        assertDoesNotThrow(() -> HotelService.validateDates(
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));
    }

    @Test
    void rejectsPastCheckin() {
        assertThrows(ApiException.class, () -> HotelService.validateDates(
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1)));
    }
}
