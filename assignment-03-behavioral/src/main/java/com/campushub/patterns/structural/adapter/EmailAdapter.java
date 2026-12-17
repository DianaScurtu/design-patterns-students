package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;
import org.springframework.stereotype.Component;

@Component
public class EmailAdapter implements NotificationPort {
    private final SimulatedEmailProvider provider;

    public EmailAdapter(SimulatedEmailProvider provider) { this.provider = provider; }

    @Override
    public Channel channel() { return Channel.EMAIL; }

    @Override
    public DeliveryReceipt deliver(Notice notice) {
        var draft = new SimulatedEmailProvider.EmailDraft(notice.email(), notice.subject(), notice.body());
        return new DeliveryReceipt(channel(), provider.submit(draft).messageId());
    }
}
