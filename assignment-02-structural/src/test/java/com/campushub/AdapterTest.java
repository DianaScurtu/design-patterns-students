package com.campushub;

import com.campushub.domain.Channel;
import com.campushub.patterns.structural.adapter.EmailAdapter;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailDraft;
import com.campushub.patterns.structural.adapter.SimulatedEmailProvider.EmailTicket;
import com.campushub.patterns.structural.adapter.SimulatedSmsProvider;
import com.campushub.patterns.structural.adapter.SmsAdapter;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("assignment")
class AdapterTest {

	@Test
	void receiptHasCorrectReferenceAndChannel() throws Exception {
		var notice = new Notice("ana@example.test", "+15550100042", "Confirmed", "See you there");
		var email = mock(SimulatedEmailProvider.class);
		var sms = mock(SimulatedSmsProvider.class);
		var expectedDraft = new EmailDraft(notice.email(), notice.subject(), notice.body());
		when(email.submit(expectedDraft)).thenReturn(new EmailTicket("m-42"));
		when(sms.push(notice.phone(), "Confirmed: See you there")).thenReturn(42L);
		var emailReceipt = new EmailAdapter(email).deliver(notice);
		var smsReceipt = new SmsAdapter(sms).deliver(notice);
		assertThat(emailReceipt.reference()).isEqualTo("m-42");
		assertThat(emailReceipt.channel()).isEqualTo(Channel.EMAIL);
		assertThat(smsReceipt.reference()).isEqualTo("sms-42");
		assertThat(smsReceipt.channel()).isEqualTo(Channel.SMS);
		verify(email).submit(expectedDraft);
		verify(sms).push(notice.phone(), "Confirmed: See you there");
	}

	@Test
	void adaptersHaveCorrectChannel() {
		var email = mock(SimulatedEmailProvider.class);
		var sms = mock(SimulatedSmsProvider.class);
		assertThat(new EmailAdapter(email).channel()).isEqualTo(Channel.EMAIL);
		assertThat(new SmsAdapter(sms).channel()).isEqualTo(Channel.SMS);
	}
}
