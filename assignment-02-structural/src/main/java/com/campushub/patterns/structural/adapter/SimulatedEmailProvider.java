package com.campushub.patterns.structural.adapter;

import org.springframework.stereotype.Component;

@Component
public class SimulatedEmailProvider {
    public EmailTicket submit(EmailDraft draft) {
        return new EmailTicket("mail-" + Integer.toUnsignedString(draft.hashCode(), 16));
    }

    public record EmailDraft(String inbox, String subjectLine, String plainText) {}
    public record EmailTicket(String messageId) {}
}
