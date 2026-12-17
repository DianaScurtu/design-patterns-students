package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;
import org.springframework.stereotype.Component;

@Component
public class SmsAdapter implements NotificationPort {
    private final SimulatedSmsProvider provider;

    public SmsAdapter(SimulatedSmsProvider provider) { this.provider = provider; }

    @Override
    public Channel channel() { return Channel.SMS; }

    @Override
    public DeliveryReceipt deliver(Notice notice) {
        // The provider has no subject field. Preserve it in the SMS payload.
        long receipt = provider.push(notice.phone(), notice.subject() + ": " + notice.body());
        return new DeliveryReceipt(channel(), "sms-" + receipt);
    }
}
