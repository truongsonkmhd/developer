package vn.gov.moit.util;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

//import javax.xml.bind.JAXBContext;
//import javax.xml.bind.JAXBException;
//import javax.xml.bind.Marshaller;
//import javax.xml.bind.Unmarshaller;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import java.io.StringReader;
import java.io.StringWriter;

@RequiredArgsConstructor
@Slf4j

@Component
public class XmlUtil {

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
}
