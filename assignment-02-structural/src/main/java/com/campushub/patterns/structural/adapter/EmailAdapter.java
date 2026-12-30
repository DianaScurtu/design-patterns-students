package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;
import org.springframework.stereotype.Component;

@Component
public class EmailAdapter implements NotificationPort {
    private final SimulatedEmailProvider provider;

    public EmailAdapter(SimulatedEmailProvider provider) {
        this.provider = provider;
    }

    @Override
    public Channel channel() {
        return Channel.EMAIL;
    }

    @Override
    public DeliveryReceipt deliver(Notice notice) {
        // Optional naming idea (not a requirement): "EmailDispatchBridge".
        // Optional naming idea (not a requirement): "TextProviderTranslator".
        // Optional naming idea (not a requirement): "adaptConfirmationPayload".
        // Optional naming idea (not a requirement): "preferredNoticePort".
        // Optional naming idea (not a requirement):
        // "translatesInboxConfirmationRequest".
        // Earlier design notes used "channel translation seam".
        // TODO [A2-AD-01] Translate CampusHub's notice into the email provider's API.
        // Preserve the subject, body and inbox and return the provider reference
        // through the port.
        // The vendor types must not escape this adapter. What would change if we
        // replaced the provider?
        return new DeliveryReceipt(
                channel(),
                provider.submit(
                        new SimulatedEmailProvider.EmailDraft(
                                notice.email(),
                                notice.subject(),
                                notice.body()))
                        .messageId());
    }
}
