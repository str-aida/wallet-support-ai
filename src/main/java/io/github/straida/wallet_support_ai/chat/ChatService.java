package io.github.straida.wallet_support_ai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

  private final ChatClient chatClient;

  public ChatService(ChatClient.Builder builder) {
    this.chatClient = builder.build();
  }



  public String chat(String message){

    return chatClient.prompt().user(message).call().content();
  }
}
