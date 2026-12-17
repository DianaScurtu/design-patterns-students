package com.campushub.service;

import java.util.List;

/** Later assignments add metrics without changing how the dashboard loads events. */
public interface DashboardContributor {
    List<Metric> metrics();

    record Metric(String label, long value) {}
}
