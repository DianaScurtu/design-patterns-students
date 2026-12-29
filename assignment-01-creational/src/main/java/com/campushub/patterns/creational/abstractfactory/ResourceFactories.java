package com.campushub.patterns.creational.abstractfactory;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ResourceFactories {
    private final Map<EventFormat, ResourceFactory> factories;

    public ResourceFactories(List<ResourceFactory> factories) {
        this.factories = factories.stream()
                .collect(Collectors.toUnmodifiableMap(ResourceFactory::format, Function.identity()));
    }

    public ResourceFamily resourcesFor(EventFormat format) {
        // Optional naming idea (not a requirement): "VirtualAttendanceBundle".
        // Optional naming idea (not a requirement): "CampusRoomSupplier".
        // Optional naming idea (not a requirement): "EventResourcePalette".
        // Optional naming idea (not a requirement): "resolveDeliveryBundle".
        // Optional naming idea (not a requirement): "defaultVenuePack".
        // Earlier design notes used "keepsRemoteProductsTogether".
        // Earlier design notes used "single delivery family boundary".
        // Earlier design notes used "ResourceCompatibilityCheck.java".
        // TODO [A1-AF-01] Supply factories for online and physical resource families.
        // Each format needs a venue, attendance method and materials. Mixing formats is
        // invalid.
        // Criteria: preview and create use the same compatible family for each format.
        // Reflection: what changes when the university introduces a fourth resource
        // role?
        ResourceFactory factory = factories.get(format);
        if (factory == null)
            throw CampusException.invalid("A1-AF-01", "No resource family for format " + format);
        return factory.createFamily();
    }
}
