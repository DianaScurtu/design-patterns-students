package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;
import org.springframework.stereotype.Component;

@Component
public class SmsAdapter implements NotificationPort {
    private final SimulatedSmsProvider provider;

    public SmsAdapter(SimulatedSmsProvider provider) {
        this.provider = provider;
    }

    @Override
    public Channel channel() {
        return Channel.SMS;
    }

    @Override
    public DeliveryReceipt deliver(Notice notice) {
        // TODO [A2-AD-01] Send to the phone number and include the subject in the SMS
        // text.
        // Use the documented text and reference formats; don't change the provider.
        return new DeliveryReceipt(
                channel(),
                "sms-" + provider.push(
                        notice.phone(),
                        notice.subject() + ": " + notice.body()));
    }
}
