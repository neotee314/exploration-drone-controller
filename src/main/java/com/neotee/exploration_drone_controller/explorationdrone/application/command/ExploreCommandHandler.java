package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import com.neotee.exploration_drone_controller.explorationdrone.domain.repository.ExplorationDroneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExploreCommandHandler implements DroneCommandHandler {

    private final ExplorationDroneRepository explorationDroneRepository;

    @Override
    public boolean supports(Command command) {
        return command.isExplore();
    }

    @Override
    public void execute(ExplorationDrone drone, Command command) {
        drone.explore();
        explorationDroneRepository.save(drone);
    }
}