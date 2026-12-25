package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.Client;

public record ClientResponse(
        Long id,
        String fullName,
        String fatherOrHusbandName,
        String phone,
        String altPhone,
        String address,
        String notes
) {
    public static ClientResponse from(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFullName(),
                client.getFatherOrHusbandName(),
                client.getPhone(),
                client.getAltPhone(),
                client.getAddress(),
                client.getNotes()
        );
    }
}