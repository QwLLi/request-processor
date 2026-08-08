package com.example.requestprocessor.dto;

import com.example.requestprocessor.model.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Setter
@Getter
public class NotificationRequest {

    @NotNull
    private NotificationType type;

    @NotBlank
    private String message;

}
