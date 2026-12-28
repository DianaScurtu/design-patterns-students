package com.campushub.patterns.creational.factorymethod;

import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EventCreators {
    private final Map<EventType, EventCreator> creators;

    public EventCreators(List<EventCreator> creators) {
        this.creators = creators.stream()
                .collect(Collectors.toUnmodifiableMap(EventCreator::type, Function.identity()));
    }

    public EventCreator require(EventType type) {
        EventCreator creator = creators.get(type);
        // Optional naming idea (not a requirement): "WorkshopEditionAssembler".
        // Optional naming idea (not a requirement): "CampusProgramCreator".
        // Optional naming idea (not a requirement): "HackathonBlueprint".
        // Optional naming idea (not a requirement): "createScheduledProgram".
        // Optional naming idea (not a requirement): "programCreatorsByTrack".
        // Optional naming idea (not a requirement): "choosesHandsOnProgramForWorkshop".
        // Optional naming idea (not a requirement): "EditionConstructionNotes.java".
        // TODO [A1-FM-01] Create a workshop, conference and hackathon program through
        // concrete creators.
        // Organizers select a type, not a Java class. Keep the shared workflow in
        // EventCreator.
        // Criteria: register each creator once; the saved edition shows the correct
        // track for its type.
        // Reflection: why is this registry not itself the Factory Method?
        if (creator == null)
            throw CampusException.invalid("A1-FM-01", "No creator for type: " + type);
        return creator;
    }
}
