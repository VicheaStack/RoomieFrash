package org.roomrental.group.RoomieHub.message;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    MessageMapper INSTANCE = Mappers.getMapper(MessageMapper.class);

    @Mapping(source = "conversation.conversationId", target = "conversationId")
    @Mapping(source = "sender.userId", target = "senderId")
    @Mapping(source = "sender.email", target = "senderName") // Change .email to match your User class field
    @Mapping(source = "receiver.userId", target = "receiverId")
    @Mapping(source = "receiver.email", target = "receiverName") // Change .email to match your User class field
    MessageResponseDTO toDTO(Message message);

    @Mapping(target = "messageId", ignore = true)
    @Mapping(target = "conversation", ignore = true)
    @Mapping(target = "sender", ignore = true)
    @Mapping(target = "receiver", ignore = true)
    @Mapping(target = "isRead", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Message toEntity(MessageRequestDTO messageRequestDTO);
}
