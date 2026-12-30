package io.github.straida.wallet_support_ai.chat;

import io.github.straida.wallet_support_ai.chat.dto.ChatRequest;
import io.github.straida.wallet_support_ai.chat.dto.ChatResponse;
import io.github.straida.wallet_support_ai.chat.dto.ConsultaClasificada;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService chatService;

  @PostMapping
  public ChatResponse chat(@Valid @RequestBody ChatRequest request) {

    return new ChatResponse (chatService.chat(request.message(), request.conversationId()));

  }

  @PostMapping("/classify")
  public ConsultaClasificada clasificador (@Valid @RequestBody ChatRequest request){

    return chatService.clasificar(request.message());
  }
}
