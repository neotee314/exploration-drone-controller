package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;

public interface DroneCommandHandler {

    boolean supports(Command command);

    void execute(ExplorationDrone drone, Command command);
}