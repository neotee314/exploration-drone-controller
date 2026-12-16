package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.explorationdrone.application.service.MovementService;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransportCommandHandler implements DroneCommandHandler {

    private final MovementService movementService;

    @Override
    public boolean supports(Command command) {
        return command.isTransport();
    }

    @Override
    public void execute(ExplorationDrone drone, Command command) {
        movementService.transport(drone);
    }
}