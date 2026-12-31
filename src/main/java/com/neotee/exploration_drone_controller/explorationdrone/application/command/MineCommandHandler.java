package com.neotee.exploration_drone_controller.explorationdrone.application.command;

import com.neotee.exploration_drone_controller.domainprimitives.Command;
import com.neotee.exploration_drone_controller.domainprimitives.UraniumComparator;
import com.neotee.exploration_drone_controller.exceptions.DomainValidationException;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import com.neotee.exploration_drone_controller.explorationdrone.domain.repository.ExplorationDroneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;

@Component
@RequiredArgsConstructor
public class MineCommandHandler implements DroneCommandHandler {

    private final ExplorationDroneRepository explorationDroneRepository;

    @Override
    public boolean supports(Command command) {
        return command.isMine();
    }

    @Override
    public void execute(ExplorationDrone drone, Command command) {
        if (!canMine(drone)) throw new DomainValidationException("MiningService", "mining not allowed");
        drone.mine();
        explorationDroneRepository.save(drone);
    }

    private Boolean canMine(ExplorationDrone explorationDrone) {
        var drones = explorationDroneRepository.findAll();
        var dronesOnPlanet = new ArrayList<>(drones.stream().filter(drone -> drone.getPlanetId().equals(explorationDrone.getPlanetId())).toList());
        dronesOnPlanet.sort(Comparator.comparing(ExplorationDrone::getUranium, new UraniumComparator()));
        return dronesOnPlanet.getFirst().equals(explorationDrone);
    }
}