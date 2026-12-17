package com.campushub.service;

import com.campushub.domain.Booking;
import com.campushub.dto.BookingContracts.BookingView;
import com.campushub.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookingLedger {
    private final BookingRepository bookings;

    public BookingLedger(BookingRepository bookings) { this.bookings = bookings; }

    @Transactional(readOnly = true)
    public List<BookingView> history() {
        return bookings.findAllByOrderByIdDesc().stream().map(BookingView::of).toList();
    }

    public Booking record(Booking booking) { return bookings.save(booking); }
}
