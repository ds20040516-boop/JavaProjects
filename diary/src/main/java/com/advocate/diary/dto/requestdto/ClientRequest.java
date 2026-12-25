package com.advocate.diary.dto.requestdto;

import com.advocate.diary.entity.Client;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientRequest {
    private Long id;

    @NotBlank
    private String fullName;

    private String fatherOrHusbandName;
    private String phone;
    private String altPhone;
    private String address;
    private String notes;

    public Client toEntity() {
        Client client = new Client();
        client.setId(id);
        client.setFullName(fullName);
        client.setFatherOrHusbandName(fatherOrHusbandName);
        client.setPhone(phone);
        client.setAltPhone(altPhone);
        client.setAddress(address);
        client.setNotes(notes);
        return client;
    }
}