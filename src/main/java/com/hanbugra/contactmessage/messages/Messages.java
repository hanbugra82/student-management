package com.hanbugra.contactmessage.messages;


public class Messages {

    private Messages() {

    }

    //ODEV: Magic String'leri tek bir class'ta topladik. Ama projeyi 3 ayri dile yayinlamak
    //istersen ne yaparsin? (TR, EN, DE) Bu class yerine MessageSource (i18n) altyapisini kurardik

    public static final String WRONG_DATE_FORMAT = "Wrong Date Format";

    public static final String NOT_FOUND_MESSAGE = "Message Not Found";

    public static final String CONTACT_MESSAGE_DELETED_SUCCESSFULLY = "Contact Message Deleted Successfully";

}
