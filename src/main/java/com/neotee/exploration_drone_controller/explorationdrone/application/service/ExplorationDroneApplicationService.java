package com.neotee.exploration_drone_controller.explorationdrone.application.service;

import com.neotee.exploration_drone_controller.domainprimitives.*;
import com.neotee.exploration_drone_controller.exceptions.DroneNotFoundException;
import com.neotee.exploration_drone_controller.exceptions.ExplorationDroneControlException;
import com.neotee.exploration_drone_controller.explorationdrone.application.command.DroneCommandHandler;
import com.neotee.exploration_drone_controller.explorationdrone.domain.model.ExplorationDrone;
import com.neotee.exploration_drone_controller.explorationdrone.domain.repository.ExplorationDroneRepository;
import com.neotee.exploration_drone_controller.planet.domain.model.Planet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExplorationDroneApplicationService {

    private final ExplorationDroneRepository explorationDroneRepository;
    private final SpawnService spawnService;
    private final List<DroneCommandHandler> commandHandlers;

    public ExplorationDrone sendCommand(Command command) {

        var droneId = ExplorationDroneId.of(command.getDroneId());

        if (command.isSpawn()) {
            return spawnService.spawnById(droneId);
        }

        var drone = findById(droneId);

        var handler = commandHandlers.stream()
                .filter(h -> h.supports(command))
                .findFirst()
                .orElseThrow(() ->
                        new ExplorationDroneControlException("Unsupported command: " + command.getCommandString()));

        handler.execute(drone, command);

        drone.addCommand(command);

        return explorationDroneRepository.save(drone);
    }


    public ExplorationDrone findById(ExplorationDroneId id) {
        return explorationDroneRepository.findById(id)
                .orElseThrow(() -> new DroneNotFoundException("ExplorationDroneApplicationService", "Drone not found with id: " + id));
    }


    public List<Command> getCommandHistory(ExplorationDroneId droneId) {
        var drone = findById(droneId);
        return drone.getCommandHistory();
    }


    public void clearCommandHistory(ExplorationDroneId droneId) {
        var drone = findById(droneId);
        drone.clearCommandHistory();
        explorationDroneRepository.save(drone);
    }

    public List<ExplorationDrone> getAllDrones() {
        return new ArrayList<>(explorationDroneRepository.findAll());
    }


    public Load getExplorationDroneLoad(ExplorationDroneId droneId) {
        var drone = findById(droneId);
        return drone.getLoad();
    }

    public Planet getPlanetWhichDroneIsOn(ExplorationDroneId droneId) {
        var drone = findById(droneId);
        return drone.getPlanet();

    }

    public List<ExplorationDrone> getAllDronesOnPlanet(PlanetId planetId) {
        return explorationDroneRepository.findAll().stream()
                .filter(drone -> drone.getPlanet().getId().equals(planetId))
                .toList();
    }

    public ExplorationDrone spawn() {
        return spawnService.spawn();
    }

    public void delete(ExplorationDroneId id) {
        explorationDroneRepository.deleteById(id);
    }

    public void resetAll() {
        explorationDroneRepository.deleteAll();
    }

}
