package org.gem.api.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private static final Pattern ROOM_PATTERN = Pattern.compile("[a-z0-9_-]{1,40}");
    private final ChatMessageRepository messages;

    public ChatController(ChatMessageRepository messages) { this.messages = messages; }

    @GetMapping("/{room}")
    public List<MessageResponse> messages(@PathVariable("room") String room,
                                          @RequestParam(name = "after", defaultValue = "0") long after) {
        String normalizedRoom = normalizeRoom(room);
        if (after < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The message cursor must be zero or greater.");
        return messages.findTop100ByRoomAndIdGreaterThanOrderByIdAsc(normalizedRoom, after)
                .stream().map(MessageResponse::from).toList();
    }

    @PostMapping("/{room}")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse send(@PathVariable("room") String room, @Valid @RequestBody SendMessageRequest request,
                                Authentication authentication) {
        String normalizedRoom = normalizeRoom(room);
        ChatMessage message = messages.save(new ChatMessage(normalizedRoom, authentication.getName(), request.message().trim()));
        return MessageResponse.from(message);
    }

    private String normalizeRoom(String room) {
        String normalized = room.toLowerCase();
        if (!ROOM_PATTERN.matcher(normalized).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room name is invalid.");
        }
        return normalized;
    }

    public record SendMessageRequest(@NotBlank @Size(max = 1000) String message) { }
    public record MessageResponse(long id, String room, String username, String message, Instant createdAt) {
        static MessageResponse from(ChatMessage message) {
            return new MessageResponse(message.getId(), message.getRoom(), message.getUsername(),
                    message.getMessage(), message.getCreatedAt());
        }
    }
}
