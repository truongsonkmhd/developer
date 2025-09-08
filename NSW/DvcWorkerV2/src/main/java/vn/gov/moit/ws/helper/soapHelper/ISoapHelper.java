package vn.gov.moit.ws.helper.soapHelper;

import jakarta.xml.soap.SOAPMessage;

public interface ISoapHelper {
    SOAPMessage createSOAPRequest(String content, String officeCode, String documentType,
                                  String namespace, String namespaceKey, String methodTag, String officeCodePayload,
                                  String documentTypePayload, String payloadTag) throws Exception;

    String getSOAPResponse(SOAPMessage soapResponse) throws Exception;

    String replaceExtraTag(String content);
}
