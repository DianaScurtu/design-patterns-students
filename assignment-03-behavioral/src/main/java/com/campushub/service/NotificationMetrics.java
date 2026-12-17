package com.campushub.service;

import com.campushub.repository.NotificationRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Order(20)
class NotificationMetrics implements DashboardContributor {
    private final NotificationRepository notifications;

    NotificationMetrics(NotificationRepository notifications) { this.notifications = notifications; }

    public List<Metric> metrics() { return List.of(new Metric("Local deliveries", notifications.count())); }
}
