package io.github.straida.wallet_support_ai.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest (@NotBlank @Size(max = 800) String message, @NotBlank String conversationId){

}
