package com.campushub.patterns.structural.adapter;

import com.campushub.domain.Channel;
import com.campushub.patterns.structural.adapter.NotificationPort.DeliveryReceipt;
import com.campushub.patterns.structural.adapter.NotificationPort.Notice;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NotificationChannels {
    private final Map<Channel, NotificationPort> channels;

    public NotificationChannels(List<NotificationPort> adapters) {
        channels = adapters.stream().collect(Collectors.toUnmodifiableMap(NotificationPort::channel, Function.identity()));
    }

    public DeliveryReceipt send(Channel channel, Notice message) {
        NotificationPort port = channels.get(channel);
        if (port == null) throw new IllegalStateException("No adapter registered for " + channel);
        return port.deliver(message);
    }
}
