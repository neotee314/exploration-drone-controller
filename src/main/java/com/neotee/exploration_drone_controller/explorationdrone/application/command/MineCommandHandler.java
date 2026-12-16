package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.explorationdrone.application.service.MiningService;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MineCommandHandler implements DroneCommandHandler {

    private final MiningService miningService;

    @Override
    public boolean supports(Command command) {
        return command.isMine();
    }

    @Override
    public void execute(ExplorationDrone drone, Command command) {
        miningService.mine(drone);
    }
}