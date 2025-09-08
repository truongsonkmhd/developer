package vn.gov.moit.ws.helper.envelopeHelper.impl;

import jakarta.xml.bind.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import vn.gov.moit.evenlop.common.response.Result;
import vn.gov.moit.ws.helper.envelopeHelper.IEnvelopeHelper;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import java.io.StringReader;
import java.io.StringWriter;

@Component
@Slf4j
public class EnvelopeHelperImpl implements IEnvelopeHelper {

    @Override
    public <T> String objectToXml(Object obj, Class<T> clazz) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(clazz);
            Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
            jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            StringWriter sw = new StringWriter();
            jaxbMarshaller.marshal(obj, sw);
            return sw.toString();
        } catch (JAXBException ex) {
            log.error(ex.getMessage(), ex);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
        }
        return Strings.EMPTY;
    }

    @Override
    public <T> T xmlToObject(String xml, Class<T> tClass) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(tClass);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            return tClass.cast(unmarshaller.unmarshal(new StringReader(xml)));
        } catch (JAXBException e) {
            log.error(e.getMessage(), e);
            throw new IllegalArgumentException("Error while converting xml to object", e);
        }
    }

    @Override
    public String getValueFromXml(XPath xpath, Document doc, String key) {
        String value;
        try {
            XPathExpression functionExpr = xpath.compile(key);
            NodeList fucntionNode = (NodeList) functionExpr.evaluate(doc, XPathConstants.NODESET);
            value = fucntionNode.item(0).getTextContent();
        } catch (Exception ex) {
            value = null;
            log.error(ex.getMessage(), ex);
        }
        return value;
    }

    public Result convertXmlToResult(String xmlString) throws JAXBException {
        String cleanedXml = StringEscapeUtils.unescapeJson(xmlString);
        if (cleanedXml.startsWith("\"")) {
            cleanedXml = cleanedXml.substring(1);
        }
        if (cleanedXml.endsWith("\"")) {
            cleanedXml = cleanedXml.substring(0, cleanedXml.length() - 1);
        }
        StringReader sr = new StringReader(cleanedXml);
        JAXBContext jaxbContext = JAXBContext.newInstance(Result.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        Result result = (Result) unmarshaller.unmarshal(sr);

        log.info("Result: {}", result.toString());
        return result;
    }

}
