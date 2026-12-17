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
        // Select the family once; selecting each part independently would let formats drift.
        ResourceFactory factory = factories.get(format);
        if (factory == null) throw CampusException.invalid("format", "Unsupported event format.");
        return factory.createFamily();
    }
}
