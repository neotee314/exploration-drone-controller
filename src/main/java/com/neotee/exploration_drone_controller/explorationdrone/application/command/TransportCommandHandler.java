package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.explorationdrone.application.service.HyperspaceTunnelExitFinder;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import com.neotee.exploration_drone_controller.explorationdrone.domain.repository.ExplorationDroneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransportCommandHandler implements DroneCommandHandler {
    private final HyperspaceTunnelExitFinder hyperspaceTunnelExitFinder;
    private final ExplorationDroneRepository explorationDroneRepository;

    @Override
    public boolean supports(Command command) {
        return command.isTransport();
    }

    @Override
    public void execute(ExplorationDrone drone, Command command) {
        var exitPlanet = hyperspaceTunnelExitFinder.findByEntryPlanet(drone.getPlanet());
        drone.transport(exitPlanet);
        explorationDroneRepository.save(drone);
    }
}