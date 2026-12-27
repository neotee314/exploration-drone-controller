package com.neotee.exploration_drone_controller.hyperspaceenergytunnel.application.service;

import com.neotee.exploration_drone_controller.hyperspaceenergytunnel.domain.HyperspaceEnergyTunnelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HyperspaceEnergyTunnelDeletionService  {

    private final HyperspaceEnergyTunnelRepository tunnelRepository;

    public void resetAll() {
        tunnelRepository.deleteAll();
    }
}