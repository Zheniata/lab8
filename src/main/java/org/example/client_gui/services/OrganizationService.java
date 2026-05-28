package org.example.client_gui.services;

import org.example.client.network.ClientNetworkManager;

public class OrganizationService {

    private ClientNetworkManager networkManager;

    public OrganizationService(ClientNetworkManager networkManager){
        this.networkManager = networkManager;
    }
}
