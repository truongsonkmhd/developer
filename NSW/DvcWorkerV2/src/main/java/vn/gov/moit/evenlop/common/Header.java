package vn.gov.moit.evenlop.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "Header")
@XmlAccessorType(XmlAccessType.FIELD)
public class Header {
    @NotBlank(message = "Bảng mã chức năng thực hiện là bắt buộc")
    @Size(max = 50, message = "Bảng mã chức năng thực hiện không đươc quá 50 ký tự")
    @XmlElement(name = "function")
    @JsonProperty("function")
    private String function;

    @NotBlank(message = "Message ID là bắt buộc")
    @Size(max = 50, message = "Message ID không đươc quá 50 ký tự")
    @XmlElement(name = "messageId")
    @JsonProperty("messageId")
    private String messageId;

    @NotNull(message = "Đơn vị gửi là bắt buộc")
    @XmlElement(name = "From")
    @JsonProperty("From")
    private From from;

    @NotNull(message = "Đơn vị nhận là bắt buộc")
    @XmlElement(name = "To")
    @JsonProperty("To")
    private To to;

    @NotNull(message = "Subject là bắt buộc")
    @XmlElement(name = "Subject")
    @JsonProperty("Subject")
    private Subject subject;

    public Header() {
    }

    public Header(String function, String messageId, From from, To to, Subject subject) {
        this.function = function;
        this.messageId = messageId;
        this.from = from;
        this.to = to;
        this.subject = subject;
    }

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public From getFrom() {
        return from;
    }

    public void setFrom(From from) {
        this.from = from;
    }

    public To getTo() {
        return to;
    }

    public void setTo(To to) {
        this.to = to;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }
}
