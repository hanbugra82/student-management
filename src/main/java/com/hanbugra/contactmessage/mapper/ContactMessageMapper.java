package com.hanbugra.contactmessage.mapper;


import com.hanbugra.contactmessage.dto.ContactMessageRequest;
import com.hanbugra.contactmessage.dto.ContactMessageResponse;
import com.hanbugra.contactmessage.entity.ContactMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContactMessageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateTime", ignore = true)
    ContactMessage requestToContactMessage(ContactMessageRequest contactMessageRequest);

    ContactMessageResponse contactMessageToResponse(ContactMessage contactMessage);
}