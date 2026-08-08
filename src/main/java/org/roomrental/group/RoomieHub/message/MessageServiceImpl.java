package org.roomrental.group.RoomieHub.message;

import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public MessageServiceImpl(MessageRepository messageRepository, ConversationRepository conversationRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    public Message sendMessage(Long conversationId, Long senderId, String text) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Determine receiver: if sender is renter, receiver is owner; if sender is owner, receiver is renter
        User receiver;
        if (sender.getUserId().equals(conversation.getRenter().getUserId())) {
            receiver = conversation.getOwner();
        } else {
            receiver = conversation.getRenter();
        }

        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .receiver(receiver)  // ← THIS WAS MISSING
                .messageText(text)
                .isRead(false)
                .build();

        return messageRepository.save(message);
    }

    @Cacheable(value = "message.id", key = "#id")
    @Transactional(readOnly = true)
    public List<Message> getMessages(Long conversationId) {
        return messageRepository
                .findByConversationConversationIdOrderByCreatedAtAsc(conversationId);
    }

    public void markAsRead(Long conversationId, Long userId) {

        List<Message> messages = messageRepository
                .findByConversationConversationIdOrderByCreatedAtAsc(conversationId);

        for (Message m : messages) {
            if (!m.getSender().getUserId().equals(userId)) {
                m.setIsRead(true);
            }
        }

        messageRepository.saveAll(messages);
    }
}