package vn.gov.moit.evenlop.common;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MessagePackage {

    @JsonProperty("Message")
    private Message message;

    public MessagePackage() {
    }

    public MessagePackage(Message message) {
        this.message = message;
    }

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }
}
