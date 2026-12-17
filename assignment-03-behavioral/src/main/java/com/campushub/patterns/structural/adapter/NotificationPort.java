package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;

public interface NotificationPort {
    Channel channel();
    DeliveryReceipt deliver(Notice notice);

    /** Contacts in CampusHub vocabulary, before a provider-specific request is built. */
    record Notice(String email, String phone, String subject, String body) {}

    record DeliveryReceipt(Channel channel, String reference) {}
}
