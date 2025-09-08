package vn.gov.moit.ws.helper.soapHelper.impl;

import jakarta.xml.soap.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.ws.helper.soapHelper.ISoapHelper;

import javax.xml.XMLConstants;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;

@RequiredArgsConstructor
@Slf4j

@Service
public class SoapHelperImpl implements ISoapHelper {
    @Override
    public SOAPMessage createSOAPRequest(String content, String officeCode, String documentType, String namespace, String namespaceKey, String methodTag, String officeCodePayload, String documentTypePayload, String payloadTag) throws Exception {
        MessageFactory messageFactory = MessageFactory.newInstance();
        SOAPMessage soapMessage = messageFactory.createMessage();
        SOAPPart soapPart = soapMessage.getSOAPPart();
        SOAPEnvelope envelope = soapPart.getEnvelope();
        envelope.addNamespaceDeclaration(namespaceKey, namespace);
        // SOAP Body
        SOAPBody soapBody = envelope.getBody();
        SOAPElement receiveRequest;
        SOAPElement requestPayloadOfficeCode;
        SOAPElement requestPayloadDocumentType;
        SOAPElement requestPayloadData;
        receiveRequest = soapBody.addChildElement(methodTag, namespaceKey);
        requestPayloadOfficeCode = receiveRequest.addChildElement(officeCodePayload, namespaceKey);
        requestPayloadDocumentType = receiveRequest.addChildElement(documentTypePayload, namespaceKey);
        requestPayloadData = receiveRequest.addChildElement(payloadTag, namespaceKey);
        requestPayloadOfficeCode.addTextNode(officeCode);
        requestPayloadDocumentType.addTextNode(documentType);
        requestPayloadData.addTextNode(AppConstant.CDATA.START_TAG + content + AppConstant.CDATA.END_TAG);

        soapMessage.saveChanges();
        return soapMessage;
    }

    @Override
    public String getSOAPResponse(SOAPMessage soapResponse) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        Source sourceContent = soapResponse.getSOAPPart().getContent();
        StringWriter outWriter = new StringWriter();
        StreamResult result = new StreamResult(outWriter);
        transformer.transform(sourceContent, result);
        StringBuffer sb = outWriter.getBuffer();
        String finalstring = sb.toString();

        return replaceExtraTag(finalstring);
    }

    @Override
    public String replaceExtraTag(String content) {
        String result = "";
        try {
            int firstIndex;
            int lastIndex;
            String openTag = AppConstant.ENVELOP_TAG_ENCODE.OPEN_TAG;
            String closeTag = AppConstant.ENVELOP_TAG_ENCODE.CLOSE_TAG;
            firstIndex = content.indexOf(openTag);
            lastIndex = content.lastIndexOf(closeTag);
            if (firstIndex > -1 && lastIndex > -1) {
                result = content.substring(firstIndex, lastIndex + closeTag.length());
            } else {
                result = content;
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }

        result = result.replace(AppConstant.TAG_ENCODE.OPEN_TAG, AppConstant.TAG_NO_ENCODE.OPEN_TAG)
            .replace(AppConstant.TAG_ENCODE.CLOSE_TAG, AppConstant.TAG_NO_ENCODE.CLOSE_TAG)
            .replace(AppConstant.TAG_ENCODE.AND_TAG, AppConstant.TAG_NO_ENCODE.AND_TAG)
            .replace(AppConstant.TAG_ENCODE.UNKNOW_TAG, "").trim();

        return result;
    }
}
