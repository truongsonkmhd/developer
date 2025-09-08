package vn.gov.moit.evenlop.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import vn.gov.moit.evenlop.send.ho_so.Body;

@XmlRootElement(name = "Message")
@JsonRootName("Message")
@XmlAccessorType(XmlAccessType.FIELD)
public class Message<T> {

    @XmlElement(name = "Header")
    @JsonProperty("Header")
    private Header header;

    @XmlElement(name = "Body")
    @JsonProperty("Body")
    private T body;

    public Message() {
    }

    public Message(Header header, T body) {
        this.header = header;
        this.body = body;
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public T getBody() {
        return body;
    }

    public void setBody(T body) {
        this.body = body;
    }
}
