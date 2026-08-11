package org.roomrental.group.RoomieHub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.message.Conversation;
import org.roomrental.group.RoomieHub.message.ConversationRepository;
import org.roomrental.group.RoomieHub.message.Message;
import org.roomrental.group.RoomieHub.message.MessageRepository;
import org.roomrental.group.RoomieHub.message.MessageServiceImpl;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageServiceImpl messageService;

    @Test
    void sendMessage_Success() {

        // Sender = renter
        User renter = new User();
        renter.setUserId(1L);

        // Receiver = owner
        User owner = new User();
        owner.setUserId(2L);

        // Conversation
        Conversation conversation = new Conversation();
        conversation.setConversationId(10L);
        conversation.setRenter(renter);
        conversation.setOwner(owner);

        // Mock repository calls
        when(conversationRepository.findById(10L))
                .thenReturn(Optional.of(conversation));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(renter));

        // Mock save()
        when(messageRepository.save(any(Message.class)))
                .thenAnswer(invocation -> {
                    Message message = invocation.getArgument(0);
                    message.setMessageId(100L);
                    return message;
                });

        // Current service signature:
        // sendMessage(conversationId, senderId, text)
        Message result = messageService.sendMessage(
                10L,
                1L,
                "Hello, is the room still available?"
        );

        // Assertions
        assertNotNull(result);
        assertEquals(100L, result.getMessageId());
        assertEquals(
                "Hello, is the room still available?",
                result.getMessageText()
        );

        assertEquals(renter, result.getSender());
        assertEquals(owner, result.getReceiver());
        assertEquals(conversation, result.getConversation());
        assertFalse(result.getIsRead());

        verify(conversationRepository).findById(10L);
        verify(userRepository).findById(1L);
        verify(messageRepository).save(any(Message.class));
    }

    @Test
    void sendMessage_ConversationNotFound() {

        when(conversationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.sendMessage(
                        99L,
                        1L,
                        "Hello"
                )
        );

        verify(conversationRepository).findById(99L);
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void sendMessage_SenderNotFound() {

        Conversation conversation = new Conversation();

        User renter = new User();
        renter.setUserId(1L);

        User owner = new User();
        owner.setUserId(2L);

        conversation.setConversationId(10L);
        conversation.setRenter(renter);
        conversation.setOwner(owner);

        when(conversationRepository.findById(10L))
                .thenReturn(Optional.of(conversation));

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.sendMessage(
                        10L,
                        99L,
                        "Hello"
                )
        );

        verify(userRepository).findById(99L);
        verify(messageRepository, never()).save(any(Message.class));
    }
}

