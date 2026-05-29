package org.example.client_gui.services;

import org.example.client.network.ClientNetworkManager;
import org.example.common.Request;
import org.example.common.Response;
import org.example.common.models.Organization;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OrganizationService {

    private ClientNetworkManager networkManager;

    public OrganizationService(ClientNetworkManager networkManager){
        this.networkManager = networkManager;
    }

    @SuppressWarnings("unchecked")
    public List<Organization> loadAll() throws IOException, ClassNotFoundException {
        Request request = new Request("show", null, null);
        Response response = networkManager.sendRequest(request);

        if (!response.isSuccess()) {
            throw new RuntimeException(response.getMessage());
        }

        return (List<Organization>) response.getData();
    }

    public boolean add(Organization organization) throws IOException, ClassNotFoundException {
        Request request = new Request("add", null, organization);
        Response response = networkManager.sendRequest(request);
        return response.isSuccess();
    }

    public boolean removeById(long id) throws IOException, ClassNotFoundException {
        Request request = new Request("remove_by_id", String.valueOf(id), null);
        Response response = networkManager.sendRequest(request);
        return response.isSuccess();
    }

    public boolean removeGreater(long threshold) throws IOException, ClassNotFoundException {
        Request request = new Request("remove_greater", String.valueOf(threshold), null);
        Response response = networkManager.sendRequest(request);
        return response.isSuccess();
    }

    public boolean removeByAddress(String street) throws IOException, ClassNotFoundException {
        Request request = new Request("remove_any_by_address", street, null);
        Response response = networkManager.sendRequest(request);
        return response.isSuccess();
    }

    public boolean removeHead() throws IOException, ClassNotFoundException {
        Request request = new Request("remove_head", null, null);
        Response response = networkManager.sendRequest(request);
        return response.isSuccess();
    }

    public boolean update(Organization organization) throws IOException, ClassNotFoundException {
        String idArg = String.valueOf(organization.getId());

        Request request = new Request("update", idArg, organization);
        Response response = networkManager.sendRequest(request);

        System.out.println("Update request sent");
        System.out.println("Request argument: " + idArg);
        System.out.println("Response success: " + response.isSuccess());
        System.out.println("Response message: " + response.getMessage());

        if (!response.isSuccess()) {
            System.err.println("Update failed: " + response.getMessage());
        }

        return response.isSuccess();
    }

    public List<Organization> sortById(List<Organization> organizations) {
        return organizations.stream()
                .sorted(Comparator.comparing(Organization::getId))  // ← Только по ID!
                .collect(Collectors.toList());
    }
}
